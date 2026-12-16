import { endpoints } from "../config/endpoints";
import { api } from "./api";
import type { ForumCategory, ForumComment, Page, PostDetail, PostSummary } from "../types/api";

export interface PostInput {
  title: string;
  body: string;
  categoryId?: number;
  attachmentUrl?: string;
}

export async function getForumCategories() {
  return (await api.get<ForumCategory[]>(endpoints.forum.categories)).data;
}

/** Recent discussions, newest first. */
export async function getPosts(params: { q?: string; categoryId?: number; size?: number }) {
  const res = await api.get<Page<PostSummary>>(endpoints.forum.posts, {
    params: { q: params.q || undefined, categoryId: params.categoryId, size: params.size ?? 20 },
  });
  return res.data;
}

export async function getPost(id: number) {
  return (await api.get<PostDetail>(endpoints.forum.post(id))).data;
}

export async function createPost(input: PostInput) {
  return (await api.post<PostDetail>(endpoints.forum.posts, input)).data;
}

export async function updatePost(id: number, input: PostInput) {
  return (await api.put<PostDetail>(endpoints.forum.post(id), input)).data;
}

export async function deletePost(id: number) {
  await api.delete(endpoints.forum.post(id));
}

export async function addComment(postId: number, body: string) {
  return (await api.post<ForumComment>(endpoints.forum.comments(postId), { body })).data;
}

export async function deleteComment(id: number) {
  await api.delete(endpoints.forum.comment(id));
}
