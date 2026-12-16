import axios from "axios";
import { config } from "../config/env";

// Keep JWTs in memory rather than persistent browser storage.
// The backend team must define token refresh, response shape and authorization.
let accessToken: string | null = null;
export function setAccessToken(token: string | null) {
  accessToken = token;
}
export function clearAccessToken() {
  accessToken = null;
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
