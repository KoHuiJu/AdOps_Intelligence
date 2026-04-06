import React from 'react';
import { Card, Typography } from 'antd';
import { ArrowUpOutlined, ArrowDownOutlined } from '@ant-design/icons';

const { Text, Title } = Typography;

interface StatCardProps {
  label: string;
  value: string | number;
  prefix?: string;
  suffix?: string;
  trend?: number; // percentage
  trendDirection?: 'up' | 'down';
}

const StatCard: React.FC<StatCardProps> = ({
  label,
  value,
  prefix,
  suffix,
  trend,
  trendDirection,
}) => {
  const trendColor = trendDirection === 'up' ? '#52c41a' : '#ff4d4f';

  return (
    <Card
      style={{
        borderRadius: 8,
        boxShadow: '0 1px 4px rgba(0,0,0,0.08)',
      }}
      bodyStyle={{ padding: '16px 20px' }}
    >
      <Text type="secondary" style={{ fontSize: 13, marginBottom: 4, display: 'block' }}>
        {label}
      </Text>
      <Title
        level={4}
        style={{ margin: '4px 0 0 0', fontSize: 22, fontWeight: 600 }}
      >
        {prefix}
        {value}
        {suffix}
      </Title>
      {trend !== undefined && trendDirection && (
        <div style={{ marginTop: 4 }}>
          {trendDirection === 'up' ? (
            <ArrowUpOutlined style={{ color: trendColor, fontSize: 12 }} />
          ) : (
            <ArrowDownOutlined style={{ color: trendColor, fontSize: 12 }} />
          )}
          <Text style={{ color: trendColor, fontSize: 12, marginLeft: 4 }}>
            {trend}%
          </Text>
        </div>
      )}
    </Card>
  );
};

export default StatCard;
