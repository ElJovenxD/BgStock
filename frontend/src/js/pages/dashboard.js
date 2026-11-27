import { api } from '../api/endpoints.js';
import { emptyState, errorBlock, loadingBlock, pageHeader } from '../components/page.js';
import {
  escapeHtml,
  formatDate,
  formatQuantity,
  shortId,
  tipoPill
} from '../utils/format.js';

export async function renderDashboard(container) {
  container.innerHTML = loadingBlock('Consultando el estado del inventario...');

  try {
    const [dashboard, productos] = await Promise.all([
      api.dashboard(),
      api.productos.listar().catch(() => [])
    ]);

    const productMap = new Map(productos.map((product) => [product.id, product]));
    const movimientos = dashboard.movimientosRecientes ?? [];
    const rows = movimientos
      .map((movement) => {
        const product = productMap.get(movement.productoId);
        const productLabel = product
          ? `
            <div class="cell-strong">${escapeHtml(product.nombre)}</div>
            <span class="sku-chip">${escapeHtml(product.sku)}</span>
          `
          : `
            <div class="cell-strong">Producto ${escapeHtml(shortId(movement.productoId))}</div>
            <div class="cell-sub">Sin detalle disponible</div>
          `;

        return `
          <tr>
            <td>${productLabel}</td>
            <td>${tipoPill(movement.tipo)}</td>
            <td class="fw-semibold">${formatQuantity(movement.cantidad)}</td>
            <td>
              <div class="fw-semibold">${formatQuantity(movement.stockNuevo)}</div>
              <div class="cell-sub">Antes: ${formatQuantity(movement.stockAnterior)}</div>
            </td>
            <td class="cell-sub">${escapeHtml(formatDate(movement.fecha))}</td>
          </tr>
        `;
      })
      .join('');

    const statCard = (accent, icon, label, value, note = '') => `
      <article class="stat-card" style="--accent:${accent}">
        <span class="stat-icon"><i class="bi ${icon}"></i></span>
        <div class="stat-label">${escapeHtml(label)}</div>
        <div class="stat-value">${value}</div>
        ${note ? `<div class="stat-note">${escapeHtml(note)}</div>` : ''}
      </article>
    `;

    container.innerHTML = `
      ${pageHeader({
        title: 'Dashboard',
        subtitle: 'Resumen actual del inventario y actividad reciente.',
        actions: `
          <a class="btn btn-outline-brand" href="#/productos">
            <i class="bi bi-box-seam me-1"></i> Productos
          </a>
          <a class="btn btn-brand" href="#/inventario">
            <i class="bi bi-arrow-left-right me-1"></i> Registrar movimiento
          </a>
        `
      })}

      <div class="stat-grid">
        ${statCard('#1769AA', 'bi-box-seam', 'Productos activos', dashboard.totalProductosActivos, 'Catálogo vigente')}
        ${statCard('#A56315', 'bi-exclamation-triangle', 'Stock bajo', dashboard.productosStockBajo, 'Requieren reposición')}
        ${statCard('#D94A4A', 'bi-x-octagon', 'Agotados', dashboard.productosAgotados, 'Sin existencias')}
        ${statCard('#2E7D6B', 'bi-tags', 'Categorías activas', dashboard.totalCategoriasActivas, 'Catálogo organizado')}
        ${statCard('#5B5FC7', 'bi-truck', 'Proveedores activos', dashboard.totalProveedoresActivos, 'Fuentes de abasto')}
      </div>

      <div class="content-grid">
        <section class="section-card">
          <div class="section-card-header">
            <div>
              <h3>Movimientos recientes</h3>
              <div class="small text-muted-soft">Últimos registros de inventario.</div>
            </div>
            <a class="btn btn-outline-brand btn-sm" href="#/movimientos">Ver historial</a>
          </div>
          <div class="table-responsive">
            <table class="table data-table">
              <thead>
                <tr>
                  <th>Producto</th>
                  <th>Tipo</th>
                  <th>Cantidad</th>
                  <th>Stock</th>
                  <th>Fecha</th>
                </tr>
              </thead>
              <tbody>
                ${
                  rows ||
                  `<tr><td colspan="5" class="table-empty">${emptyState(
                    'bi-clock-history',
                    'Sin movimientos registrados',
                    'Los movimientos aparecerán aquí cuando se registren.'
                  )}</td></tr>`
                }
              </tbody>
            </table>
          </div>
        </section>

        <aside class="d-flex flex-column gap-3">
          <section class="section-card">
            <div class="section-card-header">
              <h3>Accesos rápidos</h3>
            </div>
            <div class="section-card-body">
              <div class="quick-actions">
                <a class="quick-action" href="#/inventario">
                  <i class="bi bi-arrow-left-right"></i>
                  <span>Registrar entrada, salida o ajuste</span>
                </a>
                <a class="quick-action" href="#/productos">
                  <i class="bi bi-search"></i>
                  <span>Consultar productos y existencias</span>
                </a>
                <a class="quick-action" href="#/movimientos">
                  <i class="bi bi-clock-history"></i>
                  <span>Revisar historial de movimientos</span>
                </a>
              </div>
            </div>
          </section>

          <section class="section-card">
            <div class="section-card-header">
              <h3>Atención de stock</h3>
            </div>
            <div class="section-card-body">
              <div class="d-flex justify-content-between align-items-center py-2 border-bottom">
                <span class="small text-muted-soft">Stock bajo</span>
                <span class="fw-bold">${dashboard.productosStockBajo}</span>
              </div>
              <div class="d-flex justify-content-between align-items-center py-2">
                <span class="small text-muted-soft">Agotados</span>
                <span class="fw-bold text-danger">${dashboard.productosAgotados}</span>
              </div>
              <a class="btn btn-outline-brand btn-sm w-100 mt-2" href="#/productos">
                Revisar catálogo
              </a>
            </div>
          </section>
        </aside>
      </div>
    `;
  } catch (error) {
    if (error.status === 401) {
      return;
    }
    container.innerHTML = `
      ${pageHeader({ title: 'Dashboard', subtitle: 'Resumen del inventario.' })}
      ${errorBlock(error.message)}
    `;
  }
}
