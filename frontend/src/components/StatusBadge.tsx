import React from 'react';
import { Tag } from 'antd';
import type { CampaignStatus, IssueSeverity, IssueStatusType } from '../types';

const campaignStatusConfig: Record<CampaignStatus, { color: string; label: string }> = {
  ACTIVE: { color: 'green', label: '활성' },
  PAUSED: { color: 'orange', label: '일시중지' },
  COMPLETED: { color: 'blue', label: '완료' },
  DRAFT: { color: 'default', label: '초안' },
};

const severityConfig: Record<IssueSeverity, { color: string; label: string }> = {
  CRITICAL: { color: 'red', label: '심각' },
  WARNING: { color: 'orange', label: '경고' },
  INFO: { color: 'blue', label: '정보' },
};

const issueStatusConfig: Record<IssueStatusType, { color: string; label: string }> = {
  OPEN: { color: 'red', label: '미처리' },
  ACKNOWLEDGED: { color: 'orange', label: '확인됨' },
  RESOLVED: { color: 'green', label: '해결됨' },
  IGNORED: { color: 'default', label: '무시' },
};

export const CampaignStatusBadge: React.FC<{ status: CampaignStatus }> = ({ status }) => {
  const config = campaignStatusConfig[status];
  return <Tag color={config.color}>{config.label}</Tag>;
};

export const SeverityBadge: React.FC<{ severity: IssueSeverity }> = ({ severity }) => {
  const config = severityConfig[severity];
  return <Tag color={config.color}>{config.label}</Tag>;
};

export const IssueStatusBadge: React.FC<{ status: IssueStatusType }> = ({ status }) => {
  const config = issueStatusConfig[status];
  return <Tag color={config.color}>{config.label}</Tag>;
};
