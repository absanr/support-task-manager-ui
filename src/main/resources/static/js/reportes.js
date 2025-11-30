/**
 * SOPORTI - Sistema de Reportes y Metricas
 * Maneja calculos, filtros y visualizacion de datos
 * @author Grupo 7
 * @version 1.0
 */

// ============================================================================
// VARIABLES GLOBALES
// ============================================================================

let ticketsOriginales = [];
let ticketsFiltrados = [];
let tickets = [];

// ============================================================================
// CONFIGURACION DE COLORES
// ============================================================================

const COLORES_ESTADO = {
    'BACKLOG': 'secondary',
    'TODO': 'info',
    'EN_PROGRESO': 'primary',
    'REVISANDO': 'warning',
    'BLOQUEADO': 'danger',
    'COMPLETADO': 'success',
    'CERRADO': 'dark'
};

const COLORES_PRIORIDAD = {
    'CRITICA': 'danger',
    'ALTA': 'warning',
    'MEDIA': 'info',
    'BAJA': 'secondary'
};

// ============================================================================
// FUNCIONES DE CALCULO DE KPIs
// ============================================================================

/**
 * Calcula y actualiza los KPIs principales
 */
function calcularKPIs() {
    const total = tickets.length;
    const resueltos = tickets.filter(t => 
        t.estado === 'COMPLETADO' || t.estado === 'CERRADO'
    ).length;
    
    const tasaResolucion = total > 0 ? ((resueltos / total) * 100).toFixed(1) : 0;
    
    // Calcular tiempo promedio
    let sumaHoras = 0;
    let contadorConTiempo = 0;
    tickets.forEach(t => {
        if (t.duracionHoras && t.duracionHoras > 0) {
            sumaHoras += t.duracionHoras;
            contadorConTiempo++;
        }
    });
    const tiempoPromedio = contadorConTiempo > 0 ? 
        (sumaHoras / contadorConTiempo).toFixed(1) : 0;
    
    // Calcular SLA
    const ticketsConSLA = tickets.filter(t => t.slaHoras > 0);
    const slaCount = ticketsConSLA.length;
    const slaCumplidos = ticketsConSLA.filter(t => {
        if (t.estado === 'COMPLETADO' || t.estado === 'CERRADO') {
            return t.duracionHoras <= t.slaHoras;
        }
        return false;
    }).length;
    const porcentajeSLA = slaCount > 0 ? 
        ((slaCumplidos / slaCount) * 100).toFixed(1) : 0;
    
    // Actualizar UI
    document.getElementById('kpiResueltos').textContent = resueltos;
    document.getElementById('tasaResolucion').textContent = 
        `${tasaResolucion}% de resolucion`;
    document.getElementById('kpiTiempoPromedio').textContent = 
        `${tiempoPromedio}h`;
    document.getElementById('kpiSLA').textContent = `${porcentajeSLA}%`;
    document.getElementById('slaDetalle').textContent = 
        `${slaCumplidos} de ${slaCount} tickets`;
}

// ============================================================================
// FUNCIONES DE GENERACION DE TABLAS
// ============================================================================

/**
 * Genera la tabla de tickets por estado
 */
function generarTablaEstados() {
    const conteo = {};
    tickets.forEach(t => {
        conteo[t.estado] = (conteo[t.estado] || 0) + 1;
    });
    
    const tbody = document.getElementById('tablaEstados');
    tbody.innerHTML = '';
    
    Object.entries(conteo).forEach(([estado, cantidad]) => {
        const porcentaje = ((cantidad / tickets.length) * 100).toFixed(1);
        const color = COLORES_ESTADO[estado] || 'secondary';
        
        tbody.innerHTML += `
            <tr>
                <td>
                    <span class="badge bg-${color}-subtle text-${color}">
                        ${estado.replace(/_/g, ' ')}
                    </span>
                </td>
                <td class="text-center fw-bold">${cantidad}</td>
                <td class="text-end">
                    <div class="progress" style="height: 20px;">
                        <div class="progress-bar bg-${color}" role="progressbar" 
                             style="width: ${porcentaje}%" 
                             aria-valuenow="${porcentaje}" aria-valuemin="0" aria-valuemax="100">
                            ${porcentaje}%
                        </div>
                    </div>
                </td>
            </tr>
        `;
    });
}

