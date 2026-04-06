import React, { useCallback, useEffect, useState } from 'react';
import { Row, Col, Select, Table, Spin, Typography, message } from 'antd';
import type { ColumnsType, TablePaginationConfig } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';
import { fetchIssues, updateIssueStatus } from '../api/issues';
import type { Issue, IssueStatusType, PageResponse } from '../types';
import StatCard from '../components/StatCard';
import { SeverityBadge, IssueStatusBadge } from '../components/StatusBadge';
import { issueTypeLabel } from '../utils/format';

const { Title } = Typography;

const Issues: React.FC = () => {
  const [data, setData] = useState<PageResponse<Issue> | null>(null);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState<string | undefined>(undefined);
  const [severityFilter, setSeverityFilter] = useState<string | undefined>(undefined);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(15);
  const navigate = useNavigate();

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await fetchIssues({
        page,
        size: pageSize,
        status: statusFilter,
        severity: severityFilter,
      });
      setData(res);
    } finally {
      setLoading(false);
    }
  }, [page, pageSize, statusFilter, severityFilter]);

  useEffect(() => {
    load();
  }, [load]);

  const handleStatusChange = async (issueId: number, newStatus: IssueStatusType) => {
    await updateIssueStatus(issueId, newStatus);
    message.success('이슈 상태가 변경되었습니다.');
    load();
  };

  const handleTableChange = (pagination: TablePaginationConfig) => {
    setPage((pagination.current || 1) - 1);
    setPageSize(pagination.pageSize || 15);
  };

  const content = data?.content || [];
  const openCount = content.filter((i) => i.status === 'OPEN').length;
  const criticalCount = content.filter((i) => i.severity === 'CRITICAL').length;
  const ackCount = content.filter((i) => i.status === 'ACKNOWLEDGED').length;
  const resolvedCount = content.filter((i) => i.status === 'RESOLVED').length;

  const columns: ColumnsType<Issue> = [
    {
      title: '캠페인',
      dataIndex: 'campaignName',
      key: 'campaignName',
      ellipsis: true,
      render: (name: string, record) => (
        <a onClick={(e) => { e.stopPropagation(); navigate(`/campaigns/${record.campaignId}`); }}>
          {name}
        </a>
      ),
    },
    {
      title: '이슈 유형',
      dataIndex: 'type',
      key: 'type',
      width: 120,
      render: (t: string) => issueTypeLabel[t] || t,
    },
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
    { title: '설명', dataIndex: 'description', key: 'description', ellipsis: true },
    {
      title: '감지 시각',
      dataIndex: 'detectedAt',
      key: 'detectedAt',
      width: 140,
      render: (v: string) => dayjs(v).format('MM-DD HH:mm'),
    },
    {
      title: '액션',
      key: 'action',
      width: 130,
      render: (_, record) => (
        <Select
          size="small"
          value={record.status}
          style={{ width: 110 }}
          onChange={(v) => handleStatusChange(record.id, v)}
          onClick={(e) => e.stopPropagation()}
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

  return (
    <div>
      <Title level={4} style={{ marginBottom: 20 }}>이슈 관리</Title>

      <Row gutter={[16, 16]} style={{ marginBottom: 20 }}>
        <Col xs={12} sm={6}>
          <StatCard label="미처리" value={openCount} />
        </Col>
        <Col xs={12} sm={6}>
          <StatCard label="심각" value={criticalCount} />
        </Col>
        <Col xs={12} sm={6}>
          <StatCard label="확인됨" value={ackCount} />
        </Col>
        <Col xs={12} sm={6}>
          <StatCard label="해결됨" value={resolvedCount} />
        </Col>
      </Row>

      <Row gutter={12} style={{ marginBottom: 16 }}>
        <Col xs={12} sm={6}>
          <Select
            placeholder="상태 필터"
            allowClear
            style={{ width: '100%' }}
            onChange={(v) => { setStatusFilter(v); setPage(0); }}
            options={[
              { value: 'OPEN', label: '미처리' },
              { value: 'ACKNOWLEDGED', label: '확인됨' },
              { value: 'RESOLVED', label: '해결됨' },
              { value: 'IGNORED', label: '무시' },
            ]}
          />
        </Col>
        <Col xs={12} sm={6}>
          <Select
            placeholder="심각도 필터"
            allowClear
            style={{ width: '100%' }}
            onChange={(v) => { setSeverityFilter(v); setPage(0); }}
            options={[
              { value: 'CRITICAL', label: '심각' },
              { value: 'WARNING', label: '경고' },
              { value: 'INFO', label: '정보' },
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
          scroll={{ x: 900 }}
          pagination={{
            current: (data?.page || 0) + 1,
            pageSize: data?.size || pageSize,
            total: data?.totalElements || 0,
            showSizeChanger: true,
            showTotal: (total) => `총 ${total}건`,
          }}
          onChange={handleTableChange}
        />
      )}
    </div>
  );
};

export default Issues;
