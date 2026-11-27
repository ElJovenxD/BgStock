import { api } from '../api/endpoints.js';
import { isAdmin } from '../auth/auth.js';
import { confirmAction, openFormModal } from '../components/modal.js';
import {
  emptyState,
  errorBlock,
  loadingBlock,
  pageHeader
} from '../components/page.js';
import { showError, showToast } from '../components/toast.js';
import {
  escapeHtml,
  formatMoney,
  formatQuantity,
  getStockStatus,
  mergeById,
  stockBadge
} from '../utils/format.js';

export async function renderProductos(container) {
  const admin = isAdmin();
  let products = [];
  let categories = [];
  let providers = [];
  let statusFilter = 'todos';

  container.innerHTML = loadingBlock('Cargando productos...');

  try {
    [products, categories, providers] = await Promise.all([
      api.productos.listar(),
      api.categorias.listar(),
      api.proveedores.listar()
    ]);
  } catch (error) {
    if (error.status === 401) {
      return;
    }
    container.innerHTML = `
      ${pageHeader({ title: 'Productos', subtitle: 'Catálogo y existencias.' })}
      ${errorBlock(error.message)}
    `;
    return;
  }

  const categoryMap = () => new Map(categories.map((item) => [item.id, item]));
  const providerMap = () => new Map(providers.map((item) => [item.id, item]));

  container.innerHTML = `
    ${pageHeader({
      title: 'Productos',
      subtitle: 'Consulta el catálogo, precios y estado de existencias.',
      actions: admin
        ? '<button class="btn btn-brand" id="new-product" type="button"><i class="bi bi-plus-lg me-1"></i> Nuevo producto</button>'
        : ''
    })}

    <section class="section-card">
      <div class="table-toolbar">
        <form class="search-box" id="product-search">
          <i class="bi bi-search"></i>
          <input
            class="form-control"
            id="product-search-input"
            type="search"
            placeholder="Buscar por nombre o SKU"
            autocomplete="off"
          />
        </form>
        <select class="form-select" id="product-status-filter" style="max-width: 190px">
          <option value="todos">Todos los estados</option>
          <option value="activos">Solo activos</option>
          <option value="bajo">Stock bajo</option>
          <option value="agotados">Agotados</option>
          <option value="inactivos">Inactivos</option>
        </select>
        <button class="btn btn-outline-brand" id="product-search-clear" type="button">
          Limpiar
        </button>
        <span class="ms-auto small text-muted-soft" id="product-count"></span>
      </div>
      <div id="products-table"></div>
    </section>
  `;

  const tableContainer = container.querySelector('#products-table');
  const searchForm = container.querySelector('#product-search');
  const searchInput = container.querySelector('#product-search-input');
  const statusSelect = container.querySelector('#product-status-filter');
  const clearButton = container.querySelector('#product-search-clear');
  const countLabel = container.querySelector('#product-count');

  const filteredProducts = () => {
    return products.filter((product) => {
      if (statusFilter === 'activos' && !product.activo) {
        return false;
      }
      if (statusFilter === 'inactivos' && product.activo) {
        return false;
      }
      if (statusFilter === 'bajo' && getStockStatus(product) !== 'low') {
        return false;
      }
      if (statusFilter === 'agotados' && getStockStatus(product) !== 'out') {
        return false;
      }
      return true;
    });
  };

  const renderTable = () => {
    const visible = filteredProducts();
    const categoryById = categoryMap();
    const providerById = providerMap();
    countLabel.textContent = `${visible.length} producto${visible.length === 1 ? '' : 's'}`;

    if (visible.length === 0) {
      tableContainer.innerHTML = emptyState(
        'bi-box-seam',
        'Sin productos para mostrar',
        'Ajusta la búsqueda o registra el primer producto del catálogo.'
      );
      return;
    }

    tableContainer.innerHTML = `
      <div class="table-responsive">
        <table class="table data-table">
          <thead>
            <tr>
              <th>Producto</th>
              <th>Categoría / proveedor</th>
              <th>Stock</th>
              <th>Precios</th>
              <th>Unidad</th>
              <th>Estado</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            ${visible
              .map((product) => {
                const category = categoryById.get(product.categoriaId);
                const provider = providerById.get(product.proveedorId);
                const status = getStockStatus(product);
                return `
                  <tr>
                    <td>
                      <div class="cell-strong">${escapeHtml(product.nombre)}</div>
                      <div class="d-flex align-items-center gap-2 mt-1">
                        <span class="sku-chip">${escapeHtml(product.sku)}</span>
                        ${product.activo ? '' : '<span class="status-pill off">Inactivo</span>'}
                      </div>
                    </td>
                    <td>
                      <div>${escapeHtml(category?.nombre || 'Sin categoría')}</div>
                      <div class="cell-sub">${escapeHtml(provider?.nombre || 'Sin proveedor')}</div>
                    </td>
                    <td>
                      <div class="stock-value ${status}">${formatQuantity(product.stockActual)}</div>
                      <div class="cell-sub mb-1">Mín. ${formatQuantity(product.stockMinimo)}</div>
                      ${stockBadge(product)}
                    </td>
                    <td class="price-cell">
                      <div class="price-main">${formatMoney(product.precioVenta)}</div>
                      <div class="price-sub">Compra: ${formatMoney(product.precioCompra)}</div>
                    </td>
                    <td class="cell-sub">${escapeHtml(product.unidadMedida || '—')}</td>
                    <td>
                      ${product.activo ? '<span class="status-pill ok">Activo</span>' : '<span class="status-pill off">Inactivo</span>'}
                    </td>
                    <td class="actions-cell">
                      <a
                        class="btn btn-outline-brand btn-sm btn-icon"
                        href="#/inventario?producto=${encodeURIComponent(product.id)}"
                        title="Registrar movimiento"
                      >
                        <i class="bi bi-arrow-left-right"></i>
                      </a>
                      ${
                        admin
                          ? `
                            <button class="btn btn-outline-brand btn-sm btn-icon" data-edit="${escapeHtml(product.id)}" title="Editar">
                              <i class="bi bi-pencil"></i>
                            </button>
                            ${
                              product.activo
                                ? `<button class="btn btn-danger-soft btn-sm btn-icon" data-delete="${escapeHtml(product.id)}" title="Desactivar">
                                    <i class="bi bi-slash-circle"></i>
                                  </button>`
                                : ''
                            }
                          `
                          : ''
                      }
                    </td>
                  </tr>
                `;
              })
              .join('')}
          </tbody>
        </table>
      </div>
    `;

    tableContainer.querySelectorAll('[data-edit]').forEach((button) => {
      button.addEventListener('click', () => {
        const product = products.find((item) => item.id === button.dataset.edit);
        if (product) {
          openProductModal(product);
        }
      });
    });

    tableContainer.querySelectorAll('[data-delete]').forEach((button) => {
      button.addEventListener('click', () => {
        const product = products.find((item) => item.id === button.dataset.delete);
        if (product) {
          deactivateProduct(product);
        }
      });
    });
  };

  const reloadProducts = async () => {
    tableContainer.innerHTML = loadingBlock('Actualizando productos...');
    try {
      products = await api.productos.listar();
      renderTable();
    } catch (error) {
      if (error.status !== 401) {
        tableContainer.innerHTML = errorBlock(error.message);
      }
    }
  };

  const deactivateProduct = async (product) => {
    const confirmed = await confirmAction({
      title: 'Desactivar producto',
      message: `Se desactivará "${product.nombre}". No se eliminará físicamente y su historial se conservará.`,
      confirmLabel: 'Desactivar',
      danger: true
    });
    if (!confirmed) {
      return;
    }
    try {
      await api.productos.desactivar(product.id);
      showToast('Producto desactivado correctamente.');
      await reloadProducts();
    } catch (error) {
      showError(error);
    }
  };

  const openProductModal = (product = null) => {
    const activeCategories = categories.filter((item) => item.activo);
    const activeProviders = providers.filter((item) => item.activo);

    if (activeCategories.length === 0 || activeProviders.length === 0) {
      showError('Necesitas al menos una categoría y un proveedor activos.');
      return;
    }

    const editing = Boolean(product);
    const categoryOptions = activeCategories
      .map(
        (item) =>
          `<option value="${escapeHtml(item.id)}" ${product?.categoriaId === item.id ? 'selected' : ''}>${escapeHtml(item.nombre)}</option>`
      )
      .join('');
    const providerOptions = activeProviders
      .map(
        (item) =>
          `<option value="${escapeHtml(item.id)}" ${product?.proveedorId === item.id ? 'selected' : ''}>${escapeHtml(item.nombre)}</option>`
      )
      .join('');

    openFormModal({
      title: editing ? 'Editar producto' : 'Nuevo producto',
      submitLabel: editing ? 'Guardar cambios' : 'Crear producto',
      body: `
        <div class="row g-3">
          <div class="col-md-5">
            <label class="form-label" for="product-sku">SKU</label>
            <input class="form-control" id="product-sku" name="sku" maxlength="64" required value="${escapeHtml(product?.sku || '')}" />
          </div>
          <div class="col-md-7">
            <label class="form-label" for="product-nombre">Nombre</label>
            <input class="form-control" id="product-nombre" name="nombre" maxlength="150" required value="${escapeHtml(product?.nombre || '')}" />
          </div>
          <div class="col-12">
            <label class="form-label" for="product-descripcion">Descripción</label>
            <textarea class="form-control" id="product-descripcion" name="descripcion" rows="2" maxlength="1000">${escapeHtml(product?.descripcion || '')}</textarea>
          </div>
          <div class="col-md-6">
            <label class="form-label" for="product-categoria">Categoría</label>
            <select class="form-select" id="product-categoria" name="categoriaId" required>
              ${categoryOptions}
            </select>
          </div>
          <div class="col-md-6">
            <label class="form-label" for="product-proveedor">Proveedor</label>
            <select class="form-select" id="product-proveedor" name="proveedorId" required>
              ${providerOptions}
            </select>
          </div>
          <div class="col-md-6">
            <label class="form-label" for="product-precio-compra">Precio de compra</label>
            <input class="form-control" id="product-precio-compra" name="precioCompra" type="number" min="0" step="0.01" required value="${escapeHtml(product?.precioCompra ?? '')}" />
          </div>
          <div class="col-md-6">
            <label class="form-label" for="product-precio-venta">Precio de venta</label>
            <input class="form-control" id="product-precio-venta" name="precioVenta" type="number" min="0" step="0.01" required value="${escapeHtml(product?.precioVenta ?? '')}" />
          </div>
          <div class="col-md-6">
            <label class="form-label" for="product-stock-minimo">Stock mínimo</label>
            <input class="form-control" id="product-stock-minimo" name="stockMinimo" type="number" min="0" step="0.001" required value="${escapeHtml(product?.stockMinimo ?? '0')}" />
          </div>
          <div class="col-md-6">
            <label class="form-label" for="product-unidad">Unidad de medida</label>
            <input class="form-control" id="product-unidad" name="unidadMedida" maxlength="30" required value="${escapeHtml(product?.unidadMedida || 'unidad')}" />
          </div>
          <div class="col-12">
            <div class="alert alert-light border mb-0 small text-muted-soft">
              <i class="bi bi-info-circle me-1"></i>
              El stock actual no se modifica desde este formulario. Usa Inventario para registrar entradas, salidas o ajustes.
            </div>
          </div>
        </div>
      `,
      onSubmit: async (formData) => {
        const payload = {
          sku: String(formData.get('sku') || '').trim(),
          nombre: String(formData.get('nombre') || '').trim(),
          descripcion: String(formData.get('descripcion') || '').trim(),
          categoriaId: String(formData.get('categoriaId') || ''),
          proveedorId: String(formData.get('proveedorId') || ''),
          precioCompra: Number(formData.get('precioCompra')),
          precioVenta: Number(formData.get('precioVenta')),
          stockMinimo: Number(formData.get('stockMinimo')),
          unidadMedida: String(formData.get('unidadMedida') || '').trim()
        };

        if (editing) {
          await api.productos.actualizar(product.id, payload);
          showToast('Producto actualizado correctamente.');
        } else {
          await api.productos.crear(payload);
          showToast('Producto creado correctamente. Su stock inicial es 0.');
        }
        await reloadProducts();
      }
    });
  };

  container.querySelector('#new-product')?.addEventListener('click', () => openProductModal());

  searchForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const term = searchInput.value.trim();
    tableContainer.innerHTML = loadingBlock('Buscando productos...');

    try {
      if (!term) {
        products = await api.productos.listar();
      } else {
        let results = [];
        try {
          const bySku = await api.productos.buscarPorSku(term);
          if (bySku) {
            results.push(bySku);
          }
        } catch (error) {
          if (error.status !== 404) {
            throw error;
          }
        }
        const byName = await api.productos.buscarPorNombre(term);
        products = mergeById(results, byName);
      }
      renderTable();
    } catch (error) {
      if (error.status !== 401) {
        tableContainer.innerHTML = errorBlock(error.message);
      }
    }
  });

  statusSelect.addEventListener('change', () => {
    statusFilter = statusSelect.value;
    renderTable();
  });

  clearButton.addEventListener('click', () => {
    searchInput.value = '';
    statusSelect.value = 'todos';
    statusFilter = 'todos';
    reloadProducts();
  });

  renderTable();
}
