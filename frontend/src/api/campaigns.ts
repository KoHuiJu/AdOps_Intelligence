import client from './client';
import type { Campaign, CampaignDetail, DailyMetric, Memo, PageResponse } from '../types';

export interface CampaignParams {
  page?: number;
  size?: number;
  search?: string;
  status?: string;
  sort?: string;
}

export const fetchCampaigns = async (
  params: CampaignParams = {}
): Promise<PageResponse<Campaign>> => {
  const { data } = await client.get<PageResponse<Campaign>>('/campaigns', { params });
  return data;
};

export const fetchCampaign = async (id: number): Promise<CampaignDetail> => {
  const { data } = await client.get<CampaignDetail>(`/campaigns/${id}`);
  return data;
};

export const fetchCampaignMetrics = async (
  id: number,
  start?: string,
  end?: string
): Promise<DailyMetric[]> => {
  const params: Record<string, string> = {};
  if (start) params.start = start;
  if (end) params.end = end;
  const { data } = await client.get<DailyMetric[]>(`/campaigns/${id}/metrics`, { params });
  return data;
};

export const fetchCampaignMemos = async (id: number): Promise<Memo[]> => {
  const { data } = await client.get<Memo[]>(`/campaigns/${id}/memos`);
  return data;
};

export const createMemo = async (
  id: number,
  content: string,
  authorId: number
): Promise<Memo> => {
  const { data } = await client.post<Memo>(`/campaigns/${id}/memos`, { content, authorId });
  return data;
};
