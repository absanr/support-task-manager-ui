// Simple component loader: include partials by data-include="name"
// Looks up file at ../components/<name>.html relative to pages/*
(function () {
  // Apply theme ASAP based on saved preference to minimize flash
  try {
    const saved = localStorage.getItem('stm.theme');
    const root = document.documentElement;
    root.classList.remove('theme-dark','theme-light');
    if (saved === 'dark') root.classList.add('theme-dark');
    if (saved === 'light') root.classList.add('theme-light');
  } catch {}
  function pagesBase() {
    const p = location.pathname.replace(/\\/g, '/');
    const mark = '/frontend/pages/';
    const i = p.indexOf(mark);
    if (i !== -1) return p.slice(0, i + mark.length);
    // fallback: try to derive from segments
    const parts = p.split('/');
    const idx = parts.lastIndexOf('frontend');
    if (idx >= 0 && parts[idx + 1] === 'pages') return parts.slice(0, idx + 2).join('/') + '/';
    return '/frontend/pages/';
  }

  function fixRoutes(ctx) {
    const base = pagesBase();
    // data-route takes precedence
    ctx.querySelectorAll('a[data-route]').forEach(a => {
      const r = a.getAttribute('data-route');
      if (!r) return;
      a.setAttribute('href', base + r.replace(/^\//, ''));
    });
    // normalize absolute '/frontend/pages/...'
    ctx.querySelectorAll('a[href^="/frontend/pages/"]').forEach(a => {
      const rest = a.getAttribute('href').replace(/^\/frontend\/pages\//, '');
      a.setAttribute('href', base + rest);
    });
  }
  function componentsBase() {
    // Deriva /frontend/components/ a partir de /frontend/pages/
    const base = pagesBase();
    return base.replace(/\/pages\/$/, '/components/');
  }

  async function load(el) {
    const name = el.getAttribute('data-include');
    if (!name) return;
    const url = new URL(componentsBase() + `${name}.html`, window.location.href);
    const res = await fetch(url.toString());
    const html = await res.text();
    el.outerHTML = html;
  }
  window.addEventListener('DOMContentLoaded', async () => {
    const nodes = Array.from(document.querySelectorAll('[data-include]'));
    for (const n of nodes) { await load(n); }
    // After includes are inserted, normalize routes
    fixRoutes(document);

    // Sidebar: inject Tickets submenu (Listado, Nuevo, Reporte)
    try {
      const navs = document.querySelectorAll('.sidebar .nav, .offcanvas .nav');
      navs.forEach(nav => {
        const link = Array.from(nav.querySelectorAll('a.nav-link')).find(a => /tickets\/index\.html$/.test(a.getAttribute('href') || '') || /tickets\/index\.html$/.test(a.getAttribute('data-route') || ''));
        if (!link) return;
        const li = link.closest('li');
        if (!li) return;
        // Avoid double init
        if (li && li.dataset.enhanced === 'tickets-submenu') return;
        const iconHtml = link.querySelector('i')?.outerHTML || '<i class="fa-solid fa-ticket me-2"></i>';
        const baseHref = link.getAttribute('href') || '';
        const parent = li.parentElement;
        const wrapper = document.createElement('li');
        wrapper.className = 'nav-item';
        wrapper.dataset.enhanced = 'tickets-submenu';
        wrapper.innerHTML = `
          <a class="nav-link" href="#">${iconHtml}Tickets</a>
          <ul class="nav flex-column ms-3 my-1">
            <li class="nav-item"><a class="nav-link" data-route="tickets/index.html">Listado</a></li>
            <li class="nav-item"><a class="nav-link" data-route="tickets/kanban.html">Kanban</a></li>
            <li class="nav-item"><a class="nav-link" data-route="tickets/edit.html">Nuevo</a></li>
            <li class="nav-item"><a class="nav-link" data-route="reports/index.html">Reporte</a></li>
          </ul>`;
        parent.replaceChild(wrapper, li);
        // normalize new routes
        fixRoutes(wrapper);
      });
    } catch {}
    // Init theme toggle if present
    const btn = document.getElementById('themeToggle');
    function isDark(){ return document.documentElement.classList.contains('theme-dark'); }
    function isLight(){ return document.documentElement.classList.contains('theme-light'); }
    function setIcon() {
      const i = btn?.querySelector('i');
      if (!i) return;
      const dark = isDark();
      i.classList.toggle('fa-moon', !dark);
      i.classList.toggle('fa-sun', dark);
    }
    function toggleTheme() {
      const root = document.documentElement;
      if (isDark()) {
        root.classList.remove('theme-dark');
        root.classList.add('theme-light');
        try { localStorage.setItem('stm.theme','light'); } catch {}
      } else {
        root.classList.remove('theme-light');
        root.classList.add('theme-dark');
        try { localStorage.setItem('stm.theme','dark'); } catch {}
      }
      setIcon();
    }
    if (btn) {
      setIcon();
      btn.addEventListener('click', (e) => { e.preventDefault(); toggleTheme(); });
    }
  });
})();
