export const formatKRW = (value?: number | null): string => {
  return '₩' + (value ?? 0).toLocaleString('ko-KR');
};

export const formatNumber = (value?: number | null): string => {
  return (value ?? 0).toLocaleString('ko-KR');
};

export const formatPercent = (value?: number | null): string => {
  return (value ?? 0).toFixed(2) + '%';
};

export const formatRoas = (value?: number | null): string => {
  return (value ?? 0).toFixed(2);
};

export const issueTypeLabel: Record<string, string> = {
  BUDGET_OVERSPEND: '예산 초과',
  CTR_DROP: 'CTR 하락',
  CPC_SPIKE: 'CPC 급등',
  NO_IMPRESSIONS: '노출 없음',
  CONVERSION_DROP: '전환 하락',
  PACING_FAST: '빠른 소진',
};
