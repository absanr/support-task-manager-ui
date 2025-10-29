/**
 * ============================================================================
 * TICKETS - SISTEMA DE FILTROS
 * ============================================================================
 * Manejo de filtros para el listado de tickets
 * Soporta filtrado por estado, técnico y búsqueda de texto
 * 
 * @author Grupo 7
 * @version 2.0
 */

// ============================================================================
// VARIABLES GLOBALES
// ============================================================================

/**
 * Array original de tickets cargados desde el servidor
 * @type {Array<Object>}
 */
let ticketsOriginales = [];

/**
 * Array de tickets filtrados mostrados actualmente
 * @type {Array<Object>}
 */
let ticketsFiltrados = [];

// ============================================================================
// CONSTANTES DE ESTADOS Y PRIORIDADES
// ============================================================================

/**
 * Mapeo de estados a clases CSS para badges
 * @constant {Object}
 */
const CLASES_ESTADO = {
    'Backlog': 'badge-estado-backlog',
    'Asignado': 'badge-estado-asignado',
    'En diagnóstico': 'badge-estado-proceso',
    'En reparación': 'badge-estado-proceso',
    'Listo para entrega': 'badge-estado-entregado',
    'Entregado': 'badge-estado-entregado'
};

/**
 * Mapeo de prioridades a clases CSS para badges
 * @constant {Object}
 */
const CLASES_PRIORIDAD = {
    'Crítica': 'badge-prioridad-critica',
    'Alta': 'badge-prioridad-alta',
    'Media': 'badge-prioridad-media',
    'Baja': 'badge-prioridad-baja'
};

// ============================================================================
// FUNCIONES DE RENDERIZADO
// ============================================================================

/**
 * Renderiza la lista de tickets en el DOM
 * @param {Array<Object>} tickets - Array de tickets a renderizar
 */
function renderizarTickets(tickets) {
    const contenedor = document.querySelector('.tickets-list-compact');
    
    // Limpiar contenedor
    contenedor.innerHTML = '';
    
    // Si no hay tickets, mostrar mensaje vacío
    if (!tickets || tickets.length === 0) {
        mostrarMensajeVacio();
        return;
    }
    
    // Renderizar cada ticket
    tickets.forEach(ticket => {
        const ticketElement = crearElementoTicket(ticket);
        contenedor.appendChild(ticketElement);
    });
}

/**
 * Crea el elemento HTML para un ticket
 * @param {Object} ticket - Datos del ticket
 * @returns {HTMLElement} Elemento DOM del ticket
 */
function crearElementoTicket(ticket) {
    const div = document.createElement('div');
    div.className = 'ticket-row-compact';
    
    // Sección izquierda: ID + Descripción
    const leftSection = `
        <div class="ticket-left-section">
            <div class="ticket-id-badge">${ticket.id || 'N/A'}</div>
            <div class="ticket-description-text">${ticket.descripcion || 'Sin descripción'}</div>
        </div>
    `;
    
    // Sección central: Información
    const centerSection = `
        <div class="ticket-center-section">
            <div class="ticket-info-row">
                <div class="info-item-inline">
                    <i class="fa-solid fa-user"></i>
                    <span class="info-text">${ticket.cliente || 'Sin cliente'}</span>
                </div>
                <div class="info-item-inline">
                    <i class="fa-solid fa-laptop"></i>
                    <span class="info-text">${ticket.equipo || 'Sin equipo'}</span>
                </div>
            </div>
            <div class="ticket-info-row">
                <div class="info-item-inline">
                    <i class="fa-solid fa-user-gear"></i>
                    <span class="info-text">${ticket.tecnicoAsignado || 'Sin asignar'}</span>
                </div>
                <div class="info-item-inline">
                    <i class="fa-solid fa-calendar"></i>
                    <span class="info-text">${ticket.fechaLimite || 'Sin fecha'}</span>
                </div>
                <div class="ticket-badges-inline">
                    <span class="badge-mini ${obtenerClaseEstado(ticket.estado)}">${ticket.estado || 'Sin estado'}</span>
                    <span class="badge-mini ${obtenerClasePrioridad(ticket.prioridad)}">${ticket.prioridad || 'Sin prioridad'}</span>
                    ${ticket.bloqueado ? `<span class="badge-mini badge-bloqueado" title="${ticket.motivoBloqueo || 'Sin motivo'}"><i class="fas fa-lock"></i> BLOQUEADO</span>` : ''}
                </div>
            </div>
        </div>
    `;
    
    // Sección derecha: Acciones
    const rightSection = `
        <div class="ticket-actions-section">
            <a href="/tickets/${ticket.id}" 
               class="btn-icon-compact btn-icon-view"
               data-tooltip="Ver">
                <i class="fa-solid fa-eye"></i>
            </a>
            <a href="/tickets/${ticket.id}/editar" 
               class="btn-icon-compact btn-icon-edit"
               data-tooltip="Editar">
                <i class="fa-solid fa-pen-to-square"></i>
            </a>
            <form action="/tickets/${ticket.id}/eliminar" method="post" class="d-inline" onsubmit="return confirmarEliminacion()">
                <button type="submit" 
                        class="btn-icon-compact btn-icon-delete"
                        data-tooltip="Eliminar">
                    <i class="fa-solid fa-trash"></i>
                </button>
            </form>
        </div>
    `;
    
    div.innerHTML = leftSection + centerSection + rightSection;
    return div;
}