/**
 * Genera la tabla de tickets por prioridad
 */
function generarTablaPrioridades() {
    const conteo = {};
    tickets.forEach(t => {
        const prioridad = t.prioridad || 'SIN PRIORIDAD';
        conteo[prioridad] = (conteo[prioridad] || 0) + 1;
    });
    
    const tbody = document.getElementById('tablaPrioridades');
    tbody.innerHTML = '';
    
    const orden = ['CRITICA', 'ALTA', 'MEDIA', 'BAJA', 'SIN PRIORIDAD'];
    orden.forEach(prioridad => {
        if (conteo[prioridad]) {
            const cantidad = conteo[prioridad];
            const porcentaje = ((cantidad / tickets.length) * 100).toFixed(1);
            const color = COLORES_PRIORIDAD[prioridad] || 'secondary';
            
            tbody.innerHTML += `
                <tr>
                    <td>
                        <span class="badge bg-${color}-subtle text-${color}">
                            ${prioridad}
                        </span>
                    </td>
                    <td class="text-center fw-bold">${cantidad}</td>
                    <td class="text-end">
                        <div class="progress" style="height: 20px;">
                            <div class="progress-bar bg-${color}" role="progressbar" 
                                 style="width: ${porcentaje}%" 
                                 aria-valuenow="${porcentaje}" aria-valuemin="0" aria-valuemax="100">
                                ${porcentaje}%
                            </div>
                        </div>
                    </td>
                </tr>
            `;
        }
    });
}

/**
 * Genera la tabla de tickets por categoria
 */
function generarTablaCategorias() {
    const conteo = {};
    tickets.forEach(t => {
        const categoria = t.categoria || 'SIN CATEGORIA';
        conteo[categoria] = (conteo[categoria] || 0) + 1;
    });
    
    const tbody = document.getElementById('tablaCategorias');
    tbody.innerHTML = '';
    
    Object.entries(conteo)
        .sort((a, b) => b[1] - a[1])
        .forEach(([categoria, cantidad]) => {
            const porcentaje = ((cantidad / tickets.length) * 100).toFixed(1);
            
            tbody.innerHTML += `
                <tr>
                    <td>${categoria}</td>
                    <td class="text-center fw-bold">${cantidad}</td>
                    <td class="text-end">
                        <div class="progress" style="height: 20px;">
                            <div class="progress-bar bg-primary" role="progressbar" 
                                 style="width: ${porcentaje}%" 
                                 aria-valuenow="${porcentaje}" aria-valuemin="0" aria-valuemax="100">
                                ${porcentaje}%
                            </div>
                        </div>
                    </td>
                </tr>
            `;
        });
}

/**
 * Genera la tabla de productividad por tecnico
 */
function generarTablaTecnicos() {
    const tecnicos = {};
    
    tickets.forEach(t => {
        const tecnico = t.tecnicoAsignado || 'SIN ASIGNAR';
        if (!tecnicos[tecnico]) {
            tecnicos[tecnico] = {
                asignados: 0,
                resueltos: 0,
                tiempoTotal: 0,
                contador: 0
            };
        }
        
        tecnicos[tecnico].asignados++;
        
        if (t.estado === 'COMPLETADO' || t.estado === 'CERRADO') {
            tecnicos[tecnico].resueltos++;
            if (t.duracionHoras) {
                tecnicos[tecnico].tiempoTotal += t.duracionHoras;
                tecnicos[tecnico].contador++;
            }
        }
    });
    
    const tbody = document.getElementById('tablaTecnicos');
    tbody.innerHTML = '';
    
    Object.entries(tecnicos)
        .sort((a, b) => b[1].resueltos - a[1].resueltos)
        .forEach(([tecnico, datos]) => {
            const tiempoProm = datos.contador > 0 ? 
                (datos.tiempoTotal / datos.contador).toFixed(1) : '-';
            
            tbody.innerHTML += `
                <tr>
                    <td>
                        <i class="fa-solid fa-user-circle me-2"></i>
                        ${tecnico}
                    </td>
                    <td class="text-center">${datos.asignados}</td>
                    <td class="text-center fw-bold text-success">${datos.resueltos}</td>
                    <td class="text-end">${tiempoProm}h</td>
                </tr>
            `;
        });
}

