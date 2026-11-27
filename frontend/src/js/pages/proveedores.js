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
import { escapeHtml } from '../utils/format.js';

export async function renderProveedores(container) {
  const admin = isAdmin();
  let providers = [];
  let search = '';

  container.innerHTML = loadingBlock('Cargando proveedores...');

  try {
    providers = await api.proveedores.listar();
  } catch (error) {
    if (error.status === 401) {
      return;
    }
    container.innerHTML = `
      ${pageHeader({ title: 'Proveedores', subtitle: 'Fuentes de abasto.' })}
      ${errorBlock(error.message)}
    `;
    return;
  }

  container.innerHTML = `
    ${pageHeader({
      title: 'Proveedores',
      subtitle: 'Consulta y administra los proveedores del inventario.',
      actions: admin
        ? '<button class="btn btn-brand" id="new-provider" type="button"><i class="bi bi-plus-lg me-1"></i> Nuevo proveedor</button>'
        : ''
    })}
    <section class="section-card">
      <div class="table-toolbar">
        <div class="search-box">
          <i class="bi bi-search"></i>
          <input class="form-control" id="provider-search" type="search" placeholder="Buscar proveedor, contacto o correo" />
        </div>
        <span class="ms-auto small text-muted-soft" id="provider-count"></span>
      </div>
      <div id="providers-table"></div>
    </section>
  `;

  const tableContainer = container.querySelector('#providers-table');
  const searchInput = container.querySelector('#provider-search');
  const countLabel = container.querySelector('#provider-count');

  const renderTable = () => {
    const term = search.toLowerCase();
    const visible = providers.filter((provider) => {
      if (!term) {
        return true;
      }
      return [provider.nombre, provider.contacto, provider.correo, provider.identificacionFiscal]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(term));
    });

    countLabel.textContent = `${visible.length} proveedor${visible.length === 1 ? '' : 'es'}`;

    if (visible.length === 0) {
      tableContainer.innerHTML = emptyState(
        'bi-truck',
        'Sin proveedores para mostrar',
        'Registra un proveedor para asociarlo a los productos.'
      );
      return;
    }

    tableContainer.innerHTML = `
      <div class="table-responsive">
        <table class="table data-table">
          <thead>
            <tr>
              <th>Proveedor</th>
              <th>Contacto</th>
              <th>Correo</th>
              <th>Teléfono</th>
              <th>Dirección</th>
              <th>Estado</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            ${visible
              .map(
                (provider) => `
                  <tr>
                    <td>
                      <div class="cell-strong">${escapeHtml(provider.nombre)}</div>
                      <div class="cell-sub">${escapeHtml(provider.identificacionFiscal || 'Sin identificación fiscal')}</div>
                    </td>
                    <td>${escapeHtml(provider.contacto || '—')}</td>
                    <td class="cell-sub">${escapeHtml(provider.correo || '—')}</td>
                    <td class="cell-sub">${escapeHtml(provider.telefono || '—')}</td>
                    <td class="cell-sub">${escapeHtml(provider.direccion || '—')}</td>
                    <td>
                      ${provider.activo ? '<span class="status-pill ok">Activo</span>' : '<span class="status-pill off">Inactivo</span>'}
                    </td>
                    <td class="actions-cell">
                      ${
                        admin
                          ? `
                            <button class="btn btn-outline-brand btn-sm btn-icon" data-edit="${escapeHtml(provider.id)}" title="Editar">
                              <i class="bi bi-pencil"></i>
                            </button>
                            ${
                              provider.activo
                                ? `<button class="btn btn-danger-soft btn-sm btn-icon" data-delete="${escapeHtml(provider.id)}" title="Desactivar">
                                    <i class="bi bi-slash-circle"></i>
                                  </button>`
                                : ''
                            }
                          `
                          : '<span class="small text-muted-soft">Solo consulta</span>'
                      }
                    </td>
                  </tr>
                `
              )
              .join('')}
          </tbody>
        </table>
      </div>
    `;

    tableContainer.querySelectorAll('[data-edit]').forEach((button) => {
      button.addEventListener('click', () => {
        const provider = providers.find((item) => item.id === button.dataset.edit);
        if (provider) {
          openProviderModal(provider);
        }
      });
    });

    tableContainer.querySelectorAll('[data-delete]').forEach((button) => {
      button.addEventListener('click', () => {
        const provider = providers.find((item) => item.id === button.dataset.delete);
        if (provider) {
          deactivateProvider(provider);
        }
      });
    });
  };

  const reload = async () => {
    tableContainer.innerHTML = loadingBlock('Actualizando proveedores...');
    try {
      providers = await api.proveedores.listar();
      renderTable();
    } catch (error) {
      if (error.status !== 401) {
        tableContainer.innerHTML = errorBlock(error.message);
      }
    }
  };

  const deactivateProvider = async (provider) => {
    const confirmed = await confirmAction({
      title: 'Desactivar proveedor',
      message: `Se desactivará "${provider.nombre}". No se eliminará físicamente.`,
      confirmLabel: 'Desactivar',
      danger: true
    });
    if (!confirmed) {
      return;
    }
    try {
      await api.proveedores.desactivar(provider.id);
      showToast('Proveedor desactivado correctamente.');
      await reload();
    } catch (error) {
      showError(error);
    }
  };

  const openProviderModal = (provider = null) => {
    const editing = Boolean(provider);
    openFormModal({
      title: editing ? 'Editar proveedor' : 'Nuevo proveedor',
      submitLabel: editing ? 'Guardar cambios' : 'Crear proveedor',
      body: `
        <div class="row g-3">
          <div class="col-md-8">
            <label class="form-label" for="provider-name">Nombre</label>
            <input class="form-control" id="provider-name" name="nombre" maxlength="150" required value="${escapeHtml(provider?.nombre || '')}" />
          </div>
          <div class="col-md-4">
            <label class="form-label" for="provider-tax">Identificación fiscal</label>
            <input class="form-control" id="provider-tax" name="identificacionFiscal" maxlength="50" value="${escapeHtml(provider?.identificacionFiscal || '')}" />
          </div>
          <div class="col-md-6">
            <label class="form-label" for="provider-contact">Contacto</label>
            <input class="form-control" id="provider-contact" name="contacto" maxlength="150" value="${escapeHtml(provider?.contacto || '')}" />
          </div>
          <div class="col-md-6">
            <label class="form-label" for="provider-email">Correo</label>
            <input class="form-control" id="provider-email" name="correo" type="email" maxlength="150" value="${escapeHtml(provider?.correo || '')}" />
          </div>
          <div class="col-md-5">
            <label class="form-label" for="provider-phone">Teléfono</label>
            <input class="form-control" id="provider-phone" name="telefono" maxlength="30" value="${escapeHtml(provider?.telefono || '')}" />
          </div>
          <div class="col-md-7">
            <label class="form-label" for="provider-address">Dirección</label>
            <input class="form-control" id="provider-address" name="direccion" maxlength="250" value="${escapeHtml(provider?.direccion || '')}" />
          </div>
        </div>
      `,
      onSubmit: async (formData) => {
        const payload = {
          nombre: String(formData.get('nombre') || '').trim(),
          identificacionFiscal: String(formData.get('identificacionFiscal') || '').trim(),
          contacto: String(formData.get('contacto') || '').trim(),
          correo: String(formData.get('correo') || '').trim(),
          telefono: String(formData.get('telefono') || '').trim(),
          direccion: String(formData.get('direccion') || '').trim()
        };
        if (editing) {
          await api.proveedores.actualizar(provider.id, payload);
          showToast('Proveedor actualizado correctamente.');
        } else {
          await api.proveedores.crear(payload);
          showToast('Proveedor creado correctamente.');
        }
        await reload();
      }
    });
  };

  container.querySelector('#new-provider')?.addEventListener('click', () => openProviderModal());
  searchInput.addEventListener('input', () => {
    search = searchInput.value.trim();
    renderTable();
  });

  renderTable();
}
