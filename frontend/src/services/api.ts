import axios, { AxiosError } from "axios";
import { config } from "../config/env";
import type { ApiErrorBody } from "../types/api";

// The JWT is kept in sessionStorage: it survives a page refresh and is cleared when the tab closes.
const TOKEN_KEY = "memconnect.token";

function readToken(): string | null {
  try {
    return sessionStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}

let accessToken: string | null = readToken();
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
  try {
    if (token) sessionStorage.setItem(TOKEN_KEY, token);
    else sessionStorage.removeItem(TOKEN_KEY);
  } catch {
    // Storage can be unavailable (private mode); the token then lives in memory only.
  }
  listeners.forEach((listener) => listener());
}
export function clearAccessToken() {
  setAccessToken(null);
}

// An empty base URL means "same origin" (the Vite dev proxy forwards /api to the backend).
// 70 s timeout: the free Render backend sleeps when idle and needs about a minute to wake up.
export const api = axios.create({ baseURL: config.apiBaseUrl, timeout: 70000 });
api.interceptors.request.use((request) => {
  if (config.mode !== "api") {
    throw new Error("Spring Boot API is not configured.");
  }
  if (accessToken) request.headers.Authorization = `Bearer ${accessToken}`;
  return request;
});
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && accessToken) clearAccessToken();
    return Promise.reject(error);
  },
);

/** The backend's error body, if the request reached the server. */
export function apiErrorBody(error: unknown): ApiErrorBody | undefined {
  if (error instanceof AxiosError && error.response?.data && typeof error.response.data === "object") {
    return error.response.data as ApiErrorBody;
  }
  return undefined;
}

/** A message to show the user for any failed request. */
export function errorMessage(error: unknown, fallback = "Something went wrong. Please try again."): string {
  const body = apiErrorBody(error);
  if (body?.message && body.status < 500) return body.message;
  if (error instanceof AxiosError && !error.response) {
    return "The server can't be reached. It may be starting up; please try again in a minute.";
  }
  return fallback;
}
