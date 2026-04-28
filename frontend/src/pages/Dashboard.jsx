import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Statistic, Button, message, Table, Tag, DatePicker } from 'antd';
import {
  ShoppingOutlined,
  TruckOutlined,
  MoneyCollectOutlined,
  StockOutlined,
  ReloadOutlined,
  AppstoreOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { productApi, packageApi, orderApi, deliveryApi, schedulerApi } from '../services/api';

const Dashboard = () => {
  const [loading, setLoading] = useState(false);
  const [stats, setStats] = useState({
    products: 0,
    packages: 0,
    activeOrders: 0,
    todayDeliveries: 0,
  });
  const [recentDeliveries, setRecentDeliveries] = useState([]);
  const [selectedDate, setSelectedDate] = useState(dayjs());

  const loadStats = async () => {
    try {
      const [productsRes, packagesRes, ordersRes, deliveriesRes] = await Promise.all([
        productApi.getAll(),
        packageApi.getActive(),
        orderApi.getActive(),
        deliveryApi.getByDate(dayjs().format('YYYY-MM-DD')),
      ]);

      setStats({
        products: productsRes.data?.length || 0,
        packages: packagesRes.data?.length || 0,
        activeOrders: ordersRes.data?.length || 0,
        todayDeliveries: deliveriesRes.data?.length || 0,
      });
    } catch (error) {
      console.error('Failed to load stats:', error);
    }
  };

  const loadRecentDeliveries = async () => {
    try {
      const res = await deliveryApi.getAll();
      setRecentDeliveries(res.data?.slice(-10) || []);
    } catch (error) {
      console.error('Failed to load deliveries:', error);
    }
  };

  useEffect(() => {
    loadStats();
    loadRecentDeliveries();
  }, []);

  const handleGenerateDeliveries = async () => {
    setLoading(true);
    try {
      await schedulerApi.generateDeliveries(selectedDate.format('YYYY-MM-DD'));
      message.success('配送单生成成功');
      loadStats();
      loadRecentDeliveries();
    } catch (error) {
      message.error('配送单生成失败: ' + (error.response?.data?.message || error.message));
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateTodayDeliveries = async () => {
    setLoading(true);
    try {
      await schedulerApi.generateTodayDeliveries();
      message.success('今日配送单生成成功');
      loadStats();
      loadRecentDeliveries();
    } catch (error) {
      message.error('配送单生成失败: ' + (error.response?.data?.message || error.message));
    } finally {
      setLoading(false);
    }
  };

  const deliveryColumns = [
    {
      title: '配送单号',
      dataIndex: 'id',
      key: 'id',
      width: 120,
    },
    {
      title: '订单号',
      dataIndex: 'orderId',
      key: 'orderId',
      width: 120,
    },
    {
      title: '配送日期',
      dataIndex: 'scheduledDate',
      key: 'scheduledDate',
      width: 120,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const colorMap = {
          CREATED: 'blue',
          CONFIRMED: 'cyan',
          IN_TRANSIT: 'orange',
          DELIVERED: 'green',
          FAILED: 'red',
          CANCELLED: 'default',
        };
        const textMap = {
          CREATED: '已创建',
          CONFIRMED: '已确认',
          IN_TRANSIT: '配送中',
          DELIVERED: '已送达',
          FAILED: '失败',
          CANCELLED: '已取消',
        };
        return <Tag color={colorMap[status] || 'default'}>{textMap[status] || status}</Tag>;
      },
    },
    {
      title: '预估金额',
      dataIndex: 'estimatedTotal',
      key: 'estimatedTotal',
      render: (val) => `¥${val}`,
    },
  ];

  return (
    <div>
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card>
            <Statistic
              title="商品数量"
              value={stats.products}
              prefix={<ShoppingOutlined />}
              valueStyle={{ color: '#3f8600' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="在售套餐"
              value={stats.packages}
              prefix={<AppstoreOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="活跃订单"
              value={stats.activeOrders}
              prefix={<StockOutlined />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="今日配送"
              value={stats.todayDeliveries}
              prefix={<TruckOutlined />}
              valueStyle={{ color: '#fa8c16' }}
            />
          </Card>
        </Col>
      </Row>

      <Card title="快捷操作" style={{ marginBottom: 24 }}>
        <Row gutter={16}>
          <Col span={6}>
            <Button
              type="primary"
              block
              icon={<ReloadOutlined />}
              loading={loading}
              onClick={handleGenerateTodayDeliveries}
            >
              生成今日配送单
            </Button>
          </Col>
          <Col span={8}>
            <DatePicker
              value={selectedDate}
              onChange={setSelectedDate}
              style={{ marginRight: 8 }}
            />
            <Button
              icon={<ReloadOutlined />}
              loading={loading}
              onClick={handleGenerateDeliveries}
            >
              生成指定日期配送单
            </Button>
          </Col>
        </Row>
      </Card>

      <Card title="最近配送单">
        <Table
          columns={deliveryColumns}
          dataSource={recentDeliveries}
          rowKey="id"
          size="small"
          pagination={{ pageSize: 10 }}
        />
      </Card>
    </div>
  );
};

export default Dashboard;
