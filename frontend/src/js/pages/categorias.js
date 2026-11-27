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
import { escapeHtml, formatDate } from '../utils/format.js';

export async function renderCategorias(container) {
  const admin = isAdmin();
  let categories = [];
  let search = '';

  container.innerHTML = loadingBlock('Cargando categorías...');

  try {
    categories = await api.categorias.listar();
  } catch (error) {
    if (error.status === 401) {
      return;
    }
    container.innerHTML = `
      ${pageHeader({ title: 'Categorías', subtitle: 'Organización del catálogo.' })}
      ${errorBlock(error.message)}
    `;
    return;
  }

  container.innerHTML = `
    ${pageHeader({
      title: 'Categorías',
      subtitle: 'Organiza los productos por grupos de inventario.',
      actions: admin
        ? '<button class="btn btn-brand" id="new-category" type="button"><i class="bi bi-plus-lg me-1"></i> Nueva categoría</button>'
        : ''
    })}
    <section class="section-card">
      <div class="table-toolbar">
        <div class="search-box">
          <i class="bi bi-search"></i>
          <input class="form-control" id="category-search" type="search" placeholder="Buscar categoría" />
        </div>
        <span class="ms-auto small text-muted-soft" id="category-count"></span>
      </div>
      <div id="categories-table"></div>
    </section>
  `;

  const tableContainer = container.querySelector('#categories-table');
  const searchInput = container.querySelector('#category-search');
  const countLabel = container.querySelector('#category-count');

  const renderTable = () => {
    const term = search.toLowerCase();
    const visible = categories.filter((category) => {
      if (!term) {
        return true;
      }
      return (
        String(category.nombre || '').toLowerCase().includes(term) ||
        String(category.descripcion || '').toLowerCase().includes(term)
      );
    });

    countLabel.textContent = `${visible.length} categoría${visible.length === 1 ? '' : 's'}`;

    if (visible.length === 0) {
      tableContainer.innerHTML = emptyState(
        'bi-tags',
        'Sin categorías para mostrar',
        'Registra una categoría para comenzar a organizar el catálogo.'
      );
      return;
    }

    tableContainer.innerHTML = `
      <div class="table-responsive">
        <table class="table data-table">
          <thead>
            <tr>
              <th>Categoría</th>
              <th>Descripción</th>
              <th>Estado</th>
              <th>Última actualización</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            ${visible
              .map(
                (category) => `
                  <tr>
                    <td>
                      <div class="cell-strong">${escapeHtml(category.nombre)}</div>
                      <div class="cell-sub">${escapeHtml(category.nombreNormalizado || '')}</div>
                    </td>
                    <td class="text-muted-soft">${escapeHtml(category.descripcion || 'Sin descripción')}</td>
                    <td>
                      ${category.activo ? '<span class="status-pill ok">Activa</span>' : '<span class="status-pill off">Inactiva</span>'}
                    </td>
                    <td class="cell-sub">${escapeHtml(formatDate(category.fechaActualizacion))}</td>
                    <td class="actions-cell">
                      ${
                        admin
                          ? `
                            <button class="btn btn-outline-brand btn-sm btn-icon" data-edit="${escapeHtml(category.id)}" title="Editar">
                              <i class="bi bi-pencil"></i>
                            </button>
                            ${
                              category.activo
                                ? `<button class="btn btn-danger-soft btn-sm btn-icon" data-delete="${escapeHtml(category.id)}" title="Desactivar">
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
        const category = categories.find((item) => item.id === button.dataset.edit);
        if (category) {
          openCategoryModal(category);
        }
      });
    });

    tableContainer.querySelectorAll('[data-delete]').forEach((button) => {
      button.addEventListener('click', () => {
        const category = categories.find((item) => item.id === button.dataset.delete);
        if (category) {
          deactivateCategory(category);
        }
      });
    });
  };

  const reload = async () => {
    tableContainer.innerHTML = loadingBlock('Actualizando categorías...');
    try {
      categories = await api.categorias.listar();
      renderTable();
    } catch (error) {
      if (error.status !== 401) {
        tableContainer.innerHTML = errorBlock(error.message);
      }
    }
  };

  const deactivateCategory = async (category) => {
    const confirmed = await confirmAction({
      title: 'Desactivar categoría',
      message: `Se desactivará "${category.nombre}". Los productos existentes conservarán su referencia.`,
      confirmLabel: 'Desactivar',
      danger: true
    });
    if (!confirmed) {
      return;
    }
    try {
      await api.categorias.desactivar(category.id);
      showToast('Categoría desactivada correctamente.');
      await reload();
    } catch (error) {
      showError(error);
    }
  };

  const openCategoryModal = (category = null) => {
    const editing = Boolean(category);
    openFormModal({
      title: editing ? 'Editar categoría' : 'Nueva categoría',
      submitLabel: editing ? 'Guardar cambios' : 'Crear categoría',
      size: 'modal-md',
      body: `
        <div class="mb-3">
          <label class="form-label" for="category-name">Nombre</label>
          <input class="form-control" id="category-name" name="nombre" maxlength="100" required value="${escapeHtml(category?.nombre || '')}" />
        </div>
        <div>
          <label class="form-label" for="category-description">Descripción</label>
          <textarea class="form-control" id="category-description" name="descripcion" rows="3" maxlength="500">${escapeHtml(category?.descripcion || '')}</textarea>
        </div>
      `,
      onSubmit: async (formData) => {
        const payload = {
          nombre: String(formData.get('nombre') || '').trim(),
          descripcion: String(formData.get('descripcion') || '').trim()
        };
        if (editing) {
          await api.categorias.actualizar(category.id, payload);
          showToast('Categoría actualizada correctamente.');
        } else {
          await api.categorias.crear(payload);
          showToast('Categoría creada correctamente.');
        }
        await reload();
      }
    });
  };

  container.querySelector('#new-category')?.addEventListener('click', () => openCategoryModal());
  searchInput.addEventListener('input', () => {
    search = searchInput.value.trim();
    renderTable();
  });

  renderTable();
}
