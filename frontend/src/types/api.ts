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

// ---------- Community Forum ----------

export interface Author {
  id: number;
  name: string;
  initial: string;
}

export interface ForumCategory {
  id: number;
  name: string;
  slug: string | null;
  color: string | null;
  postCount: number;
}

export interface CategorySummary {
  id: number;
  name: string;
  color: string | null;
}

export interface ForumComment {
  id: number;
  postId: number;
  author: Author;
  body: string;
  createdAt: string;
  canDelete: boolean;
}

export interface PostSummary {
  id: number;
  title: string;
  body: string;
  category: CategorySummary | null;
  author: Author;
  attachmentUrl: string | null;
  replyCount: number;
  createdAt: string;
  updatedAt: string;
  canEdit: boolean;
  canDelete: boolean;
}

export interface PostDetail extends Omit<PostSummary, "replyCount"> {
  comments: ForumComment[];
}

// ---------- Volunteering: dashboard, support requests, tasks, events, hours ----------

export interface UserSummary {
  id: number;
  name: string;
  initial: string;
}

export interface VolunteerDashboard {
  verifiedHours: number;
  pendingHours: number;
  activeTasks: number;
  upcomingEvents: number;
  acceptedUpcomingEvents: number;
  openSupportRequests: number;
  badgesEarned: number;
}

export type SupportRequestStatus = "OPEN" | "ASSIGNED" | "COMPLETED" | "CANCELLED";
export type TaskStatus = "PENDING" | "UPCOMING" | "COMPLETED";

export interface SupportRequest {
  id: number;
  title: string;
  description: string | null;
  neededAt: string | null;
  location: string | null;
  status: SupportRequestStatus;
  taskStatus: TaskStatus | null;
  requester: UserSummary;
  volunteer: UserSummary | null;
  createdAt: string;
  canEdit: boolean;
  canAccept: boolean;
  canComplete: boolean;
}

export type EventStatus = "UPCOMING" | "COMPLETED" | "CANCELLED";

export interface EventItem {
  id: number;
  title: string;
  details: string;
  startsAt: string;
  location: string;
  contactInfo: string;
  attachmentUrl: string | null;
  volunteersNeeded: number;
  volunteersAccepted: number;
  spotsLeft: number | null;
  status: EventStatus;
  createdBy: UserSummary;
  acceptedByMe: boolean;
  canEdit: boolean;
}

export interface VolunteerHours {
  id: number;
  volunteer: UserSummary;
  sourceType: "EVENT" | "SUPPORT_REQUEST";
  sourceId: number;
  sourceTitle: string;
  hours: number;
  status: "PENDING" | "VERIFIED" | "REJECTED";
  verifiedAt: string | null;
  createdAt: string;
}

// ---------- MemBuddy and notifications ----------

export interface Person {
  id: number;
  firstName: string;
  initial: string;
  role: Role;
}

export interface MembuddyReply {
  id: number;
  responder: Person;
  content: string;
  createdAt: string;
}

export interface MembuddyMessage {
  id: number;
  content: string;
  status: "OPEN" | "DONE";
  author: Person;
  replies: MembuddyReply[];
  replyCount: number;
  createdAt: string;
  updatedAt: string;
  canEdit: boolean;
  canDelete: boolean;
  canMarkDone: boolean;
  canReply: boolean;
}

export interface MyMessages {
  count: number;
  messages: MembuddyMessage[];
  crisisContacts: EmergencyContact[];
}

export interface SentMessage {
  message: MembuddyMessage;
  crisisContacts: EmergencyContact[];
}

export interface AppNotification {
  id: number;
  type: string;
  title: string;
  link: string | null;
  read: boolean;
  readAt: string | null;
  createdAt: string;
}

// ---------- Fundraising Hub ----------

export type CampaignStatus = "PENDING" | "APPROVED" | "REJECTED";

export interface Campaign {
  id: number;
  title: string;
  description: string;
  category: Category | null;
  goalAmount: number;
  raisedAmount: number;
  progressPercent: number;
  linkUrl: string | null;
  status: CampaignStatus;
  requesterName: string;
  /** Only for the requester and admins. */
  email: string | null;
  createdAt: string;
  reviewedAt: string | null;
  canEdit: boolean;
}
