import client from './client';
import type { Issue, IssueStatusType, PageResponse } from '../types';

export interface IssueParams {
  page?: number;
  size?: number;
  status?: string;
  severity?: string;
  campaignId?: number;
}

export const fetchIssues = async (
  params: IssueParams = {}
): Promise<PageResponse<Issue>> => {
  const { data } = await client.get<PageResponse<Issue>>('/issues', { params });
  return data;
};

export const updateIssueStatus = async (
  id: number,
  status: IssueStatusType
): Promise<Issue> => {
  const { data } = await client.patch<Issue>(`/issues/${id}/status`, { status });
  return data;
};
