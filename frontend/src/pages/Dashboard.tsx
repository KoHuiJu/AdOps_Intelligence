import React, { useEffect, useState } from 'react';
import { Row, Col, Spin, Card, Table, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import {
  ComposedChart,
  Bar,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from 'recharts';
import { useNavigate } from 'react-router-dom';
import { fetchSummary } from '../api/dashboard';
import { fetchIssues } from '../api/issues';
import type { DashboardSummary, Issue } from '../types';
import StatCard from '../components/StatCard';
import { SeverityBadge } from '../components/StatusBadge';
import { formatKRW, formatNumber, formatPercent, formatRoas, issueTypeLabel } from '../utils/format';
import dayjs from 'dayjs';

const { Title } = Typography;

const COLORS = ['#1890ff', '#52c41a', '#faad14', '#f5222d', '#722ed1', '#13c2c2', '#eb2f96'];
const STATUS_COLORS: Record<string, string> = {
  ACTIVE: '#52c41a',
  PAUSED: '#faad14',
  COMPLETED: '#1890ff',
  DRAFT: '#d9d9d9',
};
const STATUS_LABELS: Record<string, string> = {
  ACTIVE: '활성',
  PAUSED: '일시중지',
  COMPLETED: '완료',
  DRAFT: '초안',
};

const Dashboard: React.FC = () => {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [issues, setIssues] = useState<Issue[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    const load = async () => {
      try {
        const [s, issueRes] = await Promise.all([
          fetchSummary(),
          fetchIssues({ status: 'OPEN', size: 5 }),
        ]);
        setSummary(s);
        setIssues(issueRes.content);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  if (loading || !summary) {
    return (
      <div style={{ textAlign: 'center', paddingTop: 120 }}>
        <Spin size="large" />
      </div>
    );
  }

  const statusData = Object.entries(summary.statusDistribution ?? {}).map(([key, value]) => ({
    name: STATUS_LABELS[key] || key,
    value,
    color: STATUS_COLORS[key] || '#d9d9d9',
  }));

  const issueColumns: ColumnsType<Issue> = [
    {
      title: '심각도',
      dataIndex: 'severity',
      key: 'severity',
      width: 80,
      render: (severity) => <SeverityBadge severity={severity} />,
    },
    { title: '캠페인', dataIndex: 'campaignName', key: 'campaignName', ellipsis: true },
    {
      title: '유형',
      dataIndex: 'type',
      key: 'type',
      render: (type: string) => issueTypeLabel[type] || type,
    },
    {
      title: '감지 시각',
      dataIndex: 'detectedAt',
      key: 'detectedAt',
      width: 140,
      render: (v: string) => dayjs(v).format('MM-DD HH:mm'),
    },
  ];

  return (
    <div>
      <Title level={4} style={{ marginBottom: 20 }}>대시보드</Title>

      {/* Row 1: KPI Cards */}
      <Row gutter={[16, 16]} style={{ marginBottom: 20 }}>
        <Col xs={12} sm={8} lg={4}>
          <StatCard label="전체 캠페인" value={formatNumber(summary.totalCampaigns)} />
        </Col>
        <Col xs={12} sm={8} lg={4}>
          <StatCard label="활성 캠페인" value={formatNumber(summary.activeCampaigns)} />
        </Col>
        <Col xs={12} sm={8} lg={4}>
          <StatCard label="오늘 광고비" value={formatKRW(summary.totalSpendToday)} />
        </Col>
        <Col xs={12} sm={8} lg={4}>
          <StatCard label="오늘 매출" value={formatKRW(summary.totalRevenueToday)} />
        </Col>
        <Col xs={12} sm={8} lg={4}>
          <StatCard label="평균 CTR" value={formatPercent(summary.averageCtr)} />
        </Col>
        <Col xs={12} sm={8} lg={4}>
          <StatCard label="평균 ROAS" value={formatRoas(summary.averageRoas)} />
        </Col>
      </Row>

      {/* Row 2: Charts */}
      <Row gutter={[16, 16]} style={{ marginBottom: 20 }}>
        <Col xs={24} lg={16}>
          <Card title="7일 성과 추이" bodyStyle={{ padding: '12px 16px' }}>
            <ResponsiveContainer width="100%" height={320}>
              <ComposedChart data={summary.last7DaysTrend}>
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
                  formatter={(value, name) => {
                    const v = Number(value);
                    if (name === '비용' || name === '매출') return formatKRW(v);
                    return formatNumber(v);
                  }}
                  labelFormatter={(label) => dayjs(String(label)).format('YYYY-MM-DD')}
                />
                <Legend />
                <Bar yAxisId="left" dataKey="cost" name="비용" fill="#1890ff" barSize={20} />
                <Bar yAxisId="left" dataKey="revenue" name="매출" fill="#52c41a" barSize={20} />
                <Line
                  yAxisId="right"
                  type="monotone"
                  dataKey="conversions"
                  name="전환"
                  stroke="#faad14"
                  strokeWidth={2}
                  dot={{ r: 3 }}
                />
              </ComposedChart>
            </ResponsiveContainer>
          </Card>
        </Col>
        <Col xs={24} lg={8}>
          <Card title="매체별 광고비" bodyStyle={{ padding: '12px 16px' }}>
            <ResponsiveContainer width="100%" height={320}>
              <PieChart>
                <Pie
                  data={summary.spendByChannel}
                  dataKey="spend"
                  nameKey="channel"
                  cx="50%"
                  cy="50%"
                  outerRadius={100}
                  label={(props) => {
                    const name = String(props.name ?? '');
                    const pct = ((props.percent ?? 0) * 100).toFixed(0);
                    return `${name} ${pct}%`;
                  }}
                  labelLine
                >
                  {summary.spendByChannel.map((_, index) => (
                    <Cell key={index} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip formatter={(value) => formatKRW(Number(value))} />
              </PieChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>

      {/* Row 3: Issues + Status Distribution */}
      <Row gutter={[16, 16]}>
        <Col xs={24} lg={14}>
          <Card title="미처리 이슈" bodyStyle={{ padding: 0 }}>
            <Table
              dataSource={issues}
              columns={issueColumns}
              rowKey="id"
              pagination={false}
              size="small"
              onRow={(record) => ({
                style: { cursor: 'pointer' },
                onClick: () => navigate(`/campaigns/${record.campaignId}`),
              })}
            />
          </Card>
        </Col>
        <Col xs={24} lg={10}>
          <Card title="캠페인 상태 분포" bodyStyle={{ padding: '12px 16px' }}>
            <ResponsiveContainer width="100%" height={240}>
              <PieChart>
                <Pie
                  data={statusData}
                  dataKey="value"
                  nameKey="name"
                  cx="50%"
                  cy="50%"
                  outerRadius={80}
                  label={(props) =>
                    `${props.name ?? ''}: ${props.value ?? 0}`
                  }
                >
                  {statusData.map((entry, index) => (
                    <Cell key={index} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
