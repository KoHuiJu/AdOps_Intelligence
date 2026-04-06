import React, { useEffect, useState } from 'react';
import { Tabs, Table, Spin, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { fetchUsers, fetchBrands, fetchChannels } from '../api/settings';
import type { User, Brand, Channel } from '../types';

const { Title } = Typography;

const Settings: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [brands, setBrands] = useState<Brand[]>([]);
  const [channels, setChannels] = useState<Channel[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const [u, b, c] = await Promise.all([fetchUsers(), fetchBrands(), fetchChannels()]);
        setUsers(u);
        setBrands(b);
        setChannels(c);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  if (loading) {
    return (
      <div style={{ textAlign: 'center', paddingTop: 120 }}>
        <Spin size="large" />
      </div>
    );
  }

  const userColumns: ColumnsType<User> = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '이름', dataIndex: 'name', key: 'name' },
    { title: '이메일', dataIndex: 'email', key: 'email' },
    { title: '역할', dataIndex: 'role', key: 'role' },
  ];

  const brandColumns: ColumnsType<Brand> = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '브랜드명', dataIndex: 'name', key: 'name' },
  ];

  const channelColumns: ColumnsType<Channel> = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '매체명', dataIndex: 'name', key: 'name' },
  ];

  const tabItems = [
    {
      key: 'users',
      label: '사용자',
      children: (
        <Table dataSource={users} columns={userColumns} rowKey="id" pagination={false} />
      ),
    },
    {
      key: 'brands',
      label: '브랜드',
      children: (
        <Table dataSource={brands} columns={brandColumns} rowKey="id" pagination={false} />
      ),
    },
    {
      key: 'channels',
      label: '매체',
      children: (
        <Table dataSource={channels} columns={channelColumns} rowKey="id" pagination={false} />
      ),
    },
  ];

  return (
    <div>
      <Title level={4} style={{ marginBottom: 20 }}>설정</Title>
      <Tabs items={tabItems} />
    </div>
  );
};

export default Settings;
