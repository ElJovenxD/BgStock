import { request } from './client.js';

export const api = {
  auth: {
    login: (data) =>
      request('/auth/login', {
        method: 'POST',
        body: data,
        auth: false
      }),
    me: () => request('/auth/me')
  },

  dashboard: () => request('/dashboard'),

  categorias: {
    listar: () => request('/categorias'),
    obtener: (id) => request(`/categorias/${encodeURIComponent(id)}`),
    crear: (data) => request('/categorias', { method: 'POST', body: data }),
    actualizar: (id, data) =>
      request(`/categorias/${encodeURIComponent(id)}`, {
        method: 'PUT',
        body: data
      }),
    desactivar: (id) =>
      request(`/categorias/${encodeURIComponent(id)}`, { method: 'DELETE' })
  },

  proveedores: {
    listar: () => request('/proveedores'),
    obtener: (id) => request(`/proveedores/${encodeURIComponent(id)}`),
    crear: (data) => request('/proveedores', { method: 'POST', body: data }),
    actualizar: (id, data) =>
      request(`/proveedores/${encodeURIComponent(id)}`, {
        method: 'PUT',
        body: data
      }),
    desactivar: (id) =>
      request(`/proveedores/${encodeURIComponent(id)}`, { method: 'DELETE' })
  },

  productos: {
    listar: () => request('/productos'),
    obtener: (id) => request(`/productos/${encodeURIComponent(id)}`),
    buscarPorNombre: (nombre) =>
      request(`/productos/buscar?nombre=${encodeURIComponent(nombre)}`),
    buscarPorSku: (sku) =>
      request(`/productos/sku/${encodeURIComponent(sku)}`),
    crear: (data) => request('/productos', { method: 'POST', body: data }),
    actualizar: (id, data) =>
      request(`/productos/${encodeURIComponent(id)}`, {
        method: 'PUT',
        body: data
      }),
    desactivar: (id) =>
      request(`/productos/${encodeURIComponent(id)}`, { method: 'DELETE' })
  },

  movimientos: {
    listar: () => request('/movimientos'),
    registrar: (data) =>
      request('/movimientos', { method: 'POST', body: data })
  },

  usuarios: {
    listar: () => request('/usuarios'),
    crear: (data) => request('/usuarios', { method: 'POST', body: data }),
    desactivar: (id) =>
      request(`/usuarios/${encodeURIComponent(id)}`, { method: 'DELETE' })
  }
};
