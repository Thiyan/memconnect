import { endpoints } from "../config/endpoints";
import { api } from "./api";
import type {
  EventItem,
  Page,
  SupportRequest,
  VolunteerDashboard,
  VolunteerHours,
} from "../types/api";

export async function getDashboard() {
  return (await api.get<VolunteerDashboard>(endpoints.volunteer.dashboard)).data;
}

/** "Shared Support Requests": open requests, soonest first. */
export async function getOpenRequests(size = 3) {
  return (await api.get<Page<SupportRequest>>(endpoints.supportRequests, { params: { size } })).data;
}

/** "Local Volunteer Tasks": requests I accepted. */
export async function getMyTasks(size = 3) {
  return (await api.get<Page<SupportRequest>>(endpoints.volunteer.tasks, { params: { size } })).data;
}

export async function acceptRequest(id: number) {
  return (await api.post<SupportRequest>(`${endpoints.supportRequest(id)}/accept`)).data;
}

export async function releaseRequest(id: number) {
  return (await api.post<SupportRequest>(`${endpoints.supportRequest(id)}/release`)).data;
}

export async function completeRequest(id: number) {
  return (await api.post<SupportRequest>(`${endpoints.supportRequest(id)}/complete`)).data;
}

export async function logHours(input: { eventId?: number; supportRequestId?: number; hours: number }) {
  return (await api.post<VolunteerHours>(endpoints.volunteer.hours, input)).data;
}

/** Upcoming events, soonest first. */
export async function getUpcomingEvents(size = 2) {
  return (
    await api.get<Page<EventItem>>(endpoints.events, { params: { scope: "upcoming", size } })
  ).data;
}

export async function acceptEvent(id: number) {
  return (await api.post<EventItem>(endpoints.eventVolunteers(id))).data;
}

export async function withdrawFromEvent(id: number) {
  return (await api.delete<EventItem>(`${endpoints.eventVolunteers(id)}/me`)).data;
}

export interface EventInput {
  title: string;
  details: string;
  startsAt: string;
  location: string;
  contactInfo: string;
  attachmentUrl?: string;
  volunteersNeeded?: number;
}

export async function createEvent(input: EventInput) {
  return (await api.post<EventItem>(endpoints.events, input)).data;
}
