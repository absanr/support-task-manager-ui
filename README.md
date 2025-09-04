# Soporti UI

Aplicación front‑end estática para la gestión de tickets de soporte técnico. Construida con HTML5, CSS3 y Bootstrap 5 (CDN) sin frameworks adicionales.

## Requisitos
- Navegador moderno (Chrome, Edge, Firefox, Safari).
- Conexión a Internet para cargar CDNs de Bootstrap y Font Awesome.
- No requiere backend ni instalación de dependencias.

## Estructura (legado)
- `index.html`: Dashboard con KPIs y últimos tickets.
- `tickets.html`: Listado y filtros de tickets, acciones Ver/Eliminar.
- `ticket-form.html`: Formulario para crear/editar ticket.
- `inventory.html`: Inventario de repuestos con alertas de stock bajo.
- `reports.html`: Reportes con métricas y exportación simulada.
- `css/app.css`: Estilos base del layout.
- `js/app.js`: Interacciones mínimas (modal eliminar, export CSV, año footer).

## Nueva estructura (Next.js‑like) y MVC
- `frontend/`
  - `pages/`: nuevas pantallas componetizadas (tickets editar/ver, inventario editar/ver, reportes con fórmulas)
  - `components/`: `navbar.html`, `sidebar.html`, `footer.html`, `modals.html`
  - `scripts/`: `components.js` (carga partials), `app.js` (controladores + lógica simulada)
  - `styles/`: `app.css`
- `backend/`: estructura vacía para futuros `controllers/`, `models/`, `routes/`

Para usar las nuevas pantallas, sirva el sitio con un servidor estático y abra `frontend/pages/index.html`.

## Páginas y funcionalidades
- Inicio (Dashboard): KPIs + últimos tickets cargados desde JSON/localStorage.
- Tickets: listado con filtros; edición/ver; CRUD simulado en `localStorage`.
- Inventario: listado; creación/edición/ver; stock bajo con badges.
- Reportes: métricas calculadas (tiempo promedio, tasa resolución, SLA, backlog) y exportación CSV.

## Estilo y UX
- Paleta suave con intensidades 50–950; sombras y radios redondeados.
- Modo claro/oscuro con botón en el navbar; preferencia persistida.
- Sidebar en desktop y offcanvas en móvil.

## Cómo contribuir
- Crea un issue para discutir cambios o mejoras.
- Envía un Pull Request pequeño y enfocado.
- Mantén el estilo existente y la simplicidad (sin frameworks adicionales).