/**
 * Muestra mensaje cuando no hay tickets
 */
function mostrarMensajeVacio() {
    const contenedor = document.querySelector('.tickets-list-compact');
    contenedor.innerHTML = `
        <div class="empty-state-compact">
            <div class="empty-icon-compact">
                <i class="fa-solid fa-inbox"></i>
            </div>
            <h3>No se encontraron tickets</h3>
            <p>No hay tickets que coincidan con los filtros seleccionados</p>
            <button type="button" class="btn btn-primary btn-lg mt-3" onclick="limpiarFiltros()">
                <i class="fa-solid fa-rotate-right me-2"></i>
                Limpiar Filtros
            </button>
        </div>
    `;
}

/**
 * Obtiene la clase CSS para el badge de estado
 * @param {string} estado - Estado del ticket
 * @returns {string} Clase CSS
 */
function obtenerClaseEstado(estado) {
    return CLASES_ESTADO[estado] || 'badge-estado-backlog';
}

/**
 * Obtiene la clase CSS para el badge de prioridad
 * @param {string} prioridad - Prioridad del ticket
 * @returns {string} Clase CSS
 */
function obtenerClasePrioridad(prioridad) {
    return CLASES_PRIORIDAD[prioridad] || 'badge-prioridad-baja';
}

// ============================================================================
// FUNCIONES DE FILTRADO
// ============================================================================

/**
 * Aplica los filtros seleccionados a la lista de tickets
 */
function aplicarFiltros() {
    // Obtener valores de filtros
    const filtroEstado = document.getElementById('filtroEstado').value.toLowerCase();
    const filtroTecnico = document.getElementById('filtroTecnico').value.toLowerCase();
    const filtroCliente = document.getElementById('filtroCliente').value.toLowerCase();
    const filtroBloqueados = document.getElementById('filtroBloqueados').checked;
    
    // Filtrar tickets
    ticketsFiltrados = ticketsOriginales.filter(ticket => {
        // Filtro de estado
        if (filtroEstado && ticket.estado.toLowerCase() !== filtroEstado) {
            return false;
        }
        
        // Filtro de técnico
        if (filtroTecnico) {
            const tecnico = ticket.tecnicoAsignado || '';
            if (tecnico.toLowerCase() !== filtroTecnico) {
                return false;
            }
        }
        
        // Filtro de búsqueda de texto (cliente o equipo)
        if (filtroCliente) {
            const cliente = (ticket.cliente || '').toLowerCase();
            const equipo = (ticket.equipo || '').toLowerCase();
            const descripcion = (ticket.descripcion || '').toLowerCase();
            
            if (!cliente.includes(filtroCliente) && 
                !equipo.includes(filtroCliente) && 
                !descripcion.includes(filtroCliente)) {
                return false;
            }
        }
        
        // Filtro de bloqueados
        if (filtroBloqueados && !ticket.bloqueado) {
            return false;
        }
        
        return true;
    });
    
    // Actualizar contador
    actualizarContador(ticketsFiltrados.length);
    
    // Renderizar tickets filtrados
    renderizarTickets(ticketsFiltrados);
}

/**
 * Limpia todos los filtros y muestra todos los tickets
 */
function limpiarFiltros() {
    // Resetear valores de filtros
    document.getElementById('filtroEstado').value = '';
    document.getElementById('filtroTecnico').value = '';
    document.getElementById('filtroCliente').value = '';
    document.getElementById('filtroBloqueados').checked = false;
    
    // Mostrar todos los tickets
    ticketsFiltrados = [...ticketsOriginales];
    actualizarContador(ticketsFiltrados.length);
    renderizarTickets(ticketsFiltrados);
}

