import React, { useCallback, useEffect, useState } from 'react';
import {
  Row,
  Col,
  Spin,
  Tabs,
  Card,
  Descriptions,
  Table,
  Select,
  Button,
  Input,
  List,
  Typography,
  message,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import {
  ComposedChart,
  Area,
  Bar,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  LineChart,
} from 'recharts';
import { useParams } from 'react-router-dom';
import dayjs from 'dayjs';
import {
  fetchCampaign,
  fetchCampaignMetrics,
  fetchCampaignMemos,
  createMemo,
} from '../api/campaigns';
import { fetchIssues, updateIssueStatus } from '../api/issues';
import type {
  CampaignDetail as CampaignDetailType,
  DailyMetric,
  Issue,
  Memo,
  IssueStatusType,
} from '../types';
import StatCard from '../components/StatCard';
import { CampaignStatusBadge, SeverityBadge, IssueStatusBadge } from '../components/StatusBadge';
import { formatKRW, formatNumber, formatPercent, formatRoas, issueTypeLabel } from '../utils/format';

const { Title, Text } = Typography;
const { TextArea } = Input;

const CampaignDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const campaignId = Number(id);

  const [campaign, setCampaign] = useState<CampaignDetailType | null>(null);
  const [metrics, setMetrics] = useState<DailyMetric[]>([]);
  const [issues, setIssues] = useState<Issue[]>([]);
  const [memos, setMemos] = useState<Memo[]>([]);
  const [loading, setLoading] = useState(true);
  const [memoContent, setMemoContent] = useState('');
  const [memoLoading, setMemoLoading] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [c, m, issueRes, memoRes] = await Promise.all([
        fetchCampaign(campaignId),
        fetchCampaignMetrics(campaignId),
        fetchIssues({ campaignId, size: 100 }),
        fetchCampaignMemos(campaignId),
      ]);
      setCampaign(c);
      setMetrics(m);
      setIssues(issueRes.content);
      setMemos(memoRes);
    } finally {
      setLoading(false);
    }
  }, [campaignId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleIssueStatusChange = async (issueId: number, status: IssueStatusType) => {
    await updateIssueStatus(issueId, status);
    setIssues((prev) =>
      prev.map((i) => (i.id === issueId ? { ...i, status } : i))
    );
    message.success('이슈 상태가 변경되었습니다.');
  };

  const handleAddMemo = async () => {
    if (!memoContent.trim()) return;
    setMemoLoading(true);
    try {
      const newMemo = await createMemo(campaignId, memoContent, 1);
      setMemos((prev) => [newMemo, ...prev]);
      setMemoContent('');
      message.success('메모가 추가되었습니다.');
    } finally {
      setMemoLoading(false);
    }
  };

  if (loading || !campaign) {
    return (
      <div style={{ textAlign: 'center', paddingTop: 120 }}>
        <Spin size="large" />
      </div>
    );
  }

  const issueColumns: ColumnsType<Issue> = [
    {
      title: '심각도',
      dataIndex: 'severity',
      key: 'severity',
      width: 80,
      render: (s) => <SeverityBadge severity={s} />,
    },
    {
      title: '상태',
      dataIndex: 'status',
      key: 'status',
      width: 90,
      render: (s) => <IssueStatusBadge status={s} />,
    },
    {
      title: '유형',
      dataIndex: 'type',
      key: 'type',
      width: 100,
      render: (t: string) => issueTypeLabel[t] || t,
    },
    { title: '제목', dataIndex: 'title', key: 'title', ellipsis: true },
    { title: '설명', dataIndex: 'description', key: 'description', ellipsis: true },
    {
      title: '액션',
      key: 'action',
      width: 130,
      render: (_, record) => (
        <Select
          size="small"
          value={record.status}
          style={{ width: 110 }}
          onChange={(v) => handleIssueStatusChange(record.id, v)}
          options={[
            { value: 'OPEN', label: '미처리' },
            { value: 'ACKNOWLEDGED', label: '확인됨' },
            { value: 'RESOLVED', label: '해결됨' },
            { value: 'IGNORED', label: '무시' },
          ]}
        />
      ),
    },
  ];

  const tabItems = [
    {
      key: 'performance',
      label: '성과 분석',
      children: (
        <div>
          <Card title="일별 성과" style={{ marginBottom: 16 }}>
            <ResponsiveContainer width="100%" height={350}>
              <ComposedChart data={metrics}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis
                  dataKey="date"
                  tickFormatter={(v: string) => dayjs(v).format('MM/DD')}
                  fontSize={12}
                />
                <YAxis
                  yAxisId="left"
                  tickFormatter={(v: number) => `₩${(v / 10000).toFixed(0)}만`}
                  fontSize={12}
                />
                <YAxis yAxisId="right" orientation="right" fontSize={12} />
                <Tooltip
                  labelFormatter={(label) => dayjs(String(label)).format('YYYY-MM-DD')}
                  formatter={(value, name) => {
                    const v = Number(value);
                    if (name === '비용' || name === '매출') return formatKRW(v);
                    return formatNumber(v);
                  }}
                />
                <Legend />
                <Area
                  yAxisId="right"
                  type="monotone"
                  dataKey="impressions"
                  name="노출"
                  fill="#e6f7ff"
                  stroke="#1890ff"
                  fillOpacity={0.3}
                />
                <Bar yAxisId="left" dataKey="cost" name="비용" fill="#1890ff" barSize={16} />
                <Bar yAxisId="left" dataKey="revenue" name="매출" fill="#52c41a" barSize={16} />
              </ComposedChart>
            </ResponsiveContainer>
          </Card>
          <Card title="CTR / ROAS 추이">
            <ResponsiveContainer width="100%" height={280}>
              <LineChart data={metrics}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis
                  dataKey="date"
                  tickFormatter={(v: string) => dayjs(v).format('MM/DD')}
                  fontSize={12}
                />
                <YAxis yAxisId="left" fontSize={12} />
                <YAxis yAxisId="right" orientation="right" fontSize={12} />
                <Tooltip
                  labelFormatter={(label) => dayjs(String(label)).format('YYYY-MM-DD')}
                  formatter={(value, name) => {
                    const v = Number(value);
                    if (name === 'CTR') return formatPercent(v);
                    return formatRoas(v);
                  }}
                />
                <Legend />
                <Line
                  yAxisId="left"
                  type="monotone"
                  dataKey="ctr"
                  name="CTR"
                  stroke="#722ed1"
                  strokeWidth={2}
                  dot={{ r: 3 }}
                />
                <Line
                  yAxisId="right"
                  type="monotone"
                  dataKey="roas"
                  name="ROAS"
                  stroke="#13c2c2"
                  strokeWidth={2}
                  dot={{ r: 3 }}
                />
              </LineChart>
            </ResponsiveContainer>
          </Card>
        </div>
      ),
    },
    {
      key: 'issues',
      label: '이슈',
      children: (
        <Table
          dataSource={issues}
          columns={issueColumns}
          rowKey="id"
          size="middle"
          pagination={false}
        />
      ),
    },
    {
      key: 'memos',
      label: '운영 메모',
      children: (
        <div>
          <Card style={{ marginBottom: 16 }}>
            <TextArea
              rows={3}
              placeholder="운영 메모를 입력하세요..."
              value={memoContent}
              onChange={(e) => setMemoContent(e.target.value)}
              style={{ marginBottom: 8 }}
            />
            <Button type="primary" onClick={handleAddMemo} loading={memoLoading}>
              메모 추가
            </Button>
          </Card>
          <List
            dataSource={memos}
            renderItem={(memo) => (
              <List.Item key={memo.id}>
                <List.Item.Meta
                  title={
                    <span>
                      <Text strong>{memo.authorName}</Text>
                      <Text type="secondary" style={{ marginLeft: 12, fontSize: 12 }}>
                        {dayjs(memo.createdAt).format('YYYY-MM-DD HH:mm')}
                      </Text>
                    </span>
                  }
                  description={memo.content}
                />
              </List.Item>
            )}
            locale={{ emptyText: '메모가 없습니다.' }}
          />
        </div>
      ),
    },
    {
      key: 'info',
      label: '캠페인 정보',
      children: (
        <Card>
          <Descriptions bordered column={{ xs: 1, sm: 2 }}>
            <Descriptions.Item label="캠페인명">{campaign.name}</Descriptions.Item>
            <Descriptions.Item label="브랜드">{campaign.brandName}</Descriptions.Item>
            <Descriptions.Item label="매체">{campaign.channelName}</Descriptions.Item>
            <Descriptions.Item label="담당자">{campaign.managerName}</Descriptions.Item>
            <Descriptions.Item label="상태">
              <CampaignStatusBadge status={campaign.status} />
            </Descriptions.Item>
            <Descriptions.Item label="목적">{campaign.objective}</Descriptions.Item>
            <Descriptions.Item label="일 예산">{formatKRW(campaign.dailyBudget)}</Descriptions.Item>
            <Descriptions.Item label="총 예산">{formatKRW(campaign.totalBudget)}</Descriptions.Item>
            <Descriptions.Item label="시작일">{campaign.startDate}</Descriptions.Item>
            <Descriptions.Item label="종료일">{campaign.endDate}</Descriptions.Item>
            <Descriptions.Item label="목표 CTR">{formatPercent(campaign.targetCtr)}</Descriptions.Item>
            <Descriptions.Item label="목표 ROAS">{formatRoas(campaign.targetRoas)}</Descriptions.Item>
          </Descriptions>
        </Card>
      ),
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 20 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 4 }}>
          <Title level={4} style={{ margin: 0 }}>{campaign.name}</Title>
          <CampaignStatusBadge status={campaign.status} />
        </div>
        <Text type="secondary">
          {campaign.brandName} | {campaign.channelName} | 담당: {campaign.managerName}
        </Text>
      </div>

      <Row gutter={[12, 12]} style={{ marginBottom: 20 }}>
        <Col xs={12} sm={8} md={4}>
          <StatCard label="총 노출" value={formatNumber(campaign.totalImpressions)} />
        </Col>
        <Col xs={12} sm={8} md={4}>
          <StatCard label="총 클릭" value={formatNumber(campaign.totalClicks)} />
        </Col>
        <Col xs={12} sm={8} md={4}>
          <StatCard label="총 비용" value={formatKRW(campaign.totalCost)} />
        </Col>
        <Col xs={12} sm={8} md={4}>
          <StatCard label="총 전환" value={formatNumber(campaign.totalConversions)} />
        </Col>
        <Col xs={12} sm={8} md={4}>
          <StatCard label="총 매출" value={formatKRW(campaign.totalRevenue)} />
        </Col>
        <Col xs={12} sm={8} md={2}>
          <StatCard label="평균 CTR" value={formatPercent(campaign.avgCtr)} />
        </Col>
        <Col xs={12} sm={8} md={2}>
          <StatCard label="평균 ROAS" value={formatRoas(campaign.avgRoas)} />
        </Col>
      </Row>

      <Card>
        <Tabs items={tabItems} />
      </Card>
    </div>
  );
};

export default CampaignDetail;
