// Spring Boot API paths. All are relative to VITE_API_BASE_URL.
export const endpoints = {
  auth: {
    register: "/api/v1/auth/register",
    login: "/api/v1/auth/login",
    me: "/api/v1/auth/me",
    forgotPassword: "/api/v1/auth/forgot-password",
    resetPassword: "/api/v1/auth/reset-password",
  },
  articles: "/api/v1/articles",
  article: (id: number) => `/api/v1/articles/${id}`,
  resources: "/api/v1/resources",
  resource: (id: number) => `/api/v1/resources/${id}`,
  resourceCategories: "/api/v1/resources/categories",
  emergencyContacts: "/api/v1/emergency-contacts",
  volunteer: {
    dashboard: "/api/v1/volunteer/dashboard",
    tasks: "/api/v1/volunteer/tasks",
    hours: "/api/v1/volunteer/hours",
  },
  supportRequests: "/api/v1/support-requests",
  supportRequest: (id: number) => `/api/v1/support-requests/${id}`,
  events: "/api/v1/events",
  event: (id: number) => `/api/v1/events/${id}`,
  eventVolunteers: (id: number) => `/api/v1/events/${id}/volunteers`,
  forum: {
    categories: "/api/v1/forum/categories",
    posts: "/api/v1/forum/posts",
    post: (id: number) => `/api/v1/forum/posts/${id}`,
    comments: (postId: number) => `/api/v1/forum/posts/${postId}/comments`,
    comment: (id: number) => `/api/v1/forum/comments/${id}`,
  },
} as const;
