import { Modal } from 'bootstrap';
import { escapeHtml } from '../utils/format.js';
import { showError } from './toast.js';

let modalSequence = 0;

export function openFormModal({
  title,
  body,
  submitLabel = 'Guardar',
  cancelLabel = 'Cancelar',
  onSubmit,
  size = 'modal-lg'
}) {
  const modalId = `bgstock-modal-${++modalSequence}`;
  const element = document.createElement('div');
  element.className = 'modal fade';
  element.id = modalId;
  element.tabIndex = -1;
  element.setAttribute('aria-hidden', 'true');
  element.innerHTML = `
    <div class="modal-dialog ${size} modal-dialog-centered modal-dialog-scrollable">
      <div class="modal-content">
        <form novalidate>
          <div class="modal-header">
            <h2 class="modal-title">${title}</h2>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
          </div>
          <div class="modal-body">${body}</div>
          <div class="modal-footer">
            <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">${cancelLabel}</button>
            <button type="submit" class="btn btn-brand">${submitLabel}</button>
          </div>
        </form>
      </div>
    </div>
  `;

  document.body.appendChild(element);

  const modal = new Modal(element);
  const form = element.querySelector('form');
  const submitButton = form.querySelector('button[type="submit"]');
  const originalLabel = submitButton.innerHTML;

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!form.reportValidity()) {
      return;
    }

    submitButton.disabled = true;
    submitButton.innerHTML =
      '<span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>Guardando';

    try {
      await onSubmit(new FormData(form), form);
      modal.hide();
    } catch (error) {
      showError(error);
    } finally {
      submitButton.disabled = false;
      submitButton.innerHTML = originalLabel;
    }
  });

  element.addEventListener('shown.bs.modal', () => {
    form.querySelector('input, select, textarea, button')?.focus();
  });
  element.addEventListener('hidden.bs.modal', () => element.remove());

  modal.show();
  return { element, modal, form, close: () => modal.hide() };
}

export function openModal({ title, body, footer = '', size = 'modal-lg' }) {
  const element = document.createElement('div');
  element.className = 'modal fade';
  element.tabIndex = -1;
  element.setAttribute('aria-hidden', 'true');
  element.innerHTML = `
    <div class="modal-dialog ${size} modal-dialog-centered modal-dialog-scrollable">
      <div class="modal-content">
        <div class="modal-header">
          <h2 class="modal-title">${title}</h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
        </div>
        <div class="modal-body">${body}</div>
        ${footer ? `<div class="modal-footer">${footer}</div>` : ''}
      </div>
    </div>
  `;

  document.body.appendChild(element);
  const modal = new Modal(element);
  element.addEventListener('hidden.bs.modal', () => element.remove());
  modal.show();
  return { element, modal, close: () => modal.hide() };
}

export function confirmAction({
  title = 'Confirmar operación',
  message,
  confirmLabel = 'Confirmar',
  danger = true
}) {
  return new Promise((resolve) => {
    let resolved = false;
    const element = document.createElement('div');
    element.className = 'modal fade';
    element.tabIndex = -1;
    element.setAttribute('aria-hidden', 'true');
    element.innerHTML = `
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div class="modal-header">
            <h2 class="modal-title">${title}</h2>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
          </div>
          <div class="modal-body">
            <p class="mb-0 text-muted-soft">${escapeHtml(message)}</p>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
            <button type="button" class="btn ${danger ? 'btn-danger' : 'btn-brand'}" data-confirm>${confirmLabel}</button>
          </div>
        </div>
      </div>
    `;

    document.body.appendChild(element);
    const modal = new Modal(element);
    element.querySelector('[data-confirm]').addEventListener('click', () => {
      resolved = true;
      resolve(true);
      modal.hide();
    });
    element.addEventListener('hidden.bs.modal', () => {
      element.remove();
      if (!resolved) {
        resolve(false);
      }
    });
    modal.show();
  });
}
