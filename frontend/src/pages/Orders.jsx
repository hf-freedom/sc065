import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, DatePicker, message, Space, Tag, Card, Descriptions, Popconfirm } from 'antd';
import { PlusOutlined, PauseOutlined, PlayCircleOutlined, CloseOutlined, EyeOutlined, InboxOutlined, ReloadOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { orderApi, packageApi, refundApi, deliveryApi } from '../services/api';

const { Option } = Select;

const Orders = () => {
  const [loading, setLoading] = useState(false);
  const [orders, setOrders] = useState([]);
  const [packages, setPackages] = useState([]);
  const [createModalVisible, setCreateModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [form] = Form.useForm();

  const loadData = async () => {
    setLoading(true);
    try {
      const [orderRes, pkgRes] = await Promise.all([
        orderApi.getAll(),
        packageApi.getActive(),
      ]);
      setOrders(orderRes.data || []);
      setPackages(pkgRes.data || []);
    } catch (error) {
      message.error('加载数据失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleAdd = () => {
    form.resetFields();
    setCreateModalVisible(true);
  };

  const handleView = (record) => {
    setSelectedOrder(record);
    setDetailModalVisible(true);
  };

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      values.startDate = values.startDate?.format('YYYY-MM-DD');
      await orderApi.create(values);
      message.success('创建成功');
      setCreateModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + (error.response?.data?.message || error.message));
    }
  };

  const handlePause = async (orderId, sequenceNumber) => {
    try {
      await orderApi.pauseDelivery(orderId, sequenceNumber);
      message.success('暂停成功');
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleResume = async (orderId, sequenceNumber) => {
    try {
      await orderApi.resumeDelivery(orderId, sequenceNumber);
      message.success('恢复成功');
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCancel = async (orderId) => {
    try {
      await orderApi.cancel(orderId);
      await refundApi.createCancellation(orderId);
      message.success('退订成功，已生成退款记录');
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleGenerateDelivery = async (orderId, sequenceNumber) => {
    try {
      await deliveryApi.generateDeliveryOrder(orderId, sequenceNumber);
      message.success('配送单生成成功');
      loadData();
      if (selectedOrder?.id === orderId) {
        const res = await orderApi.getById(orderId);
        setSelectedOrder(res.data);
      }
    } catch (error) {
      message.error('生成配送单失败: ' + (error.response?.data?.message || error.message));
    }
  };

  const getStatusColor = (status) => {
    const colorMap = {
      PENDING_PAYMENT: 'orange',
      ACTIVE: 'green',
      PAUSED: 'blue',
      CANCELLED: 'default',
      COMPLETED: 'cyan',
    };
    return colorMap[status] || 'default';
  };

  const getStatusText = (status) => {
    const textMap = {
      PENDING_PAYMENT: '待支付',
      ACTIVE: '进行中',
      PAUSED: '已暂停',
      CANCELLED: '已取消',
      COMPLETED: '已完成',
    };
    return textMap[status] || status;
  };

  const getDeliveryStatusColor = (status) => {
    const colorMap = {
      SCHEDULED: 'blue',
      PAUSED: 'orange',
      DELIVERED: 'green',
      CANCELLED: 'default',
    };
    return colorMap[status] || 'default';
  };

  const getDeliveryStatusText = (status) => {
    const textMap = {
      SCHEDULED: '待配送',
      PAUSED: '已暂停',
      DELIVERED: '已配送',
      CANCELLED: '已取消',
    };
    return textMap[status] || status;
  };

  const columns = [
    {
      title: '订单号',
      dataIndex: 'id',
      key: 'id',
      width: 120,
    },
    {
      title: '套餐名称',
      dataIndex: 'packageName',
      key: 'packageName',
    },
    {
      title: '类型',
      dataIndex: 'packageType',
      key: 'packageType',
      render: (type) => (
        <Tag color={type === 'WEEKLY' ? 'blue' : 'purple'}>
          {type === 'WEEKLY' ? '周卡' : '月卡'}
        </Tag>
      ),
    },
    {
      title: '开始日期',
      dataIndex: 'startDate',
      key: 'startDate',
    },
    {
      title: '配送进度',
      key: 'progress',
      render: (_, record) => (
        <span>
          {record.deliveredCount}/{record.totalDeliveries}
        </span>
      ),
    },
    {
      title: '支付金额',
      dataIndex: 'paidPrice',
      key: 'paidPrice',
      render: (val) => `¥${val}`,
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
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button
            type="link"
            icon={<EyeOutlined />}
            onClick={() => handleView(record)}
          >
            详情
          </Button>
          {record.status === 'ACTIVE' && (
            <Popconfirm
              title="确定要退订吗？退订后将计算退款金额。"
              onConfirm={() => handleCancel(record.id)}
              okText="确定"
              cancelText="取消"
            >
              <Button type="link" danger icon={<CloseOutlined />}>
                退订
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          创建订单
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={orders}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title="创建订单"
        open={createModalVisible}
        onOk={handleCreate}
        onCancel={() => setCreateModalVisible(false)}
        width={500}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="userId"
            label="用户ID"
            rules={[{ required: true, message: '请输入用户ID' }]}
          >
            <Input placeholder="请输入用户ID，如U001" />
          </Form.Item>
          <Form.Item
            name="packageId"
            label="选择套餐"
            rules={[{ required: true, message: '请选择套餐' }]}
          >
            <Select placeholder="请选择套餐">
              {packages.map(pkg => (
                <Option key={pkg.id} value={pkg.id}>
                  {pkg.name} - ¥{pkg.discountPrice}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="startDate"
            label="开始日期"
            rules={[{ required: true, message: '请选择开始日期' }]}
            initialValue={dayjs()}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="deliveryAddress"
            label="配送地址"
            rules={[{ required: true, message: '请输入配送地址' }]}
          >
            <Input placeholder="请输入配送地址" />
          </Form.Item>
          <Form.Item
            name="contactPerson"
            label="联系人"
            rules={[{ required: true, message: '请输入联系人' }]}
          >
            <Input placeholder="请输入联系人" />
          </Form.Item>
          <Form.Item
            name="contactPhone"
            label="联系电话"
            rules={[{ required: true, message: '请输入联系电话' }]}
          >
            <Input placeholder="请输入联系电话" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="订单详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={800}
      >
        {selectedOrder && (
          <div>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="订单号">{selectedOrder.id}</Descriptions.Item>
              <Descriptions.Item label="套餐名称">{selectedOrder.packageName}</Descriptions.Item>
              <Descriptions.Item label="开始日期">{selectedOrder.startDate}</Descriptions.Item>
              <Descriptions.Item label="配送进度">
                {selectedOrder.deliveredCount}/{selectedOrder.totalDeliveries}次
              </Descriptions.Item>
              <Descriptions.Item label="支付金额">¥{selectedOrder.paidPrice}</Descriptions.Item>
              <Descriptions.Item label="状态">
                {getStatusText(selectedOrder.status)}
              </Descriptions.Item>
              <Descriptions.Item label="配送地址">{selectedOrder.deliveryAddress}</Descriptions.Item>
              <Descriptions.Item label="联系方式">
                {selectedOrder.contactPerson} {selectedOrder.contactPhone}
              </Descriptions.Item>
            </Descriptions>

            <div style={{ marginTop: 24 }}>
              <h4>配送计划</h4>
              <Table
                columns={[
                  {
                    title: '序号',
                    dataIndex: 'sequenceNumber',
                    key: 'sequenceNumber',
                    width: 80,
                  },
                  {
                    title: '计划配送日期',
                    dataIndex: 'scheduledDate',
                    key: 'scheduledDate',
                  },
                  {
                    title: '状态',
                    dataIndex: 'status',
                    key: 'status',
                    render: (status, record) => (
                      <Tag color={getDeliveryStatusColor(status)}>
                        {record.isPaused ? '已暂停' : getDeliveryStatusText(status)}
                      </Tag>
                    ),
                  },
                  {
                    title: '配送单号',
                    dataIndex: 'deliveryOrderId',
                    key: 'deliveryOrderId',
                    render: (val) => val || '-',
                  },
                  {
                    title: '操作',
                    key: 'action',
                    render: (_, record) => {
                      if (record.status === 'SCHEDULED' && !record.isPaused && !record.deliveryOrderId) {
                        return (
                          <Space>
                            <Button
                              type="link"
                              icon={<InboxOutlined />}
                              onClick={() => handleGenerateDelivery(selectedOrder.id, record.sequenceNumber)}
                            >
                              生成配送单
                            </Button>
                            <Popconfirm
                              title="确定要暂停这次配送吗？后续配送将顺延。"
                              onConfirm={() => handlePause(selectedOrder.id, record.sequenceNumber)}
                              okText="确定"
                              cancelText="取消"
                            >
                              <Button type="link" icon={<PauseOutlined />}>
                                暂停
                              </Button>
                            </Popconfirm>
                          </Space>
                        );
                      }
                      if (record.status === 'SCHEDULED' && !record.isPaused && record.deliveryOrderId) {
                        return (
                          <Tag color="green">已生成配送单</Tag>
                        );
                      }
                      if (record.isPaused || record.status === 'PAUSED') {
                        return (
                          <Button
                            type="link"
                            icon={<PlayCircleOutlined />}
                            onClick={() => handleResume(selectedOrder.id, record.sequenceNumber)}
                          >
                            恢复
                          </Button>
                        );
                      }
                      return null;
                    },
                  },
                ]}
                dataSource={selectedOrder.deliverySchedule}
                rowKey="sequenceNumber"
                pagination={false}
                size="small"
              />
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Orders;
