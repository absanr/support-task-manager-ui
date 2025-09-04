# Support Task Manager UI

Aplicación front-end estática (Entregable 1) para la gestión de tickets de una empresa de soporte técnico. Construida con HTML5, CSS3 y Bootstrap 5 (CDN) sin frameworks adicionales. Incluye vistas de inicio, tickets, formulario, inventario y reportes con datos de ejemplo.

## Requisitos
- Navegador moderno (Chrome, Edge, Firefox, Safari).
- Conexión a Internet para cargar CDNs de Bootstrap y Font Awesome.
- No requiere backend ni instalación de dependencias.

## Estructura
- `index.html`: Dashboard con KPIs y últimos tickets.
- `tickets.html`: Listado y filtros de tickets, acciones Ver/Eliminar.
- `ticket-form.html`: Formulario para crear/editar ticket.
- `inventory.html`: Inventario de repuestos con alertas de stock bajo.
- `reports.html`: Reportes con métricas y exportación simulada.
- `css/app.css`: Estilos propios (layout, sidebar, estados hover/active).
- `js/app.js`: Interacciones mínimas (modal eliminar, export CSV, año footer).

## Cómo ejecutar
- Opción rápida: abrir `index.html` directamente en el navegador.
- Opción recomendada: servir estáticamente con cualquier servidor local (por ejemplo, con Live Server en VS Code) para mantener rutas relativas consistentes.

## Páginas y funcionalidades
- Inicio (`index.html`)
  - Navbar fija con marca, búsqueda, “Nuevo Ticket” y perfil.
  - KPIs: Pendientes, En progreso, Resueltos/Entregados, Inventario bajo.
  - Últimos tickets (tabla de 5 filas).
- Tickets (`tickets.html`)
  - Tabla responsive (`table.table-hover`) con: ID, Cliente, Equipo, Descripción, Estado, Técnico, Fecha límite, Acciones.
  - Filtros: estado, técnico, cliente y rango de fechas (UI).
  - Botón “Nuevo Ticket”.
- Formulario (`ticket-form.html`)
  - Campos: Cliente, Equipo, Descripción, Estado, Técnico asignado, Fecha inicio, Fecha límite.
  - Botones: Guardar / Cancelar.
- Inventario (`inventory.html`)
  - Tabla de repuestos: Código, Nombre, Stock, Ubicación, Acciones.
  - Alerta de stock bajo con badges.
- Reportes (`reports.html`)
  - Cards de métricas (ej. “Tiempo promedio de atención: 2.5 h”).
  - Tablas “Productividad por técnico” y “Tickets por estado”.
  - Exportación simulada: CSV (descarga) y PDF (mensaje informativo).

## Estilo y UX
- Bootstrap 5 vía CDN + Font Awesome para íconos.
- Paleta: fondo claro `#f8f9fa`, primario `#0d6efd`, éxito `#198754`.
- Navbar superior fija; sidebar en desktop y offcanvas en móvil.
- Badges por estado: Pendiente (warning), En Progreso (primary), Resuelto (success), Entregado (dark).

## Notas de desarrollo
- Modal de confirmación reutilizable en todas las vistas con id `confirmDeleteModal`.
- Eliminación simula borrado removiendo la fila de la tabla (no hay persistencia).
- Exportación a CSV convierte la tabla `#reportTable` en un archivo descargable.

## Contribuidores
- absanr — https://github.com/absanr/

¿Quieres aparecer aquí? Abre un Pull Request añadiéndote a esta sección.

## Cómo contribuir
- Crea un issue para discutir cambios o mejoras.
- Envía un Pull Request pequeño y enfocado.
- Mantén el estilo existente y la simplicidad (sin frameworks adicionales).


## Nueva estructura (Next.js-like) y MVC
- frontend/
  - pages/: nuevas pantallas componetizadas (tickets editar/ver, inventario editar/ver, reportes con f�rmulas)
  - components/: navbar, sidebar, footer, modals
  - scripts/: components.js (carga partials), app.js (controladores + l�gica simulada con localStorage)
  - styles/: app.css
- backend/: estructura vac�a para futuros controllers/models/routes

Para usar las nuevas pantallas, sirva el sitio con un servidor est�tico y abra rontend/pages/index.html.
