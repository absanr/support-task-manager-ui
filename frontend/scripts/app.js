// App logic: store, seed, tickets workflow, dashboard, reports, inventory
(function () {
  // Paths helpers
  function pagesBase() {
    const p = location.pathname.replace(/\\/g, '/');
    const mark = '/frontend/pages/';
    const i = p.indexOf(mark);
    if (i !== -1) return p.slice(0, i + mark.length);
    const parts = p.split('/');
    const idx = parts.lastIndexOf('frontend');
    if (idx >= 0 && parts[idx + 1] === 'pages') return parts.slice(0, idx + 2).join('/') + '/';
    return '/frontend/pages/';
  }
  const BASE = pagesBase();
  window.__PAGES_BASE = BASE;

  const yearEl = document.getElementById('year');
  if (yearEl) yearEl.textContent = new Date().getFullYear();

  // Simple localStorage store
  const store = {
    get(key) { try { return JSON.parse(localStorage.getItem(key) || '[]'); } catch { return []; } },
    set(key, arr) { localStorage.setItem(key, JSON.stringify(arr || [])); },
    upsert(key, item, matchFn) { const list = this.get(key); const i = list.findIndex(matchFn); if (i >= 0) list[i] = item; else list.push(item); this.set(key, list); return item; },
    remove(key, matchFn) { this.set(key, this.get(key).filter(i => !matchFn(i))); }
  };
  window.__store = store;

  // Load workflow (with fallback in memory)
  const workflowFallback = {
    estados: [
      'Backlog','Asignado','En diagnóstico','En reparación','En espera','En prueba','Listo para entrega','Entregado','Cerrado'
    ],
    transiciones: {
      'Backlog':['Asignado','Cerrado'],
      'Asignado':['En diagnóstico','En espera','Cerrado'],
      'En diagnóstico':['En reparación','En espera','Cerrado'],
      'En reparación':['En prueba','En espera','Cerrado'],
      'En espera':['Asignado','En diagnóstico','En reparación','Cerrado'],
      'En prueba':['Listo para entrega','En reparación','Cerrado'],
      'Listo para entrega':['Entregado','En reparación','Cerrado'],
      'Entregado':['Cerrado'],
      'Cerrado':[]
    }
  };
  window.__workflow = workflowFallback;
  (function loadWorkflow(){
    try {
      const dataBase = BASE.replace(/pages\/$/, 'data/');
      fetch(dataBase + 'workflow.json')
        .then(r => r.ok ? r.json() : Promise.reject(r.status))
        .then(obj => { if (obj && obj.estados && obj.transiciones) window.__workflow = obj; })
        .catch(() => {});
    } catch {}
  })();

  // Seed data from JSON if empty
  (function () {
    const seeded = localStorage.getItem('stm.seededV1');
    if (seeded) return;
    const dataBase = BASE.replace(/pages\/$/, 'data/');
    Promise.all([
      fetch(dataBase + 'tickets.json').then(r => r.json()),
      fetch(dataBase + 'inventory.json').then(r => r.json())
    ]).then(([tickets, inventory]) => {
      localStorage.setItem('stm.tickets', JSON.stringify(tickets));
      localStorage.setItem('stm.inventory', JSON.stringify(inventory));
      localStorage.setItem('stm.seededV1', '1');
      document.dispatchEvent(new CustomEvent('stm:dataReady'));
    }).catch(() => {});
  })();

  // Common utils
  function toLocalDateStr(d) {
    if (!d) return '';
    if (typeof d === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(d)) return d;
    const dt = new Date(d);
    if (isNaN(dt)) return '';
    const y = dt.getFullYear(); const m = String(dt.getMonth()+1).padStart(2,'0'); const da = String(dt.getDate()).padStart(2,'0');
    return `${y}-${m}-${da}`;
  }
  function diffHours(start, end) {
    if (!start || !end) return 0;
    const s = new Date(start + (start.includes('T') ? '' : 'T00:00:00'));
    const e = new Date(end + (end.includes('T') ? '' : 'T00:00:00'));
    if (isNaN(s) || isNaN(e)) return 0;
    const h = (e - s) / 36e5;
    return Math.max(0, Math.round(h * 10) / 10);
  }
  function nowISO() { return new Date().toISOString(); }

  function badgeClass(estado) {
    const e = (estado || '').toLowerCase();
    if (e === 'backlog') return 'bg-secondary';
    if (e === 'asignado') return 'bg-info text-dark';
    if (e === 'en diagnóstico' || e === 'en diagnostico') return 'bg-warning text-dark';
    if (e === 'en reparación' || e === 'en reparacion') return 'bg-primary';
    if (e === 'en espera') return 'bg-dark';
    if (e === 'en prueba') return 'bg-purple';
    if (e === 'listo para entrega') return 'bg-teal';
    if (e === 'entregado') return 'bg-success';
    if (e === 'cerrado') return 'bg-success';
    // legacy support
    if (e.includes('pendiente')) return 'bg-secondary';
    if (e.includes('progreso')) return 'bg-primary';
    if (e.includes('resuelto')) return 'bg-teal';
    return 'bg-secondary';
  }
  function mapEstadoLegacyToWorkflow(estado) {
    const e = (estado || '').toLowerCase();
    const known = ['backlog','asignado','en diagnóstico','en diagnostico','en reparación','en reparacion','en espera','en prueba','listo para entrega','entregado','cerrado'];
    if (known.includes(e)) return estado;
    if (e.includes('pendiente')) return 'Backlog';
    if (e.includes('progreso')) return 'Asignado';
    if (e.includes('resuelto')) return 'Listo para entrega';
    if (e.includes('entregado')) return 'Entregado';
    return 'Backlog';
  }
  // expose helpers for other inline scripts (kanban)
  window.badgeClass = badgeClass;
  window.mapEstadoLegacyToWorkflow = mapEstadoLegacyToWorkflow;

  // Delete modal (shared)
  let rowToDelete = null;
  const deleteModalEl = document.getElementById('confirmDeleteModal');
  const deleteModal = deleteModalEl ? new bootstrap.Modal(deleteModalEl) : null;
  const confirmBtn = document.getElementById('btnConfirmDelete');
  document.addEventListener('click', (e) => {
    const t = e.target;
    if (t && t.classList && t.classList.contains('btn-delete')) {
      rowToDelete = t.closest('tr');
      if (deleteModal) deleteModal.show();
    }
  });
  if (confirmBtn) {
    confirmBtn.addEventListener('click', () => {
      if (rowToDelete) {
        const code = rowToDelete.querySelector('button.btn-delete')?.getAttribute('data-item') || null;
        const idCell = rowToDelete.querySelector('td');
        const idText = idCell ? (idCell.innerText || '').replace('#', '').trim() : null;
        if (code) store.remove('stm.inventory', it => it.codigo === code);
        else if (idText) store.remove('stm.tickets', it => it.id === idText);
        rowToDelete.remove(); rowToDelete = null;
      }
      if (deleteModal) deleteModal.hide();
    });
  }

  // Tickets: listado + filtros
  (function () {
    const tbody = document.getElementById('ticketsTbody'); if (!tbody) return;
    function render() {
      tbody.innerHTML = '';
      const saved = store.get('stm.tickets');
      for (const t of saved) {
        const estado = mapEstadoLegacyToWorkflow(t.estado);
        const tr = document.createElement('tr');
        tr.innerHTML = `
        <td>#${t.id}</td>
        <td>${t.cliente}</td>
        <td>${t.equipo}</td>
        <td>${t.descripcion}</td>
        <td><span class="badge ${badgeClass(estado)}">${estado}</span></td>
        <td>${t.prioridad || '-'}</td>
        <td>${typeof t.slaHoras === 'number' ? t.slaHoras : (t.slaHoras || '')}</td>
        <td>${t.tecnico || '-'}</td>
        <td>${t.fechaLimite || ''}</td>
        <td>
          <a href="${BASE}tickets/view.html?id=${t.id}" class="btn btn-sm btn-outline-secondary">Ver</a>
          <a href="${BASE}tickets/edit.html?id=${t.id}" class="btn btn-sm btn-outline-primary">Editar</a>
          <button class="btn btn-sm btn-outline-danger btn-delete" data-item="#${t.id}">Eliminar</button>
        </td>`;
        tbody.appendChild(tr);
      }
    }
    render();
    document.addEventListener('stm:dataReady', render);
    const fEstado = document.getElementById('filterEstado'); const fTec = document.getElementById('filterTecnico'); const fCli = document.getElementById('filterCliente'); const fD = document.getElementById('filterDesde'); const fH = document.getElementById('filterHasta');
    function apply() {
      const e = (fEstado?.value || '').toLowerCase(), te = (fTec?.value || '').toLowerCase(), c = (fCli?.value || '').toLowerCase();
      const d = fD?.value ? new Date(fD.value) : null, h = fH?.value ? new Date(fH.value) : null;
      Array.from(tbody.querySelectorAll('tr')).forEach(tr => {
        const cc = (tr.cells[1]?.innerText || '').toLowerCase();
        const ce = (tr.cells[4]?.innerText || '').toLowerCase();
        const ct = (tr.cells[7]?.innerText || '').toLowerCase();
        const cf = tr.cells[8]?.innerText ? new Date(tr.cells[8].innerText) : null;
        let show = true;
        if (e && !ce.includes(e)) show = false;
        if (te && !ct.includes(te)) show = false;
        if (c && !cc.includes(c)) show = false;
        if (d && cf && cf < d) show = false;
        if (h && cf && cf > h) show = false;
        tr.style.display = show ? '' : 'none';
      });
    }
    [fEstado, fTec, fCli, fD, fH].forEach(el => { if (el) { el.addEventListener('input', apply); el.addEventListener('change', apply); } });
  })();

  // Tickets: form (solo creación). Transiciones se gestionan en Kanban
  (function () {
    const form = document.getElementById('ticketForm'); if (!form) return;
    const q = new URLSearchParams(location.search); const id = q.get('id');
    const get = id => document.getElementById(id);
    const elC = get('cliente'), elE = get('equipo'), elD = get('descripcion'), elT = get('tecnico');
    const elPri = get('prioridad'), elCat = get('categoria'), elTags = get('etiquetas'), elSLA = get('slaHoras');
    const elBloq = get('bloqueado'), elMot = get('motivoBloqueo');
    const elFi = get('fechaInicio'), elFl = get('fechaLimite');

    let original = null;
    if (id) {
      const t = store.get('stm.tickets').find(x => x.id === id);
      if (t) {
        original = JSON.parse(JSON.stringify(t));
        elC && (elC.value = t.cliente || '');
        elE && (elE.value = t.equipo || '');
        elD && (elD.value = t.descripcion || '');
        elT && (elT.value = t.tecnico || '');
        elPri && (elPri.value = t.prioridad || 'Media');
        elCat && (elCat.value = t.categoria || 'Otro');
        elTags && (elTags.value = Array.isArray(t.etiquetas) ? t.etiquetas.join(', ') : (t.etiquetas || ''));
        elSLA && (elSLA.value = t.slaHoras ?? '');
        elBloq && (elBloq.value = String(!!t.bloqueado));
        elMot && (elMot.value = t.motivoBloqueo || '');
        elFi && (elFi.value = t.fechaInicio || '');
        elFl && (elFl.value = t.fechaLimite || '');
        // Deshabilitar edición para registros existentes
        Array.from(form.querySelectorAll('input, select, textarea, button[type="submit"]')).forEach(el => {
          if (el.matches('button[type="submit"]')) { el.disabled = true; el.classList.add('disabled'); }
          else { el.readOnly = true; el.disabled = true; }
        });
        const note = document.createElement('div');
        note.className = 'alert alert-info';
        note.textContent = 'La edición de tickets existentes está deshabilitada. Use el tablero Kanban para cambiar de estado.';
        form.prepend(note);
      }
    } else {
      // creación
    }

    function genId() { return `T-${Date.now().toString().slice(-6)}`; }

    form.addEventListener('submit', e => {
      e.preventDefault();

      // Build ticket object
      const etiquetas = (elTags?.value || '')
        .split(',')
        .map(s => s.trim())
        .filter(Boolean);
      const bloqueado = elBloq ? (elBloq.value === 'true') : false;
      const t = original || {};
      const ticket = {
        id: id || genId(),
        cliente: elC?.value || '',
        equipo: elE?.value || '',
        descripcion: elD?.value || '',
        estado: 'Backlog',
        tecnico: elT?.value || '',
        prioridad: elPri?.value || 'Media',
        categoria: elCat?.value || 'Otro',
        etiquetas,
        bloqueado,
        motivoBloqueo: bloqueado ? (elMot?.value || '') : '',
        slaHoras: parseInt(elSLA?.value || '', 10) || (original?.slaHoras ?? 72),
        fechaInicio: elFi?.value || toLocalDateStr(new Date()),
        fechaLimite: elFl?.value || (original?.fechaLimite || ''),
        fechaFin: original?.fechaFin || '',
        duracionHoras: original?.duracionHoras || 0,
        historial: Array.isArray(original?.historial) ? [...original.historial] : []
      };

      // Historial de creación
      if (!original) {
        ticket.historial.push({ ts: nowISO(), de: null, a: 'Backlog', por: 'sistema', nota: 'Creado' });
      }

      // No hay autocierre en creación

      store.upsert('stm.tickets', ticket, x => x.id === ticket.id);
      location.href = BASE + 'tickets/index.html';
    });
  })();

  // Ticket: ver (campos + historial)
  (function () {
    const cont = document.getElementById('ticketView'); if (!cont) return;
    const q = new URLSearchParams(location.search); const id = q.get('id');
    if (!id) { cont.innerHTML = '<div class="alert alert-warning">Falta id de ticket.</div>'; return; }
    const t = store.get('stm.tickets').find(x => x.id === id);
    if (!t) { cont.innerHTML = '<div class="alert alert-info">No se encontró el ticket.</div>'; return; }
    const estado = mapEstadoLegacyToWorkflow(t.estado);
    const hist = Array.isArray(t.historial) ? t.historial : [];
    const etiquetas = Array.isArray(t.etiquetas) ? t.etiquetas : [];
    const html = `<div class="row g-3">
      <div class="col-12 col-md-6"><div class="form-floating"><input class="form-control" readonly value="${t.cliente}"><label>Cliente</label></div></div>
      <div class="col-12 col-md-6"><div class="form-floating"><input class="form-control" readonly value="${t.equipo}"><label>Equipo</label></div></div>
      <div class="col-12"><div class="form-floating"><textarea class="form-control" style="height:120px" readonly>${t.descripcion}</textarea><label>Descripción</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${estado}"><label>Estado</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.tecnico || ''}"><label>Técnico</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.prioridad || ''}"><label>Prioridad</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.categoria || ''}"><label>Categoría</label></div></div>
      <div class="col-12"><div class="form-floating"><input class="form-control" readonly value="${etiquetas.join(', ')}"><label>Etiquetas</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.slaHoras ?? ''}"><label>SLA (horas)</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.bloqueado ? 'Sí' : 'No'}"><label>Bloqueado</label></div></div>
      <div class="col-12"><div class="form-floating"><input class="form-control" readonly value="${t.motivoBloqueo || ''}"><label>Motivo de bloqueo</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.fechaInicio || ''}"><label>Fecha inicio</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.fechaLimite || ''}"><label>Fecha límite</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.fechaFin || ''}"><label>Fecha fin</label></div></div>
      <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.duracionHoras ?? 0}"><label>Duración (h)</label></div></div>
    </div>`;
    cont.innerHTML = html;

    // Tabla historial
    const histBody = document.getElementById('ticketHistorialTbody');
    if (histBody) {
      histBody.innerHTML = '';
      hist.forEach(h => {
        const tr = document.createElement('tr');
        const fecha = h.ts ? (h.ts.replace('T', ' ').slice(0, 16)) : '';
        tr.innerHTML = `<td>${fecha}</td><td>${h.de ?? ''}</td><td>${h.a ?? ''}</td><td>${h.por ?? ''}</td><td>${h.nota ?? ''}</td>`;
        histBody.appendChild(tr);
      });
    }
  })();

  // Inventario: listado
  (function () {
    const tbody = document.getElementById('inventoryTbody'); if (!tbody) return;
    function render() {
      tbody.innerHTML = '';
      const items = window.__store.get('stm.inventory');
      items.forEach(it => {
        const tr = document.createElement('tr');
        const badge = it.stock <= 3 ? (it.stock <= 1 ? 'bg-danger' : 'bg-warning text-dark') : 'bg-success';
        tr.innerHTML = `<td>${it.codigo}</td><td>${it.nombre}</td><td><span class="badge ${badge}">${it.stock}</span></td><td>${it.ubicacion}</td><td><a class=\"btn btn-sm btn-outline-secondary\" href=\"${BASE}inventory/view.html?codigo=${encodeURIComponent(it.codigo)}\">Ver</a> <a class=\"btn btn-sm btn-outline-primary\" href=\"${BASE}inventory/edit.html?codigo=${encodeURIComponent(it.codigo)}\">Editar</a> <button class=\"btn btn-sm btn-outline-danger btn-delete\" data-item=\"${it.codigo}\">Eliminar</button></td>`;
        tbody.appendChild(tr);
      });
    }
    render();
    document.addEventListener('stm:dataReady', render);
  })();

  // Inventario: form y ver
  (function () {
    const form = document.getElementById('inventoryForm'); const view = document.getElementById('inventoryView'); if (!form && !view) return; const q = new URLSearchParams(location.search); const codigo = q.get('codigo'); const get = id => document.getElementById(id);
    if (form) {
      const elCod = get('codigo'), elNom = get('nombre'), elSto = get('stock'), elUbi = get('ubicacion');
      if (codigo) { const it = store.get('stm.inventory').find(x => x.codigo === codigo); if (it) { elCod && (elCod.value = it.codigo); elCod && (elCod.readOnly = true); elNom && (elNom.value = it.nombre || ''); elSto && (elSto.value = it.stock || 0); elUbi && (elUbi.value = it.ubicacion || ''); } }
      form.addEventListener('submit', e => { e.preventDefault(); const item = { codigo: elCod?.value || '', nombre: elNom?.value || '', stock: parseInt(elSto?.value || '0', 10) || 0, ubicacion: elUbi?.value || '' }; store.upsert('stm.inventory', item, x => x.codigo === item.codigo); location.href = BASE + 'inventory/index.html'; });
    }
    if (view) {
      if (!codigo) { view.innerHTML = '<div class="alert alert-warning">Falta código de repuesto.</div>'; return; } const it = store.get('stm.inventory').find(x => x.codigo === codigo); if (!it) { view.innerHTML = '<div class="alert alert-info">No se encontró el repuesto.</div>'; return; } const html = `<div class="row g-3">
        <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.codigo}"><label>Código</label></div></div>
        <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.nombre}"><label>Nombre</label></div></div>
        <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.stock}"><label>Stock</label></div></div>
        <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.ubicacion}"><label>Ubicación</label></div></div>
      </div>`; view.innerHTML = html;
    }
  })();

  // Dashboard KPIs + últimos tickets
  (function () {
    const kPend = document.getElementById('kpiPendientes'); if (!kPend) return;
    function render() {
      const tickets = window.__store.get('stm.tickets');
      const inv = window.__store.get('stm.inventory');
      const estados = t => mapEstadoLegacyToWorkflow(t.estado || '');
      const pendientesSet = new Set(['Backlog','Asignado','En diagnóstico','En reparación','En espera','En prueba']);
      const progresoSet = new Set(['Asignado','En diagnóstico','En reparación']);
      const cerradosSet = new Set(['Listo para entrega','Entregado','Cerrado']);
      const pend = tickets.filter(t => pendientesSet.has(estados(t))).length;
      const prog = tickets.filter(t => progresoSet.has(estados(t))).length;
      const cerr = tickets.filter(t => (cerradosSet.has(estados(t)) || /resuelto/i.test(t.estado || ''))).length;
      const invBajo = inv.filter(i => i.stock <= 3).length;
      kPend.textContent = pend;
      const kp = (id, v) => { const el = document.getElementById(id); if (el) el.textContent = v; };
      kp('kpiProgreso', prog); kp('kpiCerrados', cerr); kp('kpiInvBajo', invBajo);
      const tbody = document.getElementById('dashTicketsTbody');
      if (tbody) {
        tbody.innerHTML = '';
        const latest = tickets.slice(-5).reverse();
        latest.forEach(t => {
          const est = estados(t);
          const tr = document.createElement('tr');
          tr.innerHTML = `<td>#${t.id}</td><td>${t.cliente}</td><td>${t.equipo}</td><td>${t.descripcion}</td><td><span class="badge ${badgeClass(est)}">${est}</span></td><td>${t.tecnico || '-'}</td><td>${t.fechaLimite || ''}</td>`;
          tbody.appendChild(tr);
        });
      }
    }
    render();
    document.addEventListener('stm:dataReady', render);
  })();

  // Reportes: métricas + tablas
  (function () {
    const k = document.getElementById('kpiTiempoProm'); if (!k) return;
    function render() {
      const tickets = window.__store.get('stm.tickets');
      const estados = t => mapEstadoLegacyToWorkflow(t.estado || '');
      const cerradosSet = new Set(['Listo para entrega','Entregado','Cerrado']);
      const cerr = tickets.filter(t => cerradosSet.has(estados(t)) || /resuelto/i.test(t.estado || ''));
      const tiempo = (cerr.reduce((s, t) => s + (t.duracionHoras || 0), 0) / (cerr.length || 1));
      k.textContent = `${tiempo.toFixed(1)} h`;
      const tasa = (cerr.length / (tickets.length || 1)) * 100;
      // SLA cumplido si duracionHoras <= slaHoras
      const sla = (cerr.filter(t => (t.duracionHoras || 0) <= (parseInt(t.slaHoras || '0', 10) || 0)).length / (cerr.length || 1)) * 100;
      // Backlog = estados que NO estén en {Entregado, Cerrado}
      const backlog = tickets.filter(t => {
        const e = estados(t);
        return !(e === 'Entregado' || e === 'Cerrado');
      }).length;
      const set = (id, v) => { const el = document.getElementById(id); if (el) el.textContent = v; };
      set('kpiTasaResol', `${tasa.toFixed(0)}%`);
      set('kpiSLA', `${sla.toFixed(0)}%`);
      set('kpiBacklog', backlog);

      const prod = document.getElementById('prodTbody');
      if (prod) {
        prod.innerHTML = '';
        const map = new Map();
        cerr.forEach(t => { const key = t.tecnico || '-'; const o = map.get(key) || { c: 0, h: 0 }; o.c++; o.h += t.duracionHoras || 0; map.set(key, o); });
        Array.from(map.entries()).forEach(([tec, o]) => { const tr = document.createElement('tr'); tr.innerHTML = `<td>${tec}</td><td>${o.c}</td><td>${(o.h / (o.c || 1)).toFixed(1)}</td>`; prod.appendChild(tr); });
      }

      const byState = document.getElementById('byStateTbody');
      if (byState) {
        byState.innerHTML = '';
        const estadosLista = (window.__workflow?.estados) || ['Backlog','Asignado','En diagn�stico','En reparaci�n','En espera','En prueba','Listo para entrega','Entregado','Cerrado'];
        const counts = Object.fromEntries(estadosLista.map(e => [e, 0]));
        tickets.forEach(t => { const e = estados(t); if (counts[e] !== undefined) counts[e]++; });
        const total = tickets.length || 1;
        estadosLista.forEach(label => { const c = counts[label]; const pct = (c / total * 100).toFixed(0) + '%'; const tr = document.createElement('tr'); tr.innerHTML = `<td><span class="badge ${badgeClass(label)}">${label}</span></td><td>${c}</td><td>${pct}</td>`; byState.appendChild(tr); });
      }

      const det = document.getElementById('reportTableBody');
      if (det) { det.innerHTML = ''; tickets.forEach(t => { const tr = document.createElement('tr'); tr.innerHTML = `<td>${t.id}</td><td>${t.cliente}</td><td>${mapEstadoLegacyToWorkflow(t.estado)}</td><td>${t.tecnico || '-'}</td><td>${t.fechaFin || t.fechaLimite || ''}</td>`; det.appendChild(tr); }); }
    }
    render();
    document.addEventListener('stm:dataReady', render);
  })();

})();

