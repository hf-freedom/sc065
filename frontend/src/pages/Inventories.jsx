import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, InputNumber, message, Space, Tag, DatePicker, Select } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { inventoryApi, productApi } from '../services/api';

const { Option } = Select;

const Inventories = () => {
  const [loading, setLoading] = useState(false);
  const [inventories, setInventories] = useState([]);
  const [products, setProducts] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [form] = Form.useForm();

  const loadData = async () => {
    setLoading(true);
    try {
      const [invRes, prodRes] = await Promise.all([
        inventoryApi.getAll(),
        productApi.getAll(),
      ]);
      setInventories(invRes.data || []);
      setProducts(prodRes.data || []);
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
    setModalVisible(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      values.productionDate = values.productionDate?.format('YYYY-MM-DD');
      values.expiryDate = values.expiryDate?.format('YYYY-MM-DD');
      await inventoryApi.create(values);
      message.success('创建成功');
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const getProductName = (productId) => {
    const product = products.find(p => p.id === productId);
    return product ? product.name : productId;
  };

  const getStatusColor = (status) => {
    const colorMap = {
      AVAILABLE: 'green',
      RESERVED: 'orange',
      SOLD: 'blue',
      EXPIRED: 'red',
      DAMAGED: 'default',
    };
    return colorMap[status] || 'default';
  };

  const getStatusText = (status) => {
    const textMap = {
      AVAILABLE: '可用',
      RESERVED: '已预留',
      SOLD: '已售出',
      EXPIRED: '已过期',
      DAMAGED: '损坏',
    };
    return textMap[status] || status;
  };

  const columns = [
    {
      title: '库存ID',
      dataIndex: 'id',
      key: 'id',
      width: 120,
    },
    {
      title: '商品',
      dataIndex: 'productId',
      key: 'productId',
      render: (id) => getProductName(id),
    },
    {
      title: '批次号',
      dataIndex: 'batchNo',
      key: 'batchNo',
    },
    {
      title: '数量',
      dataIndex: 'quantity',
      key: 'quantity',
    },
    {
      title: '生产日期',
      dataIndex: 'productionDate',
      key: 'productionDate',
    },
    {
      title: '过期日期',
      dataIndex: 'expiryDate',
      key: 'expiryDate',
      render: (date) => {
        if (!date) return '-';
        const isExpired = dayjs(date).isBefore(dayjs());
        return (
          <Tag color={isExpired ? 'red' : 'default'}>
            {date}
          </Tag>
        );
      },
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
  ];

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          添加库存
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={inventories}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title="添加库存"
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        width={500}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="productId"
            label="商品"
            rules={[{ required: true, message: '请选择商品' }]}
          >
            <Select placeholder="请选择商品">
              {products.map(p => (
                <Option key={p.id} value={p.id}>
                  {p.name} ({p.category})
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="batchNo"
            label="批次号"
            rules={[{ required: true, message: '请输入批次号' }]}
          >
            <Input placeholder="请输入批次号，如B2026042801" />
          </Form.Item>
          <Form.Item
            name="quantity"
            label="数量"
            rules={[{ required: true, message: '请输入数量' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0}
              precision={2}
              placeholder="请输入数量"
            />
          </Form.Item>
          <Form.Item
            name="productionDate"
            label="生产日期"
          >
            <DatePicker style={{ width: '100%' }} placeholder="请选择生产日期" />
          </Form.Item>
          <Form.Item
            name="expiryDate"
            label="过期日期"
          >
            <DatePicker style={{ width: '100%' }} placeholder="请选择过期日期" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Inventories;
