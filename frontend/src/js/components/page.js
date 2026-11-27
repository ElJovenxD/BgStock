import { escapeHtml } from '../utils/format.js';

export function pageHeader({ title, subtitle = '', actions = '' }) {
  return `
    <div class="page-header">
      <div>
        <h2>${escapeHtml(title)}</h2>
        ${subtitle ? `<p>${escapeHtml(subtitle)}</p>` : ''}
      </div>
      ${actions ? `<div class="page-actions">${actions}</div>` : ''}
    </div>
  `;
}

export function loadingBlock(message = 'Cargando información...') {
  return `
    <div class="page-loading">
      <div class="text-center">
        <div class="spinner-border mb-3" role="status" aria-hidden="true"></div>
        <div class="small">${escapeHtml(message)}</div>
      </div>
    </div>
  `;
}

export function errorBlock(message) {
  return `
    <div class="section-card">
      <div class="empty-state">
        <i class="bi bi-cloud-slash"></i>
        <strong>No se pudo cargar la información</strong>
        <span>${escapeHtml(message)}</span>
      </div>
    </div>
  `;
}

export function emptyState(icon, title, message = '') {
  return `
    <div class="empty-state">
      <i class="bi ${icon}"></i>
      <strong>${escapeHtml(title)}</strong>
      ${message ? `<span>${escapeHtml(message)}</span>` : ''}
    </div>
  `;
}
