import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Input, message, Space, Tag, Descriptions, Popconfirm } from 'antd';
import { CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons';
import { refundApi } from '../services/api';

const Refunds = () => {
  const [loading, setLoading] = useState(false);
  const [refunds, setRefunds] = useState([]);
  const [rejectModalVisible, setRejectModalVisible] = useState(false);
  const [selectedRefund, setSelectedRefund] = useState(null);
  const [rejectReason, setRejectReason] = useState('');

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await refundApi.getAll();
      setRefunds(res.data || []);
    } catch (error) {
      message.error('加载数据失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleApprove = async (id) => {
    try {
      await refundApi.approve(id);
      message.success('已批准退款');
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleProcess = async (id) => {
    try {
      await refundApi.process(id);
      message.success('已处理退款');
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleReject = (record) => {
    setSelectedRefund(record);
    setRejectReason('');
    setRejectModalVisible(true);
  };

  const handleRejectConfirm = async () => {
    if (!rejectReason.trim()) {
      try {
        await refundApi.reject(selectedRefund.id, rejectReason);
        message.success('已拒绝退款');
        setRejectModalVisible(false);
        loadData();
      } catch (error) {
        message.error('操作失败');
      }
    } else {
      message.error('请输入拒绝原因');
    }
  };

  const getTypeText = (type) => {
    const textMap = {
      SUBSTITUTION_DIFFERENCE: '替换差价',
      WEIGHING_DIFFERENCE: '称重差价',
      DELIVERY_FAILURE: '配送失败',
      ORDER_CANCELLATION: '订单退订',
      QUALITY_ISSUE: '质量问题',
    };
    return textMap[type] || type;
  };

  const getTypeColor = (type) => {
    const colorMap = {
      SUBSTITUTION_DIFFERENCE: 'orange',
      WEIGHING_DIFFERENCE: 'blue',
      DELIVERY_FAILURE: 'red',
      ORDER_CANCELLATION: 'purple',
      QUALITY_ISSUE: 'cyan',
    };
    return colorMap[type] || 'default';
  };

  const getStatusColor = (status) => {
    const colorMap = {
      PENDING: 'orange',
      APPROVED: 'blue',
      PROCESSED: 'green',
      REJECTED: 'default',
    };
    return colorMap[status] || 'default';
  };

  const getStatusText = (status) => {
    const textMap = {
      PENDING: '待处理',
      APPROVED: '已批准',
      PROCESSED: '已完成',
      REJECTED: '已拒绝',
    };
    return textMap[status] || status;
  };

  const columns = [
    {
      title: '退款单号',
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
      title: '配送单号',
      dataIndex: 'deliveryOrderId',
      key: 'deliveryOrderId',
      width: 120,
      render: (val) => val || '-',
    },
    {
      title: '退款类型',
      dataIndex: 'refundType',
      key: 'refundType',
      render: (type) => (
        <Tag color={getTypeColor(type)}>
          {getTypeText(type)}
        </Tag>
      ),
    },
    {
      title: '退款金额',
      dataIndex: 'refundAmount',
      key: 'refundAmount',
      render: (val) => <span style={{ color: '#ff4d4f', fontWeight: 'bold' }}>¥{val}</span>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getStatusColor(status)}>
          {getStatusText(status)}
        </Tag>
      ),
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      key: 'createTime',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          {record.status === 'PENDING' && (
            <>
              <Popconfirm
                title="确定要批准这个退款吗？"
                onConfirm={() => handleApprove(record.id)}
                okText="确定"
                cancelText="取消"
              >
                <Button
                  type="link"
                  icon={<CheckCircleOutlined />}
                >
                  批准
                </Button>
              </Popconfirm>
              <Button
                type="link"
                danger
                icon={<CloseCircleOutlined />}
                onClick={() => handleReject(record)}
              >
                拒绝
              </Button>
            </>
          )}
          {record.status === 'APPROVED' && (
            <Popconfirm
              title="确定要标记为已处理吗？"
              onConfirm={() => handleProcess(record.id)}
              okText="确定"
              cancelText="取消"
            >
              <Button
                type="link"
              >
                标记处理
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Table
        columns={columns}
        dataSource={refunds}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
        expandable={{
          expandedRowRender: (record) => (
            <Descriptions column={2} size="small">
              <Descriptions.Item label="描述">{record.description}</Descriptions.Item>
              {record.processTime && (
                <Descriptions.Item label="处理时间">{record.processTime}</Descriptions.Item>
              )}
            </Descriptions>
          ),
        }}
      />

      <Modal
        title="拒绝退款"
        open={rejectModalVisible}
        onOk={handleRejectConfirm}
        onCancel={() => setRejectModalVisible(false)}
      >
        <p>请输入拒绝原因：</p>
        <Input.TextArea
          value={rejectReason}
          onChange={(e) => setRejectReason(e.target.value)}
          placeholder="请输入拒绝原因"
          rows={4}
        />
      </Modal>
    </div>
  );
};

export default Refunds;
