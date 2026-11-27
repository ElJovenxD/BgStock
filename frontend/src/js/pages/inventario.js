import { api } from '../api/endpoints.js';
import {
  emptyState,
  errorBlock,
  loadingBlock,
  pageHeader
} from '../components/page.js';
import { showError, showToast } from '../components/toast.js';
import {
  escapeHtml,
  formatQuantity,
  tipoPill
} from '../utils/format.js';

export async function renderInventario(container, { query = {} } = {}) {
  container.innerHTML = loadingBlock('Preparando el registro de inventario...');

  let products = [];
  let providers = [];

  try {
    const [allProducts, allProviders] = await Promise.all([
      api.productos.listar(),
      api.proveedores.listar()
    ]);
    products = allProducts.filter((product) => product.activo);
    providers = allProviders.filter((provider) => provider.activo);
  } catch (error) {
    if (error.status === 401) {
      return;
    }
    container.innerHTML = `
      ${pageHeader({ title: 'Inventario', subtitle: 'Registro de movimientos.' })}
      ${errorBlock(error.message)}
    `;
    return;
  }

  if (products.length === 0) {
    container.innerHTML = `
      ${pageHeader({
        title: 'Inventario',
        subtitle: 'Registra entradas, salidas y ajustes de existencias.'
      })}
      <section class="section-card">
        ${emptyState(
          'bi-box-seam',
          'No hay productos activos',
          'Necesitas al menos un producto activo para registrar movimientos.'
        )}
      </section>
    `;
    return;
  }

  const preselected = query.producto
    ? products.find((product) => product.id === query.producto)
    : null;

  const productOptions = products
    .map(
      (product) => `
        <option value="${escapeHtml(product.id)}" ${preselected?.id === product.id ? 'selected' : ''}>
          ${escapeHtml(product.nombre)} · ${escapeHtml(product.sku)} · stock ${formatQuantity(product.stockActual)} ${escapeHtml(product.unidadMedida || '')}
        </option>
      `
    )
    .join('');

  const providerOptions = providers
    .map(
      (provider) =>
        `<option value="${escapeHtml(provider.id)}">${escapeHtml(provider.nombre)}</option>`
    )
    .join('');

  container.innerHTML = `
    ${pageHeader({
      title: 'Inventario',
      subtitle: 'El servidor valida y calcula el nuevo stock de cada movimiento.',
      actions: '<a class="btn btn-outline-brand" href="#/movimientos"><i class="bi bi-clock-history me-1"></i> Ver historial</a>'
    })}

    <div class="inventory-panel">
      <section class="section-card">
        <div class="section-card-header">
          <div>
            <h3>Registrar movimiento</h3>
            <div class="small text-muted-soft">Selecciona el producto y captura la operación.</div>
          </div>
        </div>
        <div class="section-card-body">
          <div class="alert alert-danger d-none" id="movement-error" role="alert"></div>
          <form id="movement-form" novalidate>
            <div class="mb-3">
              <label class="form-label" for="movement-product">Producto</label>
              <select class="form-select" id="movement-product" name="productoId" required>
                ${productOptions}
              </select>
            </div>

            <div class="row g-3">
              <div class="col-md-6">
                <label class="form-label" for="movement-type">Tipo de movimiento</label>
                <select class="form-select" id="movement-type" name="tipo" required>
                  <option value="ENTRADA">ENTRADA · suma stock</option>
                  <option value="SALIDA">SALIDA · resta stock</option>
                  <option value="AJUSTE">AJUSTE · establece stock destino</option>
                </select>
              </div>
              <div class="col-md-6">
                <label class="form-label" for="movement-quantity" id="movement-quantity-label">Cantidad</label>
                <input
                  class="form-control"
                  id="movement-quantity"
                  name="cantidad"
                  type="number"
                  min="0.001"
                  step="0.001"
                  required
                />
                <div class="form-text" id="movement-quantity-help">
                  Indica la cantidad que se sumará al stock actual.
                </div>
              </div>
              <div class="col-md-6">
                <label class="form-label" for="movement-provider">Proveedor (opcional)</label>
                <select class="form-select" id="movement-provider" name="proveedorId" ${providers.length === 0 ? 'disabled' : ''}>
                  <option value="">Sin proveedor</option>
                  ${providerOptions}
                </select>
              </div>
              <div class="col-md-6">
                <label class="form-label" for="movement-reference">Referencia (opcional)</label>
                <input class="form-control" id="movement-reference" name="referencia" maxlength="100" placeholder="Factura, nota o folio" />
              </div>
              <div class="col-12">
                <label class="form-label" for="movement-reason">Motivo (opcional)</label>
                <input class="form-control" id="movement-reason" name="motivo" maxlength="250" placeholder="Detalle del movimiento" />
              </div>
            </div>

            <div class="d-flex flex-wrap align-items-center gap-2 mt-4">
              <button class="btn btn-brand" type="submit" id="movement-submit">
                <i class="bi bi-check2-circle me-1"></i> Registrar movimiento
              </button>
              <span class="small text-muted-soft">
                No se envía el usuario: el responsable se toma del token de sesión.
              </span>
            </div>
          </form>
        </div>
      </section>

      <aside class="stock-preview" id="stock-preview"></aside>
    </div>
  `;

  const form = container.querySelector('#movement-form');
  const productSelect = container.querySelector('#movement-product');
  const typeSelect = container.querySelector('#movement-type');
  const quantityInput = container.querySelector('#movement-quantity');
  const quantityLabel = container.querySelector('#movement-quantity-label');
  const quantityHelp = container.querySelector('#movement-quantity-help');
  const errorBox = container.querySelector('#movement-error');
  const submitButton = container.querySelector('#movement-submit');
  const preview = container.querySelector('#stock-preview');

  const selectedProduct = () =>
    products.find((product) => product.id === productSelect.value);

  const renderPreview = (result = null) => {
    const product = selectedProduct();
    if (!product) {
      preview.innerHTML = '<div class="text-white-50">Selecciona un producto.</div>';
      return;
    }

    preview.innerHTML = `
      <div class="label">Stock actual</div>
      <div class="value">${formatQuantity(product.stockActual)}</div>
      <div class="unit">${escapeHtml(product.unidadMedida || 'unidad')}</div>
      <div class="product-name">
        <div class="fw-semibold">${escapeHtml(product.nombre)}</div>
        <div class="small text-white-50 mt-1">${escapeHtml(product.sku)} · mínimo ${formatQuantity(product.stockMinimo)}</div>
      </div>
      ${
        result
          ? `
            <div class="result-box mt-3 text-dark">
              <div class="result-label">Movimiento registrado</div>
              <div class="d-flex align-items-center justify-content-between mt-1">
                <span class="small">Stock anterior</span>
                <span class="result-value">${formatQuantity(result.stockAnterior)}</span>
              </div>
              <div class="d-flex align-items-center justify-content-between">
                <span class="small">Stock nuevo</span>
                <span class="result-value">${formatQuantity(result.stockNuevo)}</span>
              </div>
              <div class="mt-2">${tipoPill(result.tipo)}</div>
            </div>
          `
          : ''
      }
    `;
  };

  const updateFormForType = () => {
    const type = typeSelect.value;
    if (type === 'AJUSTE') {
      quantityLabel.textContent = 'Stock destino';
      quantityHelp.textContent =
        'Se establecerá directamente el nuevo stock. No puede ser igual al stock actual.';
      quantityInput.min = '0';
      quantityInput.step = '0.001';
    } else if (type === 'SALIDA') {
      quantityLabel.textContent = 'Cantidad a restar';
      quantityHelp.textContent =
        'El servidor rechazará la salida si el stock resultante fuera negativo.';
      quantityInput.min = '0.001';
      quantityInput.step = '0.001';
    } else {
      quantityLabel.textContent = 'Cantidad a sumar';
      quantityHelp.textContent = 'Indica la cantidad que se sumará al stock actual.';
      quantityInput.min = '0.001';
      quantityInput.step = '0.001';
    }
  };

  productSelect.addEventListener('change', () => {
    errorBox.classList.add('d-none');
    renderPreview();
  });
  typeSelect.addEventListener('change', updateFormForType);

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    errorBox.classList.add('d-none');

    if (!form.reportValidity()) {
      return;
    }

    const data = new FormData(form);
    const providerId = String(data.get('proveedorId') || '').trim();
    const payload = {
      productoId: String(data.get('productoId') || ''),
      tipo: String(data.get('tipo') || ''),
      cantidad: Number(data.get('cantidad')),
      motivo: String(data.get('motivo') || '').trim(),
      referencia: String(data.get('referencia') || '').trim()
    };
    if (providerId) {
      payload.proveedorId = providerId;
    }

    submitButton.disabled = true;
    submitButton.innerHTML =
      '<span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>Registrando';

    try {
      const result = await api.movimientos.registrar(payload);
      const product = selectedProduct();
      if (product) {
        product.stockActual = result.stockNuevo;
      }
      showToast('Movimiento registrado correctamente.');
      quantityInput.value = '';
      form.querySelector('#movement-reason').value = '';
      form.querySelector('#movement-reference').value = '';
      renderPreview(result);
    } catch (error) {
      if (error.status === 401) {
        return;
      }
      errorBox.textContent = error.message;
      errorBox.classList.remove('d-none');
      showError(error);
    } finally {
      submitButton.disabled = false;
      submitButton.innerHTML =
        '<i class="bi bi-check2-circle me-1"></i> Registrar movimiento';
    }
  });

  updateFormForType();
  renderPreview();
}
