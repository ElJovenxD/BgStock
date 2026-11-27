import { api } from '../api/endpoints.js';
import { clearToken, getToken, setToken } from './session.js';

let currentUser = null;

export async function login(correo, contrasena) {
  const response = await api.auth.login({ correo, contrasena });
  setToken(response.token);
  currentUser = response.usuario;
  return currentUser;
}

export async function restoreSession() {
  if (!getToken()) {
    return null;
  }
  try {
    currentUser = await api.auth.me();
    return currentUser;
  } catch (error) {
    if (error.status === 401) {
      logout();
      return null;
    }
    throw error;
  }
}

export function logout() {
  clearToken();
  currentUser = null;
}

export function getCurrentUser() {
  return currentUser;
}

export function isAuthenticated() {
  return Boolean(getToken() && currentUser);
}

export function isAdmin() {
  return currentUser?.rol === 'ADMIN';
}
