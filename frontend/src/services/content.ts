import { endpoints } from "../config/endpoints";
import { api } from "./api";
import type {
  ArticleDetail,
  ArticleSummary,
  EmergencyContact,
  Page,
  Resource,
  ResourceCategories,
} from "../types/api";

/** Knowledge Base topics in reading order. */
export async function getArticles(params: { q?: string; page?: number; size?: number }) {
  const res = await api.get<Page<ArticleSummary>>(endpoints.articles, {
    params: { q: params.q || undefined, page: params.page ?? 0, size: params.size ?? 5 },
  });
  return res.data;
}

export async function getArticle(id: number) {
  return (await api.get<ArticleDetail>(endpoints.article(id))).data;
}

/** Resource Directory search. sort: "relevance" | "name". */
export async function getResources(params: {
  q?: string;
  categoryId?: number;
  sort?: "relevance" | "name";
  size?: number;
}) {
  const res = await api.get<Page<Resource>>(endpoints.resources, {
    params: {
      q: params.q || undefined,
      categoryId: params.categoryId,
      sort: params.sort ?? "relevance",
      size: params.size ?? 50,
    },
  });
  return res.data;
}

export async function getResourceCategories() {
  return (await api.get<ResourceCategories>(endpoints.resourceCategories)).data;
}

export async function getEmergencyContacts() {
  return (await api.get<EmergencyContact[]>(endpoints.emergencyContacts)).data;
}
