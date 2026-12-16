import axios from "axios";
import { config } from "../config/env";

// Keep JWTs in memory rather than persistent browser storage.
// The backend team must define token refresh, response shape and authorization.
let accessToken: string | null = null;
const listeners = new Set<() => void>();
export function hasAccessToken() {
  return Boolean(accessToken);
}
export function subscribeToSession(listener: () => void) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}
export function setAccessToken(token: string | null) {
  accessToken = token;
  listeners.forEach((listener) => listener());
}
export function clearAccessToken() {
  setAccessToken(null);
}

export const api = axios.create({ baseURL: config.apiBaseUrl, timeout: 15000 });
api.interceptors.request.use((request) => {
  if (config.mode !== "api" || !config.apiBaseUrl) {
    throw new Error("Spring Boot API is not configured.");
  }
  if (accessToken) request.headers.Authorization = `Bearer ${accessToken}`;
  return request;
});
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) clearAccessToken();
    return Promise.reject(error);
  },
);
