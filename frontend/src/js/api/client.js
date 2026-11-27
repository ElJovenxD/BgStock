import { clearToken, getToken } from '../auth/session.js';

const rawBaseUrl = import.meta.env.VITE_API_URL ?? '';
const API_BASE_URL = rawBaseUrl.trim().replace(/\/+$/, '');

const DEFAULT_MESSAGES = {
  400: 'Los datos enviados no son válidos.',
  401: 'Tu sesión expiró o no tienes autorización.',
  403: 'No tienes permisos para realizar esta operación.',
  404: 'El recurso solicitado no existe.',
  409: 'La operación entra en conflicto con los datos actuales.',
  500: 'Ocurrió un error interno en el servidor.'
};

export class ApiError extends Error {
  constructor(message, status = 0, payload = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.payload = payload;
  }
}

async function parseResponse(response) {
  const text = await response.text();
  if (!text) {
    return null;
  }
  try {
    return JSON.parse(text);
  } catch {
    return { message: text };
  }
}

export async function request(path, options = {}) {
  const {
    method = 'GET',
    body,
    auth = true,
    headers = {},
    signal
  } = options;

  if (!API_BASE_URL) {
    throw new ApiError(
      'Falta configurar VITE_API_URL para conectar con la API de BGStock.',
      0
    );
  }

  const requestHeaders = {
    Accept: 'application/json',
    ...headers
  };

  const token = getToken();
  if (auth && token) {
    requestHeaders.Authorization = `Bearer ${token}`;
  }

  const config = {
    method,
    headers: requestHeaders,
    signal
  };

  if (body !== undefined) {
    requestHeaders['Content-Type'] = 'application/json';
    config.body = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, config);
  } catch (error) {
    if (error.name === 'AbortError') {
      throw error;
    }
    throw new ApiError(
      'No se pudo conectar con el servidor. Verifica tu conexión e intenta de nuevo.',
      0
    );
  }

  const payload = await parseResponse(response);

  if (!response.ok) {
    if (response.status === 401 && auth) {
      clearToken();
      window.dispatchEvent(new CustomEvent('bgstock:unauthorized'));
    }
    const message =
      payload?.message ||
      DEFAULT_MESSAGES[response.status] ||
      'No se pudo completar la solicitud.';
    throw new ApiError(message, response.status, payload);
  }

  return payload;
}