/**
 * Genera las tarjetas de estado SLA
 */
function generarEstadoSLA() {
    const enTiempo = tickets.filter(t => {
        if (t.slaHoras > 0 && t.estado !== 'COMPLETADO' && t.estado !== 'CERRADO') {
            return !t.duracionHoras || t.duracionHoras < t.slaHoras;
        }
        return false;
    }).length;
    
    const enRiesgo = tickets.filter(t => {
        if (t.slaHoras > 0 && t.estado !== 'COMPLETADO' && t.estado !== 'CERRADO') {
            return t.duracionHoras && 
                   t.duracionHoras >= (t.slaHoras * 0.7) && 
                   t.duracionHoras < t.slaHoras;
        }
        return false;
    }).length;
    
    const vencidos = tickets.filter(t => {
        if (t.slaHoras > 0 && t.estado !== 'COMPLETADO' && t.estado !== 'CERRADO') {
            return t.duracionHoras && t.duracionHoras >= t.slaHoras;
        }
        return false;
    }).length;
    
    const container = document.getElementById('slaCards');
    container.innerHTML = `
        <div class="col-12 col-md-4">
            <div class="card border-success">
                <div class="card-body text-center">
                    <i class="fa-solid fa-circle-check fa-2x text-success mb-2"></i>
                    <h3 class="mb-0">${enTiempo}</h3>
                    <small class="text-muted">En Tiempo</small>
                </div>
            </div>
        </div>
        <div class="col-12 col-md-4">
            <div class="card border-warning">
                <div class="card-body text-center">
                    <i class="fa-solid fa-triangle-exclamation fa-2x text-warning mb-2"></i>
                    <h3 class="mb-0">${enRiesgo}</h3>
                    <small class="text-muted">En Riesgo</small>
                </div>
            </div>
        </div>
        <div class="col-12 col-md-4">
            <div class="card border-danger">
                <div class="card-body text-center">
                    <i class="fa-solid fa-circle-xmark fa-2x text-danger mb-2"></i>
                    <h3 class="mb-0">${vencidos}</h3>
                    <small class="text-muted">Vencidos</small>
                </div>
            </div>
        </div>
    `;
}

/**
 * Genera la tabla detallada de tickets
 */
function generarTablaDetalle() {
    const tbody = document.querySelector('#tablaDetalle tbody');
    tbody.innerHTML = '';
    
    tickets.slice(0, 50).forEach(t => {
        const colorEstado = COLORES_ESTADO[t.estado] || 'secondary';
        const colorPrioridad = COLORES_PRIORIDAD[t.prioridad] || 'secondary';
        
        // Formatear fecha
        let fechaCreacion = '-';
        if (t.fechaCreacion) {
            const fecha = new Date(t.fechaCreacion);
            fechaCreacion = fecha.toLocaleDateString('es-ES', {
                day: '2-digit',
                month: '2-digit',
                year: 'numeric'
            });
        }
        
        tbody.innerHTML += `
            <tr onclick="window.location.href='/tickets/${t.id}'" style="cursor: pointer;">
                <td><code>${t.id.substring(0, 8)}</code></td>
                <td>${t.cliente || '-'}</td>
                <td>
                    <span class="badge bg-${colorEstado}-subtle text-${colorEstado}">
                        ${t.estado.replace(/_/g, ' ')}
                    </span>
                </td>
                <td>
                    <span class="badge bg-${colorPrioridad}-subtle text-${colorPrioridad}">
                        ${t.prioridad || '-'}
                    </span>
                </td>
                <td>${t.categoria || '-'}</td>
                <td>${t.tecnicoAsignado || 'Sin asignar'}</td>
                <td>
                    ${t.slaHoras > 0 ? t.slaHoras + 'h' : '-'}
                </td>
                <td>${fechaCreacion}</td>
            </tr>
        `;
    });
    
    if (tickets.length > 50) {
        tbody.innerHTML += `
            <tr>
                <td colspan="8" class="text-center text-muted">
                    <em>Mostrando 50 de ${tickets.length} tickets</em>
                </td>
            </tr>
        `;
    }
}

