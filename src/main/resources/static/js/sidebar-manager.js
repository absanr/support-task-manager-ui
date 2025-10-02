/**
 * Gestor del Sidebar Moderno
 * Maneja el colapsar/expandir y persistencia del estado
 */

(function() {
    'use strict';
    
    // Elementos del DOM
    const sidebar = document.getElementById('sidebarModern');
    const toggleBtn = document.getElementById('sidebarToggle');
    const navbarToggleBtn = document.getElementById('navbarSidebarToggle');
    const body = document.body;
    
    // Clave para LocalStorage
    const STORAGE_KEY = 'soporti_sidebar_collapsed';
    
    /**
     * Inicializa el sidebar
     */
    function init() {
        if (!sidebar || !toggleBtn) {
            return;
        }
        
        // Restaurar estado desde localStorage
        const isCollapsed = localStorage.getItem(STORAGE_KEY) === 'true';
        if (isCollapsed) {
            collapseSidebar(false);
        }
        
        // Event listener para el botón de toggle del sidebar
        toggleBtn.addEventListener('click', toggleSidebar);
        
        // Event listener para el botón de toggle del navbar (si existe)
        if (navbarToggleBtn) {
            navbarToggleBtn.addEventListener('click', toggleSidebar);
        }
        
        // Agregar tooltips a los items cuando está colapsado
        addTooltips();
        
        // Auto-expandir al hacer hover en modo colapsado
        sidebar.addEventListener('mouseenter', handleMouseEnter);
        sidebar.addEventListener('mouseleave', handleMouseLeave);
        
        console.log('[Sidebar] Manager iniciado correctamente');
    }
    
    /**
     * Toggle del sidebar
     */
    function toggleSidebar() {
        const isCollapsed = sidebar.classList.contains('collapsed');
        
        if (isCollapsed) {
            expandSidebar();
        } else {
            collapseSidebar();
        }
    }
    
    /**
     * Colapsa el sidebar
     */
    function collapseSidebar(animate = true) {
        sidebar.classList.add('collapsed');
        body.classList.add('sidebar-collapsed');
        localStorage.setItem(STORAGE_KEY, 'true');
        
        // Cerrar todos los submenús abiertos
        const openMenus = sidebar.querySelectorAll('.sidebar-submenu.show');
        openMenus.forEach(menu => {
            const bsCollapse = bootstrap.Collapse.getInstance(menu);
            if (bsCollapse) {
                bsCollapse.hide();
            }
        });
        
        if (animate) {
            // Pequeña animación de feedback
            toggleBtn.style.transform = 'scale(0.9)';
            setTimeout(() => {
                toggleBtn.style.transform = '';
            }, 150);
        }
    }
    
    /**
     * Expande el sidebar
     */
    function expandSidebar(animate = true) {
        sidebar.classList.remove('collapsed');
        body.classList.remove('sidebar-collapsed');
        localStorage.setItem(STORAGE_KEY, 'false');
        
        if (animate) {
            // Pequeña animación de feedback
            toggleBtn.style.transform = 'scale(0.9)';
            setTimeout(() => {
                toggleBtn.style.transform = '';
            }, 150);
        }
    }
    
    /**
     * Agrega atributos de tooltip a los items
     */
    function addTooltips() {
        const items = sidebar.querySelectorAll('.sidebar-item');
        items.forEach(item => {
            const text = item.querySelector('.sidebar-text');
            if (text) {
                item.setAttribute('data-tooltip', text.textContent.trim());
            }
        });
    }
    
    /**
     * Maneja el hover sobre el sidebar colapsado (opcional)
     * Descomenta si quieres auto-expandir al hacer hover
     */
    let hoverTimeout;
    
    function handleMouseEnter() {
        if (!sidebar.classList.contains('collapsed')) {
            return;
        }
        
        // Auto-expandir después de 300ms de hover
        // hoverTimeout = setTimeout(() => {
        //     sidebar.classList.add('temporary-expanded');
        // }, 300);
    }
    
    function handleMouseLeave() {
        if (hoverTimeout) {
            clearTimeout(hoverTimeout);
        }
        
        // sidebar.classList.remove('temporary-expanded');
    }
    
    /**
     * Resalta el item activo según la URL actual
     */
    function highlightActiveItem() {
        const currentPath = window.location.pathname;
        const items = document.querySelectorAll('.sidebar-item[href], .sidebar-subitem[href]');
        
        items.forEach(item => {
            const href = item.getAttribute('href');
            if (href && (currentPath === href || currentPath.startsWith(href + '/'))) {
                item.classList.add('active');
                
                // Si es un subitem, expandir su menú padre
                const parentMenu = item.closest('.sidebar-submenu');
                if (parentMenu) {
                    const bsCollapse = new bootstrap.Collapse(parentMenu, {
                        toggle: false
                    });
                    bsCollapse.show();
                }
            }
        });
    }
    
    /**
     * Maneja el comportamiento de los dropdowns en modo colapsado
     */
    function setupDropdownBehavior() {
        const dropdownToggles = sidebar.querySelectorAll('.sidebar-dropdown-toggle');
        
        dropdownToggles.forEach(toggle => {
            toggle.addEventListener('click', function(e) {
                if (sidebar.classList.contains('collapsed')) {
                    e.preventDefault();
                    e.stopPropagation();
                    expandSidebar();
                }
            });
        });
    }
    
    /**
     * Manejo de redimensionamiento de ventana
     */
    let resizeTimeout;
    
    function handleResize() {
        clearTimeout(resizeTimeout);
        resizeTimeout = setTimeout(() => {
            if (window.innerWidth < 992) {
                // En móvil, siempre expandido
                sidebar.classList.remove('collapsed');
                body.classList.remove('sidebar-collapsed');
            } else {
                // En desktop, restaurar estado guardado
                const isCollapsed = localStorage.getItem(STORAGE_KEY) === 'true';
                if (isCollapsed) {
                    collapseSidebar(false);
                }
            }
        }, 150);
    }
    
    // Listener para redimensionamiento
    window.addEventListener('resize', handleResize);
    
    // Inicializar cuando el DOM esté listo
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
    
    // También resaltar item activo
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', () => {
            highlightActiveItem();
            setupDropdownBehavior();
        });
    } else {
        highlightActiveItem();
        setupDropdownBehavior();
    }
    
})();