/**
 * Actualiza el contador de tickets en el header
 * @param {number} cantidad - Cantidad de tickets
 */
function actualizarContador(cantidad) {
    const badge = document.querySelector('.badge.bg-primary.bg-opacity-10 span');
    if (badge) {
        badge.textContent = cantidad;
    }
}

// ============================================================================
// FUNCIONES AUXILIARES
// ============================================================================

/**
 * Confirma la eliminación de un ticket
 * @returns {boolean} true si confirma, false si cancela
 */
function confirmarEliminacion() {
    return confirm('¿Está seguro de eliminar este ticket?');
}

/**
 * Pobla el selector de técnicos con opciones únicas
 */
function poblarSelectTecnicos() {
    const selectTecnico = document.getElementById('filtroTecnico');
    
    // Obtener técnicos únicos
    const tecnicos = [...new Set(
        ticketsOriginales
            .map(t => t.tecnicoAsignado)
            .filter(t => t && t.trim() !== '')
    )].sort();
    
    // Limpiar opciones existentes (excepto "Todos")
    while (selectTecnico.options.length > 1) {
        selectTecnico.remove(1);
    }
    
    // Agregar opciones
    tecnicos.forEach(tecnico => {
        const option = document.createElement('option');
        option.value = tecnico;
        option.textContent = tecnico;
        selectTecnico.appendChild(option);
    });
}

/**
 * Pobla el selector de estados con opciones únicas
 */
function poblarSelectEstados() {
    const selectEstado = document.getElementById('filtroEstado');
    
    // Obtener estados únicos
    const estados = [...new Set(
        ticketsOriginales
            .map(t => t.estado)
            .filter(e => e && e.trim() !== '')
    )].sort();
    
    // Limpiar opciones existentes (excepto "Todos")
    while (selectEstado.options.length > 1) {
        selectEstado.remove(1);
    }
    
    // Agregar opciones
    estados.forEach(estado => {
        const option = document.createElement('option');
        option.value = estado;
        option.textContent = estado;
        selectEstado.appendChild(option);
    });
}

// ============================================================================
// INICIALIZACIÓN
// ============================================================================

/**
 * Inicializa el sistema de filtros
 * @param {Array<Object>} datosTickets - Array de tickets desde el servidor
 */
function inicializarFiltrosTickets(datosTickets) {
    // Guardar datos originales
    ticketsOriginales = datosTickets || [];
    ticketsFiltrados = [...ticketsOriginales];
    
    // Poblar selectores dinámicos
    poblarSelectTecnicos();
    poblarSelectEstados();
    
    // Configurar event listeners
    const btnAplicar = document.querySelector('.filters-card-modern .btn-primary');
    const btnLimpiar = document.querySelector('.filters-card-modern .btn-outline-secondary');
    
    if (btnAplicar) {
        btnAplicar.addEventListener('click', aplicarFiltros);
    }
    
    if (btnLimpiar) {
        btnLimpiar.addEventListener('click', limpiarFiltros);
    }
    
    // Filtrar en tiempo real al escribir
    const inputCliente = document.getElementById('filtroCliente');
    if (inputCliente) {
        inputCliente.addEventListener('input', aplicarFiltros);
    }
    
    // Filtrar al cambiar selectores
    const selectEstado = document.getElementById('filtroEstado');
    const selectTecnico = document.getElementById('filtroTecnico');
    const checkboxBloqueados = document.getElementById('filtroBloqueados');
    
    if (selectEstado) {
        selectEstado.addEventListener('change', aplicarFiltros);
    }
    
    if (selectTecnico) {
        selectTecnico.addEventListener('change', aplicarFiltros);
    }
    
    if (checkboxBloqueados) {
        checkboxBloqueados.addEventListener('change', aplicarFiltros);
    }
    
    console.log('✅ Sistema de filtros inicializado con', ticketsOriginales.length, 'tickets');
}

// ============================================================================
// EXPORTAR FUNCIONES (SI SE USA MÓDULOS ES6)
// ============================================================================

// Para compatibilidad con módulos ES6 (opcional)
if (typeof module !== 'undefined' && module.exports) {
    module.exports = {
        inicializarFiltrosTickets,
        aplicarFiltros,
        limpiarFiltros
    };
}