// ============================================================================
// FUNCIONES DE FILTRADO
// ============================================================================

/**
 * Puebla el select de tecnicos con los datos disponibles
 */
function poblarSelectTecnicos() {
    const tecnicos = new Set();
    ticketsOriginales.forEach(t => {
        if (t.tecnicoAsignado) {
            tecnicos.add(t.tecnicoAsignado);
        }
    });
    
    const select = document.getElementById('filtroTecnico');
    const opcionTodos = select.querySelector('option[value=""]');
    select.innerHTML = '';
    select.appendChild(opcionTodos);
    
    Array.from(tecnicos).sort().forEach(tecnico => {
        const option = document.createElement('option');
        option.value = tecnico;
        option.textContent = tecnico;
        select.appendChild(option);
    });
}

/**
 * Aplica los filtros seleccionados
 */
function aplicarFiltros() {
    const filtros = {
        fechaDesde: document.getElementById('fechaDesde').value,
        fechaHasta: document.getElementById('fechaHasta').value,
        estado: document.getElementById('filtroEstado').value,
        prioridad: document.getElementById('filtroPrioridad').value,
        categoria: document.getElementById('filtroCategoria').value,
        tecnico: document.getElementById('filtroTecnico').value,
        sla: document.getElementById('filtroSLA').value,
        cliente: document.getElementById('filtroCliente').value.toLowerCase()
    };

    ticketsFiltrados = ticketsOriginales.filter(ticket => {
        // Filtro por fecha
        if (filtros.fechaDesde && ticket.fechaCreacion) {
            const fechaTicket = new Date(ticket.fechaCreacion);
            const fechaDesde = new Date(filtros.fechaDesde);
            if (fechaTicket < fechaDesde) return false;
        }
        
        if (filtros.fechaHasta && ticket.fechaCreacion) {
            const fechaTicket = new Date(ticket.fechaCreacion);
            const fechaHasta = new Date(filtros.fechaHasta);
            fechaHasta.setHours(23, 59, 59, 999);
            if (fechaTicket > fechaHasta) return false;
        }

        // Filtro por estado
        if (filtros.estado && ticket.estado !== filtros.estado) return false;

        // Filtro por prioridad
        if (filtros.prioridad && ticket.prioridad !== filtros.prioridad) return false;

        // Filtro por categoria
        if (filtros.categoria && ticket.categoria !== filtros.categoria) return false;

        // Filtro por tecnico
        if (filtros.tecnico && ticket.tecnicoAsignado !== filtros.tecnico) return false;

        // Filtro por SLA
        if (filtros.sla) {
            if (filtros.sla === 'EN_TIEMPO') {
                if (ticket.estado === 'COMPLETADO' || ticket.estado === 'CERRADO') return false;
                if (!ticket.slaHoras || ticket.slaHoras === 0) return false;
                if (ticket.duracionHoras && ticket.duracionHoras >= ticket.slaHoras * 0.7) return false;
            } else if (filtros.sla === 'EN_RIESGO') {
                if (ticket.estado === 'COMPLETADO' || ticket.estado === 'CERRADO') return false;
                if (!ticket.slaHoras || ticket.slaHoras === 0) return false;
                if (!ticket.duracionHoras) return false;
                if (ticket.duracionHoras < ticket.slaHoras * 0.7 || ticket.duracionHoras >= ticket.slaHoras) return false;
            } else if (filtros.sla === 'VENCIDO') {
                if (ticket.estado === 'COMPLETADO' || ticket.estado === 'CERRADO') return false;
                if (!ticket.slaHoras || ticket.slaHoras === 0) return false;
                if (!ticket.duracionHoras || ticket.duracionHoras < ticket.slaHoras) return false;
            } else if (filtros.sla === 'COMPLETADO') {
                if (ticket.estado !== 'COMPLETADO' && ticket.estado !== 'CERRADO') return false;
            }
        }

        // Filtro por cliente
        if (filtros.cliente && !ticket.cliente?.toLowerCase().includes(filtros.cliente)) return false;

        return true;
    });

    // Actualizar tickets globales y regenerar todo
    tickets.length = 0;
    tickets.push(...ticketsFiltrados);
    
    actualizarReportes();
    
    // Mostrar mensaje
    const total = ticketsFiltrados.length;
    const mensaje = total === ticketsOriginales.length 
        ? 'Mostrando todos los tickets' 
        : `Filtrado: ${total} de ${ticketsOriginales.length} tickets`;
    
    mostrarMensajeFiltro(mensaje, total < ticketsOriginales.length);
}

