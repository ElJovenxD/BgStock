import { api } from '../api/endpoints.js';
import { getCurrentUser, isAdmin } from '../auth/auth.js';
import {
  emptyState,
  errorBlock,
  loadingBlock,
  pageHeader
} from '../components/page.js';
import {
  escapeHtml,
  formatDate,
  formatQuantity,
  shortId,
  tipoPill
} from '../utils/format.js';

export async function renderMovimientos(container) {
  container.innerHTML = loadingBlock('Cargando historial de movimientos...');

  const currentUser = getCurrentUser();
  let movements = [];
  let products = [];
  let users = [];

  try {
    const [movementList, productList, userList] = await Promise.all([
      api.movimientos.listar(),
      api.productos.listar().catch(() => []),
      isAdmin() ? api.usuarios.listar().catch(() => []) : Promise.resolve([])
    ]);
    movements = movementList;
    products = productList;
    users = userList;
  } catch (error) {
    if (error.status === 401) {
      return;
    }
    container.innerHTML = `
      ${pageHeader({ title: 'Movimientos', subtitle: 'Historial de inventario.' })}
      ${errorBlock(error.message)}
    `;
    return;
  }

  const productMap = new Map(products.map((product) => [product.id, product]));
  const userMap = new Map(users.map((user) => [user.id, user]));
  if (currentUser?.id) {
    userMap.set(currentUser.id, currentUser);
  }

  container.innerHTML = `
    ${pageHeader({
      title: 'Movimientos',
      subtitle: 'Trazabilidad de entradas, salidas y ajustes registrados.',
      actions: '<a class="btn btn-brand" href="#/inventario"><i class="bi bi-plus-lg me-1"></i> Registrar movimiento</a>'
    })}

    <section class="section-card">
      <div class="table-toolbar">
        <div class="search-box">
          <i class="bi bi-search"></i>
          <input class="form-control" id="movement-search" type="search" placeholder="Buscar por producto, motivo o referencia" />
        </div>
        <select class="form-select" id="movement-type-filter" style="max-width: 190px">
          <option value="todos">Todos los tipos</option>
          <option value="ENTRADA">Entradas</option>
          <option value="SALIDA">Salidas</option>
          <option value="AJUSTE">Ajustes</option>
        </select>
        <span class="ms-auto small text-muted-soft" id="movement-count"></span>
      </div>
      <div id="movements-table"></div>
    </section>
  `;

  const tableContainer = container.querySelector('#movements-table');
  const searchInput = container.querySelector('#movement-search');
  const typeFilter = container.querySelector('#movement-type-filter');
  const countLabel = container.querySelector('#movement-count');

  const renderTable = () => {
    const term = searchInput.value.trim().toLowerCase();
    const tipo = typeFilter.value;
    const visible = movements.filter((movement) => {
      if (tipo !== 'todos' && movement.tipo !== tipo) {
        return false;
      }
      if (!term) {
        return true;
      }
      const product = productMap.get(movement.productoId);
      const responsible = userMap.get(movement.usuarioId);
      return [
        product?.nombre,
        product?.sku,
        movement.motivo,
        movement.referencia,
        responsible?.nombre
      ]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(term));
    });

    countLabel.textContent = `${visible.length} movimiento${visible.length === 1 ? '' : 's'}`;

    if (visible.length === 0) {
      tableContainer.innerHTML = emptyState(
        'bi-clock-history',
        'Sin movimientos para mostrar',
        'Registra una entrada, salida o ajuste desde Inventario.'
      );
      return;
    }

    tableContainer.innerHTML = `
      <div class="table-responsive">
        <table class="table data-table">
          <thead>
            <tr>
              <th>Producto</th>
              <th>Tipo</th>
              <th>Cantidad</th>
              <th>Stock anterior</th>
              <th>Stock nuevo</th>
              <th>Responsable</th>
              <th>Fecha</th>
              <th>Detalle</th>
            </tr>
          </thead>
          <tbody>
            ${visible
              .map((movement) => {
                const product = productMap.get(movement.productoId);
                const responsible = userMap.get(movement.usuarioId);
                const productLabel = product
                  ? `
                    <div class="cell-strong">${escapeHtml(product.nombre)}</div>
                    <span class="sku-chip">${escapeHtml(product.sku)}</span>
                  `
                  : `
                    <div class="cell-strong">Producto ${escapeHtml(shortId(movement.productoId))}</div>
                    <div class="cell-sub">Sin detalle de catálogo</div>
                  `;
                const responsibleLabel = responsible
                  ? `
                    <div>${escapeHtml(responsible.nombre)}</div>
                    <div class="cell-sub">${escapeHtml(responsible.correo || '')}</div>
                  `
                  : `
                    <div>Usuario ${escapeHtml(shortId(movement.usuarioId))}</div>
                    <div class="cell-sub">Sin nombre disponible</div>
                  `;
                const detail = [movement.motivo, movement.referencia]
                  .filter(Boolean)
                  .map((value) => escapeHtml(value))
                  .join('<br />');

                return `
                  <tr>
                    <td>${productLabel}</td>
                    <td>${tipoPill(movement.tipo)}</td>
                    <td class="fw-semibold">${formatQuantity(movement.cantidad)}</td>
                    <td>${formatQuantity(movement.stockAnterior)}</td>
                    <td class="fw-semibold">${formatQuantity(movement.stockNuevo)}</td>
                    <td>${responsibleLabel}</td>
                    <td class="cell-sub">${escapeHtml(formatDate(movement.fecha))}</td>
                    <td class="cell-sub">${detail || '—'}</td>
                  </tr>
                `;
              })
              .join('')}
          </tbody>
        </table>
      </div>
    `;
  };

  searchInput.addEventListener('input', renderTable);
  typeFilter.addEventListener('change', renderTable);

  renderTable();
}
