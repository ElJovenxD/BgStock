import { api } from '../api/endpoints.js';
import { confirmAction, openFormModal } from '../components/modal.js';
import {
  emptyState,
  errorBlock,
  loadingBlock,
  pageHeader
} from '../components/page.js';
import { showError, showToast } from '../components/toast.js';
import { escapeHtml, formatDate } from '../utils/format.js';

export async function renderUsuarios(container) {
  let operators = [];
  let search = '';

  container.innerHTML = loadingBlock('Cargando usuarios operadores...');

  try {
    const users = await api.usuarios.listar();
    operators = users.filter((user) => user.rol === 'OPERATOR');
  } catch (error) {
    if (error.status === 401) {
      return;
    }
    container.innerHTML = `
      ${pageHeader({ title: 'Usuarios', subtitle: 'Gestión de operadores.' })}
      ${errorBlock(error.message)}
    `;
    return;
  }

  container.innerHTML = `
    ${pageHeader({
      title: 'Usuarios',
      subtitle: 'Crea y desactiva cuentas de operación.',
      actions: '<button class="btn btn-brand" id="new-operator" type="button"><i class="bi bi-person-plus me-1"></i> Nuevo operador</button>'
    })}

    <section class="section-card">
      <div class="table-toolbar">
        <div class="search-box">
          <i class="bi bi-search"></i>
          <input class="form-control" id="user-search" type="search" placeholder="Buscar operador" />
        </div>
        <span class="ms-auto small text-muted-soft" id="user-count"></span>
      </div>
      <div id="users-table"></div>
    </section>
  `;

  const tableContainer = container.querySelector('#users-table');
  const searchInput = container.querySelector('#user-search');
  const countLabel = container.querySelector('#user-count');

  const renderTable = () => {
    const term = search.toLowerCase();
    const visible = operators.filter((user) => {
      if (!term) {
        return true;
      }
      return [user.nombre, user.correo]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(term));
    });

    countLabel.textContent = `${visible.length} operador${visible.length === 1 ? '' : 'es'}`;

    if (visible.length === 0) {
      tableContainer.innerHTML = emptyState(
        'bi-people',
        'Sin operadores para mostrar',
        'Crea el primer operador para permitir el registro de inventario.'
      );
      return;
    }

    tableContainer.innerHTML = `
      <div class="table-responsive">
        <table class="table data-table">
          <thead>
            <tr>
              <th>Operador</th>
              <th>Correo</th>
              <th>Estado</th>
              <th>Creado</th>
              <th>Último acceso</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            ${visible
              .map(
                (user) => `
                  <tr>
                    <td class="cell-strong">${escapeHtml(user.nombre)}</td>
                    <td class="cell-sub">${escapeHtml(user.correo)}</td>
                    <td>
                      ${user.activo ? '<span class="status-pill ok">Activo</span>' : '<span class="status-pill off">Inactivo</span>'}
                    </td>
                    <td class="cell-sub">${escapeHtml(formatDate(user.fechaCreacion))}</td>
                    <td class="cell-sub">${escapeHtml(formatDate(user.ultimoAcceso))}</td>
                    <td class="actions-cell">
                      ${
                        user.activo
                          ? `<button class="btn btn-danger-soft btn-sm btn-icon" data-delete="${escapeHtml(user.id)}" title="Desactivar operador">
                              <i class="bi bi-slash-circle"></i>
                            </button>`
                          : ''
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

    tableContainer.querySelectorAll('[data-delete]').forEach((button) => {
      button.addEventListener('click', () => {
        const user = operators.find((item) => item.id === button.dataset.delete);
        if (user) {
          deactivateOperator(user);
        }
      });
    });
  };

  const reload = async () => {
    tableContainer.innerHTML = loadingBlock('Actualizando operadores...');
    try {
      const users = await api.usuarios.listar();
      operators = users.filter((user) => user.rol === 'OPERATOR');
      renderTable();
    } catch (error) {
      if (error.status !== 401) {
        tableContainer.innerHTML = errorBlock(error.message);
      }
    }
  };

  const deactivateOperator = async (user) => {
    const confirmed = await confirmAction({
      title: 'Desactivar operador',
      message: `Se desactivará la cuenta de "${user.nombre}". No podrá iniciar sesión ni registrar movimientos.`,
      confirmLabel: 'Desactivar',
      danger: true
    });
    if (!confirmed) {
      return;
    }
    try {
      await api.usuarios.desactivar(user.id);
      showToast('Operador desactivado correctamente.');
      await reload();
    } catch (error) {
      showError(error);
    }
  };

  const openOperatorModal = () => {
    openFormModal({
      title: 'Nuevo operador',
      submitLabel: 'Crear operador',
      size: 'modal-md',
      body: `
        <div class="mb-3">
          <label class="form-label" for="operator-name">Nombre</label>
          <input class="form-control" id="operator-name" name="nombre" maxlength="100" required />
        </div>
        <div class="mb-3">
          <label class="form-label" for="operator-email">Correo</label>
          <input class="form-control" id="operator-email" name="correo" type="email" maxlength="150" required />
        </div>
        <div>
          <label class="form-label" for="operator-password">Contraseña inicial</label>
          <input class="form-control" id="operator-password" name="contrasena" type="password" minlength="8" maxlength="100" autocomplete="new-password" required />
          <div class="form-text">Mínimo 8 caracteres. El operador podrá usarla para iniciar sesión.</div>
        </div>
        <div class="alert alert-light border mt-3 mb-0 small text-muted-soft">
          <i class="bi bi-shield-check me-1"></i>
          Solo se crean cuentas OPERATOR. Los administradores se gestionan mediante el mecanismo seguro de inicialización.
        </div>
      `,
      onSubmit: async (formData) => {
        const payload = {
          nombre: String(formData.get('nombre') || '').trim(),
          correo: String(formData.get('correo') || '').trim(),
          contrasena: String(formData.get('contrasena') || '')
        };
        await api.usuarios.crear(payload);
        showToast('Operador creado correctamente.');
        await reload();
      }
    });
  };

  container.querySelector('#new-operator')?.addEventListener('click', openOperatorModal);
  searchInput.addEventListener('input', () => {
    search = searchInput.value.trim();
    renderTable();
  });

  renderTable();
}
