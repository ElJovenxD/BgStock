import { Capacitor } from '@capacitor/core';

const TOKEN_KEY = 'bgstock.jwt';
const storage = Capacitor.isNativePlatform()
  ? window.localStorage
  : window.sessionStorage;

export function getToken() {
  return storage.getItem(TOKEN_KEY);
}

export function setToken(token) {
  if (token) {
    storage.setItem(TOKEN_KEY, token);
  }
}

export function clearToken() {
  storage.removeItem(TOKEN_KEY);
}
