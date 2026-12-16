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

// ---------- Content: categories, Knowledge Base, Resource Directory, Emergency ----------

export type CategoryType = "KNOWLEDGE" | "RESOURCE" | "FORUM" | "FUNDRAISING";

export interface Category {
  id: number;
  type: CategoryType;
  name: string;
  slug: string | null;
  description: string | null;
  icon: string | null;
  color: string | null;
  sortOrder: number;
}

export interface ArticleSummary {
  id: number;
  title: string;
  summary: string | null;
  icon: string | null;
  category: Category | null;
}

export interface ArticleDetail extends ArticleSummary {
  body: string;
  source: string | null;
  sortOrder: number;
  createdAt: string;
  updatedAt: string;
}

export type EmergencyLevel = "URGENT" | "SUPPORT";

export interface Resource {
  id: number;
  name: string;
  category: Category | null;
  description: string | null;
  address: string | null;
  postalCode: string | null;
  city: string | null;
  phone: string | null;
  email: string | null;
  website: string | null;
  openingHours: string | null;
  emergencyNumber: boolean;
  emergencyLevel: EmergencyLevel | null;
  sortOrder: number;
}

export interface ResourceCategoryCount {
  id: number;
  name: string;
  slug: string | null;
  icon: string | null;
  color: string | null;
  count: number;
}

export interface ResourceCategories {
  total: number;
  categories: ResourceCategoryCount[];
}

export interface EmergencyContact {
  resourceId: number;
  number: string;
  title: string;
  description: string | null;
  level: EmergencyLevel;
}
