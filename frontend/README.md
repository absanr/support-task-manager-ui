# Frontend (estructura tipo Next.js)

Este frontend organiza vistas y componentes con una estructura inspirada en Next.js:

- `pages/`: páginas de aplicación (rutas)
  - `index.html`: Dashboard
  - `tickets/`: listado, edición y ver detalle
  - `inventory/`: listado, edición y ver detalle de repuesto
  - `reports/`: reportes y métricas (con fórmulas explicadas)
- `components/`: fragmentos reutilizables (navbar, sidebar, footer, modals)
- `scripts/`: JS modular (carga de componentes, lógica simulada y utilidades)
- `styles/`: CSS propio
- `public/`: activos estáticos (si se requieren)

Para facilitar el desarrollo sin framework, los componentes se insertan en runtime con `scripts/components.js` usando `fetch` (requiere servir por HTTP, no `file://`).

Modelo‑Vista‑Controlador (MVC) simplificado:
- Modelo: almacenamiento local (`localStorage`) manejado por `scripts/app.js` (`store.*`).
- Vistas: archivos en `pages/` + `components/` (HTML y estilos).
- Controladores: lógica de UI y navegación en `scripts/app.js` (manejadores de formulario, filtros, CRUD simulado).

Nota: Los archivos en la raíz del proyecto siguen funcionando (entregable previo). Se recomienda migrar gradualmente a `frontend/pages/*`.
