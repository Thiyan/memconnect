import { endpoints } from "../config/endpoints";
import { api } from "./api";
import type { Campaign, CampaignStatus, Category, Page } from "../types/api";

export async function getFundraisingCategories() {
  return (await api.get<Category[]>(endpoints.categories, { params: { type: "FUNDRAISING" } })).data;
}

/** Approved campaigns (public), newest first. */
export async function getCampaigns(params: { q?: string; categoryId?: number; size?: number }) {
  const res = await api.get<Page<Campaign>>(endpoints.fundraising.campaigns, {
    params: { q: params.q || undefined, categoryId: params.categoryId, size: params.size ?? 20 },
  });
  return res.data;
}

export interface CampaignInput {
  title: string;
  requesterName: string;
  email: string;
  categoryId?: number;
  goalAmount: string;
  description: string;
  linkUrl?: string;
}

export async function requestFund(input: CampaignInput) {
  return (await api.post<Campaign>(endpoints.fundraising.campaigns, input)).data;
}

// ---------- admin: Fundraising Approvals ----------

export async function getCampaignsForReview(status: CampaignStatus) {
  return (
    await api.get<Page<Campaign>>(endpoints.fundraising.review, { params: { status, size: 50 } })
  ).data;
}

export async function reviewCampaign(id: number, decision: "approve" | "reject", note?: string) {
  const body = note ? { note } : undefined;
  return (await api.post<Campaign>(`${endpoints.fundraising.campaign(id)}/${decision}`, body)).data;
}

export async function updateRaisedAmount(id: number, raisedAmount: number) {
  return (
    await api.put<Campaign>(`${endpoints.fundraising.campaign(id)}/raised-amount`, { raisedAmount })
  ).data;
}
