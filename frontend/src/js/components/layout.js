import { escapeHtml, formatRole, initials } from '../utils/format.js';

const navItems = [
  { route: 'dashboard', label: 'Dashboard', icon: 'bi-grid-1x2' },
  { route: 'productos', label: 'Productos', icon: 'bi-box-seam' },
  { route: 'categorias', label: 'Categorías', icon: 'bi-tags' },
  { route: 'proveedores', label: 'Proveedores', icon: 'bi-truck' },
  { route: 'inventario', label: 'Inventario', icon: 'bi-arrow-left-right' },
  { route: 'movimientos', label: 'Movimientos', icon: 'bi-clock-history' }
];

export function renderLayout(user) {
  const admin = user?.rol === 'ADMIN';
  const items = [...navItems];
  if (admin) {
    items.push({ route: 'usuarios', label: 'Usuarios', icon: 'bi-people' });
  }

  const links = items
    .map(
      (item) => `
        <a class="nav-link" href="#/${item.route}" data-route="${item.route}">
          <i class="bi ${item.icon}"></i>
          <span>${item.label}</span>
        </a>
      `
    )
    .join('');

  return `
    <div class="app-shell">
      <aside class="app-sidebar" id="app-sidebar">
        <a href="#/dashboard" class="sidebar-brand">
          <span class="brand-mark small">B</span>
          <span class="sidebar-brand-copy">
            <strong>BGStock</strong>
            <span>Ballenas Galeanas</span>
          </span>
        </a>
        <div class="sidebar-label">Operación</div>
        <nav class="sidebar-nav" aria-label="Navegación principal">
          ${links}
        </nav>
        <div class="sidebar-footer">
          <div>Sesión activa</div>
          <div class="role-line">${escapeHtml(formatRole(user?.rol))}</div>
        </div>
      </aside>
      <div class="sidebar-overlay" id="sidebar-overlay"></div>
      <div class="app-main">
        <header class="app-topbar">
          <button class="btn btn-outline-brand btn-icon topbar-toggle" id="sidebar-toggle" type="button" aria-label="Abrir menú">
            <i class="bi bi-list"></i>
          </button>
          <div class="topbar-title">
            <div class="eyebrow" id="topbar-eyebrow">BGStock</div>
            <h1 id="topbar-title-text">Dashboard</h1>
          </div>
          <div class="topbar-user">
            <span class="role-badge ${admin ? '' : 'operator'}">
              <i class="bi ${admin ? 'bi-shield-check' : 'bi-person-badge'}"></i>
              ${escapeHtml(formatRole(user?.rol))}
            </span>
            <div class="user-avatar">${escapeHtml(initials(user?.nombre))}</div>
            <div class="user-meta">
              <strong>${escapeHtml(user?.nombre || 'Usuario')}</strong>
              <span>${escapeHtml(user?.correo || '')}</span>
            </div>
            <button class="btn btn-outline-brand btn-icon" id="logout-button" type="button" title="Cerrar sesión" aria-label="Cerrar sesión">
              <i class="bi bi-box-arrow-right"></i>
            </button>
          </div>
        </header>
        <main class="page-content" id="page-content"></main>
      </div>
    </div>
  `;
}

export function bindLayoutEvents({ onLogout }) {
  const body = document.body;
  const sidebarToggle = document.getElementById('sidebar-toggle');
  const overlay = document.getElementById('sidebar-overlay');
  const logoutButton = document.getElementById('logout-button');

  const closeSidebar = () => body.classList.remove('sidebar-open');

  sidebarToggle?.addEventListener('click', () => {
    body.classList.toggle('sidebar-open');
  });
  overlay?.addEventListener('click', closeSidebar);
  document.querySelectorAll('.sidebar-nav .nav-link').forEach((link) => {
    link.addEventListener('click', closeSidebar);
  });
  logoutButton?.addEventListener('click', onLogout);
}

export function setActiveNav(route) {
  document.querySelectorAll('.sidebar-nav .nav-link').forEach((link) => {
    link.classList.toggle('active', link.dataset.route === route);
  });
}

export function setPageHeading(title, eyebrow = 'BGStock') {
  const titleElement = document.getElementById('topbar-title-text');
  const eyebrowElement = document.getElementById('topbar-eyebrow');
  if (titleElement) {
    titleElement.textContent = title;
  }
  if (eyebrowElement) {
    eyebrowElement.textContent = eyebrow;
  }
}