// Botón para recargar datos desde JSON (en reportes)
document.addEventListener('DOMContentLoaded', function () {
  const btn = document.getElementById('btnReloadData');
  if (!btn) return;
  btn.addEventListener('click', async function () {
    localStorage.clear();
    try {
      const p = location.pathname.replace(/\\/g, '/');
      const i = p.indexOf('/frontend/pages/');
      const basePages = i !== -1 ? p.slice(0, i + '/frontend/pages/'.length) : '/frontend/pages/';
      const dataBase = basePages.replace(/pages\/$/, 'data/');
      const [ticketsRes, inventoryRes] = await Promise.all([
        fetch(dataBase + 'tickets.json'),
        fetch(dataBase + 'inventory.json')
      ]);
      if (!ticketsRes.ok || !inventoryRes.ok) throw new Error('HTTP ' + ticketsRes.status + '/' + inventoryRes.status);
      const [tickets, inventory] = await Promise.all([ticketsRes.json(), inventoryRes.json()]);
      localStorage.setItem('stm.tickets', JSON.stringify(tickets));
      localStorage.setItem('stm.inventory', JSON.stringify(inventory));
      localStorage.setItem('stm.seededV1', '1');
      document.dispatchEvent(new CustomEvent('stm:dataReady'));
      alert('Datos recargados desde JSON');
    } catch (e) {
      alert('No se pudo recargar datos');
    }
  });
});


