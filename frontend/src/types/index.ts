export interface DashboardSummary {
  totalCampaigns: number;
  activeCampaigns: number;
  pausedCampaigns: number;
  totalSpendToday: number;
  totalRevenueToday: number;
  totalImpressionsToday: number;
  totalClicksToday: number;
  totalConversionsToday: number;
  averageCtr: number;
  averageRoas: number;
  openIssues: number;
  criticalIssues: number;
  spendByChannel: { channel: string; spend: number }[];
  last7DaysTrend: {
    date: string;
    cost: number;
    revenue: number;
    clicks: number;
    conversions: number;
    impressions: number;
  }[];
  statusDistribution: Record<string, number>;
}

export type CampaignStatus = 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'DRAFT';
export type IssueType =
  | 'BUDGET_OVERSPEND'
  | 'CTR_DROP'
  | 'CPC_SPIKE'
  | 'NO_IMPRESSIONS'
  | 'CONVERSION_DROP'
  | 'PACING_FAST';
export type IssueSeverity = 'CRITICAL' | 'WARNING' | 'INFO';
export type IssueStatusType = 'OPEN' | 'ACKNOWLEDGED' | 'RESOLVED' | 'IGNORED';

export interface Campaign {
  id: number;
  name: string;
  brandName: string;
  channelName: string;
  status: CampaignStatus;
  managerName: string;
  dailyBudget: number;
  totalBudget: number;
  startDate: string;
  endDate: string;
  todayImpressions: number;
  todayClicks: number;
  todayCost: number;
  todayConversions: number;
  todayRevenue: number;
  todayCtr: number;
  todayCpc: number;
  todayRoas: number;
  budgetBurnRate: number;
  openIssueCount: number;
  hasAnomaly: boolean;
}

export interface CampaignDetail {
  id: number;
  name: string;
  brandName: string;
  channelName: string;
  status: CampaignStatus;
  managerName: string;
  objective: string;
  dailyBudget: number;
  totalBudget: number;
  startDate: string;
  endDate: string;
  targetCtr: number;
  targetRoas: number;
  totalImpressions: number;
  totalClicks: number;
  totalCost: number;
  totalConversions: number;
  totalRevenue: number;
  avgCtr: number;
  avgCpc: number;
  avgRoas: number;
}

export interface DailyMetric {
  id: number;
  date: string;
  impressions: number;
  clicks: number;
  cost: number;
  conversions: number;
  revenue: number;
  ctr: number;
  cpc: number;
  cpa: number;
  roas: number;
}

export interface Issue {
  id: number;
  campaignId: number;
  campaignName: string;
  type: IssueType;
  severity: IssueSeverity;
  status: IssueStatusType;
  title: string;
  description: string;
  detectedAt: string;
  resolvedAt: string | null;
}

export interface Memo {
  id: number;
  campaignId: number;
  authorName: string;
  content: string;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Brand {
  id: number;
  name: string;
}

export interface Channel {
  id: number;
  name: string;
}

export interface User {
  id: number;
  name: string;
  email: string;
  role: string;
}
