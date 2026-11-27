const moneyFormatter = new Intl.NumberFormat('es-MX', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2
});

const quantityFormatter = new Intl.NumberFormat('es-MX', {
  minimumFractionDigits: 0,
  maximumFractionDigits: 3
});

const dateFormatter = new Intl.DateTimeFormat('es-MX', {
  dateStyle: 'medium',
  timeStyle: 'short'
});

export function escapeHtml(value) {
  return String(value ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#039;');
}

export function formatMoney(value) {
  const number = Number(value);
  if (!Number.isFinite(number)) {
    return '—';
  }
  return `$${moneyFormatter.format(number)}`;
}

export function formatQuantity(value) {
  const number = Number(value);
  if (!Number.isFinite(number)) {
    return '—';
  }
  return quantityFormatter.format(number);
}

export function formatDate(value) {
  if (!value) {
    return '—';
  }
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return '—';
  }
  return dateFormatter.format(date);
}

export function shortId(value) {
  const text = String(value ?? '');
  if (!text) {
    return '—';
  }
  return text.length > 10 ? `${text.slice(0, 8)}…` : text;
}

export function initials(name) {
  const parts = String(name ?? '')
    .trim()
    .split(/\s+/)
    .filter(Boolean);
  if (parts.length === 0) {
    return 'BG';
  }
  return parts
    .slice(0, 2)
    .map((part) => part[0])
    .join('')
    .toUpperCase();
}

export function formatRole(role) {
  if (role === 'ADMIN') {
    return 'Administrador';
  }
  if (role === 'OPERATOR') {
    return 'Operador';
  }
  return role || 'Usuario';
}

export function getStockStatus(product) {
  if (!product) {
    return 'off';
  }
  const actual = Number(product.stockActual ?? 0);
  const minimo = Number(product.stockMinimo ?? 0);
  if (actual <= 0) {
    return 'out';
  }
  if (actual <= minimo) {
    return 'low';
  }
  return 'ok';
}

export function stockBadge(product) {
  const status = getStockStatus(product);
  if (status === 'out') {
    return '<span class="status-pill out"><i class="bi bi-x-circle"></i> Agotado</span>';
  }
  if (status === 'low') {
    return '<span class="status-pill low"><i class="bi bi-exclamation-triangle"></i> Stock bajo</span>';
  }
  return '<span class="status-pill ok"><i class="bi bi-check-circle"></i> Disponible</span>';
}

export function tipoPill(tipo) {
  const value = String(tipo ?? '').toUpperCase();
  const className = value.toLowerCase();
  const icon =
    value === 'ENTRADA'
      ? 'bi-arrow-down-circle'
      : value === 'SALIDA'
        ? 'bi-arrow-up-circle'
        : 'bi-sliders';
  return `<span class="type-pill ${escapeHtml(className)}"><i class="bi ${icon}"></i> ${escapeHtml(value || '—')}</span>`;
}

export function mergeById(...collections) {
  const map = new Map();
  for (const collection of collections) {
    for (const item of collection ?? []) {
      if (item?.id) {
        map.set(item.id, item);
      }
    }
  }
  return [...map.values()];
}

export function debounce(callback, wait = 250) {
  let timer;
  return (...args) => {
    window.clearTimeout(timer);
    timer = window.setTimeout(() => callback(...args), wait);
  };
}
