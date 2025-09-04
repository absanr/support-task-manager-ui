// Reusa la lógica simulada del proyecto anterior: store, tickets, inventario, reportes, modal borrar, year.
(function () {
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
  const yearEl = document.getElementById('year');
  if (yearEl) yearEl.textContent = new Date().getFullYear();

  const store = {
    get(key) { try { return JSON.parse(localStorage.getItem(key) || '[]'); } catch { return []; } },
    set(key, arr) { localStorage.setItem(key, JSON.stringify(arr || [])); },
    upsert(key, item, matchFn) { const list = this.get(key); const i = list.findIndex(matchFn); if (i >= 0) list[i] = item; else list.push(item); this.set(key, list); return item; },
    remove(key, matchFn) { this.set(key, this.get(key).filter(i => !matchFn(i))); }
  };
  window.__store = store;

  // Seed data from JSON if storage empty
  (function () {
    const seeded = localStorage.getItem('stm.seededV1');
    if (seeded) return;
    const dataBase = (function () { try { return new URL('../data/', document.currentScript.src).pathname; } catch { return '/frontend/data/'; } })();
    Promise.all([
      fetch(dataBase + 'tickets.json').then(r => r.json()),
      fetch(dataBase + 'inventory.json').then(r => r.json())
    ]).then(([tickets, inventory]) => {
      localStorage.setItem('stm.tickets', JSON.stringify(tickets));
      localStorage.setItem('stm.inventory', JSON.stringify(inventory));
      localStorage.setItem('stm.seededV1', '1');
      document.dispatchEvent(new CustomEvent('stm:dataReady'));
    }).catch(() => {
      // no-op on failure
    });
  })();
  // opcional para depurar

  // Modal eliminar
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

  // Util
  function badgeClass(estado) { const e = (estado || '').toLowerCase(); if (e.includes('pendiente')) return 'bg-warning text-dark'; if (e.includes('progreso')) return 'bg-primary'; if (e.includes('resuelto')) return 'bg-success'; if (e.includes('entregado')) return 'bg-dark'; return 'bg-secondary'; }

  // Tickets: listado y filtros
  (function () {
    const tbody = document.getElementById('ticketsTbody'); if (!tbody) return;
    const saved = store.get('stm.tickets');
    const current = new Set(Array.from(tbody.querySelectorAll('tr')).map(r => (r.cells[0]?.innerText || '').replace('#', '').trim()));
    for (const t of saved) {
      if (current.has(t.id)) continue; const tr = document.createElement('tr'); tr.innerHTML = `
      <td>#${t.id}</td>
      <td>${t.cliente}</td>
      <td>${t.equipo}</td>
      <td>${t.descripcion}</td>
      <td><span class="badge ${badgeClass(t.estado)}">${t.estado}</span></td>
      <td>${t.tecnico || '-'}</td>
      <td>${t.fechaLimite || ''}</td>
      <td>
        <a href="${BASE}tickets/view.html?id=${t.id}" class="btn btn-sm btn-outline-secondary">Ver</a>
        <a href="${BASE}tickets/edit.html?id=${t.id}" class="btn btn-sm btn-outline-primary">Editar</a>
        <button class="btn btn-sm btn-outline-danger btn-delete" data-item="#${t.id}">Eliminar</button>
      </td>`; tbody.appendChild(tr);
    }
    const fEstado = document.getElementById('filterEstado'); const fTec = document.getElementById('filterTecnico'); const fCli = document.getElementById('filterCliente'); const fD = document.getElementById('filterDesde'); const fH = document.getElementById('filterHasta');
    function apply() { const e = (fEstado?.value || '').toLowerCase(), te = (fTec?.value || '').toLowerCase(), c = (fCli?.value || '').toLowerCase(), d = fD?.value ? new Date(fD.value) : null, h = fH?.value ? new Date(fH.value) : null; Array.from(tbody.querySelectorAll('tr')).forEach(tr => { const cc = (tr.cells[1]?.innerText || '').toLowerCase(); const ce = (tr.cells[4]?.innerText || '').toLowerCase(); const ct = (tr.cells[5]?.innerText || '').toLowerCase(); const cf = tr.cells[6]?.innerText ? new Date(tr.cells[6].innerText) : null; let show = true; if (e && !ce.includes(e)) show = false; if (te && !ct.includes(te)) show = false; if (c && !cc.includes(c)) show = false; if (d && cf && cf < d) show = false; if (h && cf && cf > h) show = false; tr.style.display = show ? '' : 'none'; }); }
    [fEstado, fTec, fCli, fD, fH].forEach(el => { if (el) { el.addEventListener('input', apply); el.addEventListener('change', apply); } });
  })();

  // Ticket: form (crear/editar)
  (function () { const form = document.getElementById('ticketForm'); if (!form) return; const q = new URLSearchParams(location.search); const id = q.get('id'); const get = id => document.getElementById(id); const elC = get('cliente'), elE = get('equipo'), elD = get('descripcion'), elEs = get('estado'), elT = form.querySelector('input[placeholder^="Ej. Luis"], input[placeholder*="Luis"]'), elFi = get('fechaInicio'), elFl = get('fechaLimite'); if (id) { const t = store.get('stm.tickets').find(x => x.id === id); if (t) { elC && (elC.value = t.cliente || ''); elE && (elE.value = t.equipo || ''); elD && (elD.value = t.descripcion || ''); elEs && (elEs.value = t.estado || 'Pendiente'); elT && (elT.value = t.tecnico || ''); elFi && (elFi.value = t.fechaInicio || ''); elFl && (elFl.value = t.fechaLimite || ''); } } form.addEventListener('submit', e => { e.preventDefault(); const ticket = { id: id || genId(), cliente: elC?.value || '', equipo: elE?.value || '', descripcion: elD?.value || '', estado: elEs?.value || 'Pendiente', tecnico: elT?.value || '', fechaInicio: elFi?.value || '', fechaLimite: elFl?.value || '' }; store.upsert('stm.tickets', ticket, x => x.id === ticket.id); location.href = BASE + 'tickets/index.html'; }); function genId() { return `T-${Date.now().toString().slice(-6)}`; } })();

  // Ticket: ver (solo lectura)
  (function () {
    const cont = document.getElementById('ticketView'); if (!cont) return; const q = new URLSearchParams(location.search); const id = q.get('id'); if (!id) { cont.innerHTML = '<div class="alert alert-warning">Falta id de ticket.</div>'; return; } const t = store.get('stm.tickets').find(x => x.id === id); if (!t) { cont.innerHTML = '<div class="alert alert-info">No se encontró el ticket. Quizá es de muestra de la tabla.</div>'; return; } const html = `<div class="row g-3">
    <div class="col-12 col-md-6"><div class="form-floating"><input class="form-control" readonly value="${t.cliente}"><label>Cliente</label></div></div>
    <div class="col-12 col-md-6"><div class="form-floating"><input class="form-control" readonly value="${t.equipo}"><label>Equipo</label></div></div>
    <div class="col-12"><div class="form-floating"><textarea class="form-control" style="height:120px" readonly>${t.descripcion}</textarea><label>Descripción</label></div></div>
    <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.estado}"><label>Estado</label></div></div>
    <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.tecnico || ''}"><label>Técnico</label></div></div>
    <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.fechaInicio || ''}"><label>Fecha inicio</label></div></div>
    <div class="col-sm-6 col-lg-3"><div class="form-floating"><input class="form-control" readonly value="${t.fechaLimite || ''}"><label>Fecha límite</label></div></div>
  </div>`; cont.innerHTML = html;
  })();

  // Inventario: form (crear/editar) y ver
  ; (function () {
    const form = document.getElementById('inventoryForm'); const view = document.getElementById('inventoryView'); if (!form && !view) return; const q = new URLSearchParams(location.search); const codigo = q.get('codigo'); const get = id => document.getElementById(id);
    if (form) { const elCod = get('codigo'), elNom = get('nombre'), elSto = get('stock'), elUbi = get('ubicacion'); if (codigo) { const it = store.get('stm.inventory').find(x => x.codigo === codigo); if (it) { elCod && (elCod.value = it.codigo); elCod && (elCod.readOnly = true); elNom && (elNom.value = it.nombre || ''); elSto && (elSto.value = it.stock || 0); elUbi && (elUbi.value = it.ubicacion || ''); } } form.addEventListener('submit', e => { e.preventDefault(); const item = { codigo: elCod?.value || '', nombre: elNom?.value || '', stock: parseInt(elSto?.value || '0', 10) || 0, ubicacion: elUbi?.value || '' }; store.upsert('stm.inventory', item, x => x.codigo === item.codigo); location.href = BASE + 'inventory/index.html'; }); }
    if (view) {
      if (!codigo) { view.innerHTML = '<div class="alert alert-warning">Falta código de repuesto.</div>'; return; } const it = store.get('stm.inventory').find(x => x.codigo === codigo); if (!it) { view.innerHTML = '<div class="alert alert-info">No se encontró el repuesto. Quizá es de muestra de la tabla.</div>'; return; } const html = `<div class="row g-3">
      <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.codigo}"><label>código</label></div></div>
      <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.nombre}"><label>Nombre</label></div></div>
      <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.stock}"><label>Stock</label></div></div>
      <div class="col-sm-6"><div class="form-floating"><input class="form-control" readonly value="${it.ubicacion}"><label>Ubicación</label></div></div>
    </div>`; view.innerHTML = html;
    }
  })();

  // Reportes: CSV/PDF simulado + fórmulas visibles
  (function () {
    const btnCSV = document.getElementById('btnExportCSV'); const btnPDF = document.getElementById('btnExportPDF'); const table = document.getElementById('reportTable'); if (btnCSV && table) { btnCSV.addEventListener('click', () => { const csv = [...table.querySelectorAll('tr')].map(r => [...r.querySelectorAll('th,td')].map(c => `"${(c.innerText || '').replace(/\"/g, '"')}"`).join(',')).join('\n'); const blob = new Blob([csv], { type: 'text/csv' }); const a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = 'reporte_tickets.csv'; document.body.appendChild(a); a.click(); URL.revokeObjectURL(a.href); a.remove(); }); } if (btnPDF) { btnPDF.addEventListener('click', () => alert('Exportación a PDF simulada. (Integración pendiente)')); }
  })();

  // Dashboard KPIs + últimos tickets desde store/JSON
  ; (function () {
    const kPend = document.getElementById('kpiPendientes'); if (!kPend) return;
    function render() {
      const tickets = window.__store.get('stm.tickets');
      const inv = window.__store.get('stm.inventory');
      const pend = tickets.filter(t => /pendiente/i.test(t.estado)).length;
      const prog = tickets.filter(t => /progreso/i.test(t.estado)).length;
      const cerr = tickets.filter(t => /(resuelto|entregado)/i.test(t.estado)).length;
      const invBajo = inv.filter(i => i.stock <= 3).length;
      kPend.textContent = pend;
      const kp = (id, v) => { const el = document.getElementById(id); if (el) el.textContent = v; };
      kp('kpiProgreso', prog); kp('kpiCerrados', cerr); kp('kpiInvBajo', invBajo);
      const tbody = document.getElementById('dashTicketsTbody');
      if (tbody) {
        tbody.innerHTML = '';
        const latest = tickets.slice(-5).reverse();
        latest.forEach(t => {
          const tr = document.createElement('tr');
          tr.innerHTML = `<td>#${t.id}</td><td>${t.cliente}</td><td>${t.equipo}</td><td>${t.descripcion}</td><td><span class="badge ${badgeClass(t.estado)}">${t.estado}</span></td><td>${t.tecnico || '-'}</td><td>${t.fechaLimite || ''}</td>`;
          tbody.appendChild(tr);
        });
      }
    }
    render();
    document.addEventListener('stm:dataReady', render);
  })();

  // Reportes desde store/JSON
  ; (function () {
    const k = document.getElementById('kpiTiempoProm'); if (!k) return;
    function render() {
      const tickets = window.__store.get('stm.tickets');
      const cerr = tickets.filter(t => /(resuelto|entregado)/i.test(t.estado));
      const tiempo = (cerr.reduce((s, t) => s + (t.duracionHoras || 0), 0) / (cerr.length || 1));
      k.textContent = `${tiempo.toFixed(1)} h`;
      const tasa = (cerr.length / (tickets.length || 1)) * 100;
      const sla = (cerr.filter(t => (t.duracionHoras || 0) <= 3).length / (cerr.length || 1)) * 100;
      const backlog = tickets.filter(t => /(pendiente|progreso)/i.test(t.estado)).length;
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
        const counts = { Pendiente: 0, 'En Progreso': 0, Resuelto: 0, Entregado: 0 };
        tickets.forEach(t => { if (/pendiente/i.test(t.estado)) counts.Pendiente++; else if (/progreso/i.test(t.estado)) counts['En Progreso']++; else if (/resuelto/i.test(t.estado)) counts.Resuelto++; else if (/entregado/i.test(t.estado)) counts.Entregado++; });
        const total = tickets.length || 1;
        const rows = [['Pendiente', 'bg-warning text-dark'], ['En Progreso', 'bg-primary'], ['Resuelto', 'bg-success'], ['Entregado', 'bg-dark']];
        rows.forEach(([label, cls]) => { const c = counts[label]; const pct = (c / total * 100).toFixed(0) + '%'; const tr = document.createElement('tr'); tr.innerHTML = `<td><span class="badge ${cls}">${label}</span></td><td>${c}</td><td>${pct}</td>`; byState.appendChild(tr); });
      }
      const det = document.getElementById('reportTableBody');
      if (det) { det.innerHTML = ''; tickets.forEach(t => { const tr = document.createElement('tr'); tr.innerHTML = `<td>${t.id}</td><td>${t.cliente}</td><td>${t.estado}</td><td>${t.tecnico || '-'}</td><td>${t.fechaFin || t.fechaLimite || ''}</td>`; det.appendChild(tr); }); }
    }
    render();
    document.addEventListener('stm:dataReady', render);
  })();

  // Inventario: listado desde store/JSON
  ; (function () {
    const tbody = document.getElementById('inventoryTbody'); if (!tbody) return;
    function render() {
      tbody.innerHTML = '';
      const items = window.__store.get('stm.inventory');
      items.forEach(it => { const tr = document.createElement('tr'); const badge = it.stock <= 3 ? (it.stock <= 1 ? 'bg-danger' : 'bg-warning text-dark') : 'bg-success'; tr.innerHTML = `<td>${it.codigo}</td><td>${it.nombre}</td><td><span class="badge ${badge}">${it.stock}</span></td><td>${it.ubicacion}</td><td><a class=\"btn btn-sm btn-outline-secondary\" href=\"${BASE}inventory/view.html?codigo=${encodeURIComponent(it.codigo)}\">Ver</a> <a class=\"btn btn-sm btn-outline-primary\" href=\"${BASE}inventory/edit.html?codigo=${encodeURIComponent(it.codigo)}\">Editar</a> <button class=\"btn btn-sm btn-outline-danger btn-delete\" data-item=\"${it.codigo}\">Eliminar</button></td>`; tbody.appendChild(tr); });
    }
    render();
    document.addEventListener('stm:dataReady', render);
  })();
})();





// Botón para recargar datos desde JSON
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


