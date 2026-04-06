import React, { useCallback, useEffect, useState } from 'react';
import { Input, Select, Table, Progress, Typography, Row, Col, Spin } from 'antd';
import type { ColumnsType, TablePaginationConfig } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import { fetchCampaigns } from '../api/campaigns';
import type { Campaign, PageResponse } from '../types';
import { CampaignStatusBadge } from '../components/StatusBadge';
import { formatKRW, formatNumber, formatPercent, formatRoas } from '../utils/format';

const { Title } = Typography;

const CampaignList: React.FC = () => {
  const [data, setData] = useState<PageResponse<Campaign> | null>(null);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState<string | undefined>(undefined);
  const [sort, setSort] = useState<string | undefined>(undefined);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(15);
  const navigate = useNavigate();

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await fetchCampaigns({
        page,
        size: pageSize,
        search: search || undefined,
        status,
        sort,
      });
      setData(res);
    } finally {
      setLoading(false);
    }
  }, [page, pageSize, search, status, sort]);

  useEffect(() => {
    load();
  }, [load]);

  const handleSearch = (value: string) => {
    setSearch(value);
    setPage(0);
  };

  const burnColor = (rate: number) => {
    if (rate > 100) return '#ff4d4f';
    if (rate >= 80) return '#faad14';
    return '#52c41a';
  };

  const columns: ColumnsType<Campaign> = [
    { title: '캠페인명', dataIndex: 'name', key: 'name', ellipsis: true, width: 200 },
    { title: '브랜드', dataIndex: 'brandName', key: 'brandName', width: 100 },
    { title: '매체', dataIndex: 'channelName', key: 'channelName', width: 100 },
    {
      title: '상태',
      dataIndex: 'status',
      key: 'status',
      width: 90,
      render: (s) => <CampaignStatusBadge status={s} />,
    },
    {
      title: '노출',
      dataIndex: 'todayImpressions',
      key: 'todayImpressions',
      width: 100,
      align: 'right',
      render: (v: number) => formatNumber(v),
    },
    {
      title: '클릭',
      dataIndex: 'todayClicks',
      key: 'todayClicks',
      width: 80,
      align: 'right',
      render: (v: number) => formatNumber(v),
    },
    {
      title: 'CTR(%)',
      dataIndex: 'todayCtr',
      key: 'todayCtr',
      width: 80,
      align: 'right',
      render: (v: number) => formatPercent(v),
    },
    {
      title: '비용(₩)',
      dataIndex: 'todayCost',
      key: 'todayCost',
      width: 120,
      align: 'right',
      render: (v: number) => formatKRW(v),
    },
    {
      title: 'ROAS',
      dataIndex: 'todayRoas',
      key: 'todayRoas',
      width: 70,
      align: 'right',
      render: (v: number) => formatRoas(v),
    },
    {
      title: '소진율',
      dataIndex: 'budgetBurnRate',
      key: 'budgetBurnRate',
      width: 120,
      render: (rate: number) => (
        <Progress
          percent={Math.min(rate, 150)}
          size="small"
          strokeColor={burnColor(rate)}
          format={() => `${rate.toFixed(0)}%`}
        />
      ),
    },
    {
      title: '이슈',
      dataIndex: 'openIssueCount',
      key: 'openIssueCount',
      width: 60,
      align: 'center',
      render: (v: number) =>
        v > 0 ? (
          <span style={{ color: '#ff4d4f', fontWeight: 600 }}>{v}</span>
        ) : (
          <span style={{ color: '#bfbfbf' }}>0</span>
        ),
    },
  ];

  const handleTableChange = (pagination: TablePaginationConfig) => {
    setPage((pagination.current || 1) - 1);
    setPageSize(pagination.pageSize || 15);
  };

  return (
    <div>
      <Title level={4} style={{ marginBottom: 20 }}>캠페인 관리</Title>

      <Row gutter={12} style={{ marginBottom: 16 }}>
        <Col xs={24} sm={10} md={8}>
          <Input.Search
            placeholder="캠페인명 검색"
            allowClear
            onSearch={handleSearch}
            style={{ width: '100%' }}
          />
        </Col>
        <Col xs={12} sm={7} md={5}>
          <Select
            placeholder="상태 필터"
            allowClear
            style={{ width: '100%' }}
            onChange={(v) => { setStatus(v); setPage(0); }}
            options={[
              { value: 'ACTIVE', label: '활성' },
              { value: 'PAUSED', label: '일시중지' },
              { value: 'COMPLETED', label: '완료' },
              { value: 'DRAFT', label: '초안' },
            ]}
          />
        </Col>
        <Col xs={12} sm={7} md={5}>
          <Select
            placeholder="정렬"
            allowClear
            style={{ width: '100%' }}
            onChange={(v) => { setSort(v); setPage(0); }}
            options={[
              { value: 'cost', label: '비용순' },
              { value: 'ctr', label: 'CTR순' },
              { value: 'roas', label: 'ROAS순' },
              { value: 'latest', label: '최신순' },
            ]}
          />
        </Col>
      </Row>

      {loading && !data ? (
        <div style={{ textAlign: 'center', paddingTop: 80 }}>
          <Spin size="large" />
        </div>
      ) : (
        <Table
          dataSource={data?.content || []}
          columns={columns}
          rowKey="id"
          loading={loading}
          size="middle"
          scroll={{ x: 1100 }}
          pagination={{
            current: (data?.page || 0) + 1,
            pageSize: data?.size || pageSize,
            total: data?.totalElements || 0,
            showSizeChanger: true,
            showTotal: (total) => `총 ${total}건`,
          }}
          onChange={handleTableChange}
          onRow={(record) => ({
            style: { cursor: 'pointer' },
            onClick: () => navigate(`/campaigns/${record.id}`),
          })}
        />
      )}
    </div>
  );
};

export default CampaignList;
