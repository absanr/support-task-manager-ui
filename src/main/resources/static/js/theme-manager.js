/**
 * Theme Manager - Gestión de temas claro/oscuro
 * Soporti - Sistema de Gestión de Tickets
 */

(function() {
    'use strict';

    const STORAGE_KEY = 'soporti.theme';
    const THEME_DARK = 'dark';
    const THEME_LIGHT = 'light';

    /**
     * Obtiene el tema guardado en localStorage
     */
    function getSavedTheme() {
        try {
            const saved = localStorage.getItem(STORAGE_KEY);
            // Si no hay tema guardado, usar light por defecto
            return saved || THEME_LIGHT;
        } catch(e) {
            console.warn('No se pudo acceder a localStorage:', e);
            return THEME_LIGHT;
        }
    }

    /**
     * Guarda el tema en localStorage
     */
    function saveTheme(theme) {
        try {
            localStorage.setItem(STORAGE_KEY, theme);
            console.log('Tema guardado:', theme);
        } catch(e) {
            console.warn('No se pudo guardar el tema:', e);
        }
    }

    /**
     * Aplica el tema al documento
     */
    function applyTheme(theme, force = false) {
        const root = document.documentElement;
        const body = document.body;
        const isDark = theme === THEME_DARK;
        
        console.log('Aplicando tema:', theme, 'isDark:', isDark);
        
        // Remover TODAS las clases de tema anteriores
        root.classList.remove('theme-dark', 'theme-light');
        body.classList.remove('theme-dark', 'theme-light');
        
        // Agregar nueva clase SOLO al HTML (raíz)
        const themeClass = isDark ? 'theme-dark' : 'theme-light';
        root.classList.add(themeClass);
        
        // Actualizar atributo data-bs-theme para Bootstrap 5.3+
        root.setAttribute('data-bs-theme', isDark ? 'dark' : 'light');
        body.setAttribute('data-bs-theme', isDark ? 'dark' : 'light');
        
        console.log('[OK] Clase aplicada al HTML:', themeClass);
        console.log('[OK] Clases actuales en HTML:', root.className);
        console.log('[OK] data-bs-theme:', root.getAttribute('data-bs-theme'));
        
        // Forzar repaint completo
        if (force) {
            void root.offsetHeight;
            void body.offsetHeight;
            // Disparar resize para que Bootstrap actualice
            window.dispatchEvent(new Event('resize'));
        }
    }

    /**
     * Actualiza el icono y texto del botón
     */
    function updateToggleButton(btn, currentTheme) {
        if (!btn) return;

        const icon = btn.querySelector('i');
        const textSpan = btn.querySelector('.theme-text');
        
        console.log('Actualizando botón para tema:', currentTheme);
        
        if (icon) {
            // Limpiar todas las clases de iconos
            icon.className = '';
            
            if (currentTheme === THEME_DARK) {
                // En modo oscuro, mostrar sol (para cambiar a claro)
                icon.className = 'fa-solid fa-sun me-2';
                if (textSpan) textSpan.textContent = 'Modo Claro';
                btn.setAttribute('title', 'Cambiar a modo claro');
            } else {
                // En modo claro, mostrar luna (para cambiar a oscuro)
                icon.className = 'fa-solid fa-moon me-2';
                if (textSpan) textSpan.textContent = 'Modo Oscuro';
                btn.setAttribute('title', 'Cambiar a modo oscuro');
            }
        }
    }

    /**
     * Alterna entre temas
     */
    function toggleTheme() {
        const currentTheme = getSavedTheme();
        const newTheme = currentTheme === THEME_DARK ? THEME_LIGHT : THEME_DARK;
        
        console.log('Cambiando de', currentTheme, 'a', newTheme);
        
        saveTheme(newTheme);
        applyTheme(newTheme, true);
        
        return newTheme;
    }

    /**
     * Inicializa el gestor de temas
     */
    function initThemeManager() {
        // Aplicar tema inicial ANTES de que cargue el DOM
        const savedTheme = getSavedTheme();
        applyTheme(savedTheme, false);

        // Configurar el botón cuando el DOM esté listo
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', setupButton);
        } else {
            // DOM ya está listo
            setupButton();
        }
    }

    /**
     * Configura el botón de cambio de tema
     */
    function setupButton() {
        const btn = document.getElementById('themeToggle');
        if (!btn) {
            console.warn('Botón de cambio de tema no encontrado');
            return;
        }

        console.log('Configurando botón de tema');

        // Actualizar botón con el tema actual
        const currentTheme = getSavedTheme();
        updateToggleButton(btn, currentTheme);

        // Manejar click en el botón
        btn.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            
            const newTheme = toggleTheme();
            updateToggleButton(btn, newTheme);
            
            // Feedback visual
            btn.classList.add('pulse');
            setTimeout(() => btn.classList.remove('pulse'), 300);
        });

        console.log('Botón configurado correctamente');
    }

    // Ejecutar inmediatamente
    initThemeManager();

})();
