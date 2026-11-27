import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap-icons/font/bootstrap-icons.css';
import '../css/app.css';

import { logout, restoreSession } from './auth/auth.js';
import { getToken } from './auth/session.js';
import {
  bindLayoutEvents,
  renderLayout,
  setActiveNav,
  setPageHeading
} from './components/layout.js';
import { errorBlock } from './components/page.js';
import { showToast } from './components/toast.js';
import { renderCategorias } from './pages/categorias.js';
import { renderDashboard } from './pages/dashboard.js';
import { renderInventario } from './pages/inventario.js';
import { renderLogin } from './pages/login.js';
import { renderMovimientos } from './pages/movimientos.js';
import { renderProductos } from './pages/productos.js';
import { renderProveedores } from './pages/proveedores.js';
import { renderUsuarios } from './pages/usuarios.js';

const app = document.getElementById('app');

const routes = {
  dashboard: {
    title: 'Dashboard',
    eyebrow: 'Resumen general',
    render: renderDashboard
  },
  productos: {
    title: 'Productos',
    eyebrow: 'Catálogo',
    render: renderProductos
  },
  categorias: {
    title: 'Categorías',
    eyebrow: 'Catálogo',
    render: renderCategorias
  },
  proveedores: {
    title: 'Proveedores',
    eyebrow: 'Abasto',
    render: renderProveedores
  },
  inventario: {
    title: 'Inventario',
    eyebrow: 'Operación',
    render: renderInventario
  },
  movimientos: {
    title: 'Movimientos',
    eyebrow: 'Historial',
    render: renderMovimientos
  },
  usuarios: {
    title: 'Usuarios',
    eyebrow: 'Administración',
    render: renderUsuarios,
    adminOnly: true
  }
};

let removeRouterListener = null;
let unauthorizedHandled = false;

function parseRoute() {
  const raw = window.location.hash.replace(/^#\/?/, '') || 'dashboard';
  const [path, queryString = ''] = raw.split('?');
  return {
    path: path.replace(/\/+$/, '') || 'dashboard',
    query: Object.fromEntries(new URLSearchParams(queryString))
  };
}

function showLogin() {
  if (removeRouterListener) {
    removeRouterListener();
    removeRouterListener = null;
  }
  document.body.classList.remove('sidebar-open', 'modal-open');
  document.querySelectorAll('.modal').forEach((element) => element.remove());
  document.querySelectorAll('.modal-backdrop').forEach((element) => element.remove());
  renderLogin(app, (user) => {
    renderApp(user);
  });
}

function renderApp(user) {
  app.innerHTML = renderLayout(user);
  bindLayoutEvents({
    onLogout: () => {
      logout();
      window.history.replaceState(null, '', window.location.pathname);
      showLogin();
      showToast('Sesión cerrada correctamente.', 'primary');
    }
  });

  if (removeRouterListener) {
    removeRouterListener();
  }

  const renderCurrentRoute = async () => {
    const { path, query } = parseRoute();
    const routeKey = routes[path] ? path : 'dashboard';
    const route = routes[routeKey];

    if (route.adminOnly && user.rol !== 'ADMIN') {
      window.location.hash = '#/dashboard';
      return;
    }

    setActiveNav(routeKey);
    setPageHeading(route.title, route.eyebrow);

    const content = document.getElementById('page-content');
    if (!content) {
      return;
    }

    try {
      await route.render(content, { user, query });
    } catch (error) {
      if (error.status !== 401) {
        content.innerHTML = errorBlock(
          error.message || 'No se pudo cargar la pantalla.'
        );
      }
    }
  };

  const handler = () => {
    renderCurrentRoute();
  };
  window.addEventListener('hashchange', handler);
  removeRouterListener = () => window.removeEventListener('hashchange', handler);

  if (!window.location.hash) {
    window.location.hash = '#/dashboard';
  } else {
    handler();
  }
}

async function boot() {
  if (!getToken()) {
    showLogin();
    return;
  }

  app.innerHTML = `
    <div class="loading-splash">
      <div class="text-center">
        <div class="spinner-border mb-3" role="status" aria-hidden="true"></div>
        <div class="small">Verificando sesión...</div>
      </div>
    </div>
  `;

  try {
    const user = await restoreSession();
    if (!user) {
      showLogin();
      return;
    }
    renderApp(user);
  } catch (error) {
    showLogin();
    showToast(
      error?.message || 'No se pudo verificar la sesión con el servidor.',
      'danger'
    );
  }
}

window.addEventListener('bgstock:unauthorized', () => {
  if (unauthorizedHandled) {
    return;
  }
  unauthorizedHandled = true;
  logout();
  window.history.replaceState(null, '', window.location.pathname);
  showLogin();
  showToast('Tu sesión expiró. Inicia sesión nuevamente.', 'danger');
  window.setTimeout(() => {
    unauthorizedHandled = false;
  }, 1200);
});

boot();
