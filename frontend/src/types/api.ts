// Types matching the Spring Boot API (see /swagger-ui.html and backend/README.md).

/** Paged list response used by all list endpoints. */
export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

/** Error body for every 4xx/5xx response. fieldErrors is set for validation errors (400). */
export interface ApiErrorBody {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}

export type Role = "CAREGIVER" | "VOLUNTEER" | "SPECIALIST" | "PATIENT" | "ADMIN";

export interface User {
  id: number;
  email: string;
  fullName: string;
  phone: string | null;
  role: Role;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  tokenType: "Bearer";
  expiresAt: string;
  user: User;
}

export interface MessageResponse {
  message: string;
}
