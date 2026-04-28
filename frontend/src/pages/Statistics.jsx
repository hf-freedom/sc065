import React, { useState, useEffect } from 'react';
import { Table, Card, Statistic, Row, Col, Button, message, Tag, DatePicker } from 'antd';
import {
  TruckOutlined, MoneyCollectOutlined, StockOutlined, SwapOutlined, ReloadOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { statisticsApi, schedulerApi } from '../services/api';

const Statistics = () => {
  const [loading, setLoading] = useState(false);
  const [statistics, setStatistics] = useState([]);
  const [selectedDate, setSelectedDate] = useState(dayjs());

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await statisticsApi.getAll();
      setStatistics(res.data || []);
    } catch (error) {
      message.error('加载数据失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleGenerateToday = async () => {
    setLoading(true);
    try {
      await schedulerApi.generateTodayStatistics();
      message.success('今日统计生成成功');
      loadData();
    } catch (error) {
      message.error('生成统计失败');
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateDate = async () => {
    setLoading(true);
    try {
      await schedulerApi.generateStatistics(selectedDate.format('YYYY-MM-DD'));
      message.success('统计生成成功');
      loadData();
    } catch (error) {
      message.error('生成统计失败');
    } finally {
      setLoading(false);
    }
  };

  const getLatestStats = () => {
    if (statistics.length === 0) return null;
    return statistics[statistics.length - 1];
  };

  const latest = getLatestStats();

  const columns = [
    {
      title: '统计日期',
      dataIndex: 'statisticsDate',
      key: 'statisticsDate',
      width: 120,
    },
    {
      title: '生成配送单',
      dataIndex: 'totalDeliveriesCreated',
      key: 'totalDeliveriesCreated',
    },
    {
      title: '完成配送',
      dataIndex: 'totalDeliveriesCompleted',
      key: 'totalDeliveriesCompleted',
    },
    {
      title: '配送失败',
      dataIndex: 'totalDeliveriesFailed',
      key: 'totalDeliveriesFailed',
    },
    {
      title: '配送成功率',
      dataIndex: 'deliverySuccessRate',
      key: 'deliverySuccessRate',
      render: (val) => (
        <Tag color={val > 90 ? 'green' : val > 70 ? 'orange' : 'red'}>
          {val?.toFixed(2)}%
        </Tag>
      ),
    },
    {
      title: '缺货替换',
      dataIndex: 'totalSubstitutions',
      key: 'totalSubstitutions',
    },
    {
      title: '退款笔数',
      dataIndex: 'totalRefunds',
      key: 'totalRefunds',
    },
    {
      title: '退款金额',
      dataIndex: 'totalRefundAmount',
      key: 'totalRefundAmount',
      render: (val) => `¥${val}`,
    },
    {
      title: '损耗金额',
      dataIndex: 'totalWasteAmount',
      key: 'totalWasteAmount',
      render: (val) => (
        <span style={{ color: '#ff4d4f' }}>¥{val}</span>
      ),
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Row gutter={16}>
          <Col span={6}>
            <Button
              type="primary"
              icon={<ReloadOutlined />}
              loading={loading}
              onClick={handleGenerateToday}
              block
            >
              生成今日统计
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
              onClick={handleGenerateDate}
            >
              生成指定日期统计
            </Button>
          </Col>
        </Row>
      </div>

      {latest && (
        <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
          <Col span={6}>
            <Card>
              <Statistic
                title="配送单数"
                value={latest.totalDeliveriesCreated}
                prefix={<TruckOutlined />}
              />
            </Card>
          </Col>
          <Col span={6}>
            <Card>
              <Statistic
                title="配送成功率"
                value={latest.deliverySuccessRate}
                suffix="%"
                precision={2}
                prefix={<StockOutlined />}
                valueStyle={{ color: latest.deliverySuccessRate > 90 ? '#3f8600' : '#cf1322' }}
              />
            </Card>
          </Col>
          <Col span={6}>
            <Card>
              <Statistic
                title="缺货替换"
                value={latest.totalSubstitutions}
                prefix={<SwapOutlined />}
              />
            </Card>
          </Col>
          <Col span={6}>
            <Card>
              <Statistic
                title="退款金额"
                value={latest.totalRefundAmount}
                prefix="¥"
                valueStyle={{ color: '#ff4d4f' }}
              />
            </Card>
          </Col>
        </Row>
      )}

      <Card title="历史统计记录">
        <Table
          columns={columns}
          dataSource={statistics}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
        />
      </Card>
    </div>
  );
};

export default Statistics;
