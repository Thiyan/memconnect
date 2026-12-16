// Vite exposes VITE_* values to the browser. Never put secrets in these files.
export const config = {
  apiBaseUrl: (import.meta.env.VITE_API_BASE_URL ?? "").replace(/\/$/, ""),
  mode: import.meta.env.VITE_APP_MODE === "api" ? "api" : "demo",
} as const;
