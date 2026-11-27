import { Toast } from 'bootstrap';
import { escapeHtml } from '../utils/format.js';

function container() {
  return document.getElementById('toast-container');
}

export function showToast(message, type = 'success') {
  const target = container();
  if (!target) {
    return;
  }

  const palette =
    type === 'danger'
      ? 'text-bg-danger'
      : type === 'primary'
        ? 'text-bg-primary'
        : 'text-bg-success';
  const icon =
    type === 'danger'
      ? 'bi-exclamation-octagon'
      : type === 'primary'
        ? 'bi-info-circle'
        : 'bi-check-circle';

  const element = document.createElement('div');
  element.className = `toast align-items-center border-0 ${palette}`;
  element.setAttribute('role', 'status');
  element.setAttribute('aria-live', 'polite');
  element.setAttribute('aria-atomic', 'true');
  element.innerHTML = `
    <div class="d-flex">
      <div class="toast-body d-flex align-items-start gap-2">
        <i class="bi ${icon} mt-1"></i>
        <span>${escapeHtml(message)}</span>
      </div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Cerrar"></button>
    </div>
  `;

  target.appendChild(element);
  element.addEventListener('hidden.bs.toast', () => element.remove());

  const toast = new Toast(element, { delay: 4200, autohide: true });
  toast.show();
}

export function showError(error) {
  const message =
    typeof error === 'string'
      ? error
      : error?.message || 'No se pudo completar la operación.';
  showToast(message, 'danger');
}