/**
 * Limpia todos los filtros aplicados
 */
function limpiarFiltros() {
    document.getElementById('filtrosForm').reset();
    tickets.length = 0;
    tickets.push(...ticketsOriginales);
    actualizarReportes();
    ocultarMensajeFiltro();
}

/**
 * Actualiza todos los reportes
 */
function actualizarReportes() {
    calcularKPIs();
    generarTablaEstados();
    generarTablaPrioridades();
    generarTablaCategorias();
    generarTablaTecnicos();
    generarEstadoSLA();
    generarTablaDetalle();
}

/**
 * Muestra mensaje de filtrado
 */
function mostrarMensajeFiltro(mensaje, esFiltrado) {
    let alertDiv = document.getElementById('mensajeFiltro');
    if (!alertDiv) {
        alertDiv = document.createElement('div');
        alertDiv.id = 'mensajeFiltro';
        alertDiv.className = 'alert alert-dismissible fade show mb-3';
        const container = document.querySelector('.container-fluid');
        const filtrosCard = document.querySelector('#filtrosCollapse').closest('.card');
        container.insertBefore(alertDiv, filtrosCard.nextSibling);
    }
    
    alertDiv.className = `alert alert-${esFiltrado ? 'info' : 'success'} alert-dismissible fade show mb-3`;
    alertDiv.innerHTML = `
        <i class="fa-solid fa-${esFiltrado ? 'filter' : 'check-circle'} me-2"></i>
        <strong>${mensaje}</strong>
        <button type="button" class="btn-close" onclick="ocultarMensajeFiltro()"></button>
    `;
    alertDiv.style.display = 'block';
}

/**
 * Oculta el mensaje de filtrado
 */
function ocultarMensajeFiltro() {
    const alertDiv = document.getElementById('mensajeFiltro');
    if (alertDiv) {
        alertDiv.style.display = 'none';
    }
}

// ============================================================================
// FUNCIONES DE EXPORTACION
// ============================================================================

/**
 * Exporta los datos a CSV
 */
function exportarDatos() {
    let csv = 'ID,Cliente,Estado,Prioridad,Categoria,Tecnico,SLA,Creado\n';
    
    tickets.forEach(t => {
        const fecha = t.fechaCreacion ? new Date(t.fechaCreacion).toLocaleDateString('es-ES') : '-';
        csv += `"${t.id}","${t.cliente || '-'}","${t.estado}","${t.prioridad || '-'}","${t.categoria || '-'}","${t.tecnicoAsignado || '-'}","${t.slaHoras || '-'}","${fecha}"\n`;
    });
    
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    
    link.setAttribute('href', url);
    link.setAttribute('download', `reportes-tickets-${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

// ============================================================================
// INICIALIZACION
// ============================================================================

/**
 * Inicializa el modulo de reportes
 */
function inicializarReportes(datosTickets) {
    // Asignar datos
    tickets = datosTickets || [];
    ticketsOriginales = [...tickets];
    ticketsFiltrados = [...tickets];
    
    // Poblar selectores
    poblarSelectTecnicos();
    
    // Generar reportes iniciales
    actualizarReportes();
    
    // Detectar filtro desde URL
    const urlParams = new URLSearchParams(window.location.search);
    const filtro = urlParams.get('filtro');
    
    if (filtro === 'estadisticas') {
        document.querySelector('#tablaEstados')?.closest('.card').scrollIntoView({ behavior: 'smooth' });
    } else if (filtro === 'sla') {
        document.getElementById('filtroSLA').value = 'EN_RIESGO';
        aplicarFiltros();
        document.querySelector('#slaCards')?.scrollIntoView({ behavior: 'smooth' });
    } else if (filtro === 'tecnicos') {
        document.querySelector('#tablaTecnicos')?.closest('.card').scrollIntoView({ behavior: 'smooth' });
    }
}
