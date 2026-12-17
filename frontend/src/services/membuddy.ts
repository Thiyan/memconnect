import { endpoints } from "../config/endpoints";
import { api } from "./api";
import type {
  AppNotification,
  MembuddyMessage,
  MembuddyReply,
  MyMessages,
  Page,
  SentMessage,
} from "../types/api";

// ---------- MemBuddy: person sharing ----------

export async function getMyMessages() {
  return (await api.get<MyMessages>(endpoints.membuddy.mine)).data;
}

export async function sendMessage(content: string) {
  return (await api.post<SentMessage>(endpoints.membuddy.messages, { content })).data;
}

export async function editMessage(id: number, content: string) {
  return (await api.put<MembuddyMessage>(endpoints.membuddy.message(id), { content })).data;
}

export async function deleteMessage(id: number) {
  await api.delete(endpoints.membuddy.message(id));
}

export async function setMessageDone(id: number, done: boolean) {
  const action = done ? "done" : "reopen";
  return (await api.post<MembuddyMessage>(`${endpoints.membuddy.message(id)}/${action}`)).data;
}

// ---------- MemBuddy: helpers (volunteers, specialists, admins) ----------

export async function getOpenRequests() {
  return (await api.get<MembuddyMessage[]>(endpoints.membuddy.requests)).data;
}

/** Conversations the helper took part in, open or done. */
export async function getMyConversations() {
  return (await api.get<MembuddyMessage[]>(endpoints.membuddy.conversations)).data;
}

/** The author or a helper adds to the conversation. */
export async function replyToMessage(id: number, content: string) {
  return (await api.post<MembuddyReply>(`${endpoints.membuddy.message(id)}/replies`, { content })).data;
}

// ---------- Notifications ----------

export async function getNotifications(size = 30) {
  return (await api.get<Page<AppNotification>>(endpoints.notifications.list, { params: { size } })).data;
}

export async function getUnreadCount() {
  return (await api.get<{ unread: number }>(endpoints.notifications.unreadCount)).data.unread;
}

export async function markNotificationRead(id: number) {
  return (await api.post<AppNotification>(endpoints.notifications.read(id))).data;
}

export async function markAllNotificationsRead() {
  await api.post(endpoints.notifications.readAll);
}
