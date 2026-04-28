import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, InputNumber, message, Space, Tag, Card, Descriptions, Popconfirm } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EyeOutlined } from '@ant-design/icons';
import { packageApi, productApi } from '../services/api';

const Packages = () => {
  const [loading, setLoading] = useState(false);
  const [packages, setPackages] = useState([]);
  const [products, setProducts] = useState([]);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [selectedPackage, setSelectedPackage] = useState(null);

  const loadData = async () => {
    setLoading(true);
    try {
      const [pkgRes, prodRes] = await Promise.all([
        packageApi.getAll(),
        productApi.getAll(),
      ]);
      setPackages(pkgRes.data || []);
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

  const handleView = (record) => {
    setSelectedPackage(record);
    setDetailModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await packageApi.delete(id);
      message.success('删除成功');
      loadData();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const getProductName = (productId) => {
    const product = products.find(p => p.id === productId);
    return product ? product.name : productId;
  };

  const columns = [
    {
      title: '套餐ID',
      dataIndex: 'id',
      key: 'id',
      width: 100,
    },
    {
      title: '套餐名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '类型',
      dataIndex: 'type',
      key: 'type',
      render: (type) => (
        <Tag color={type === 'WEEKLY' ? 'blue' : 'purple'}>
          {type === 'WEEKLY' ? '周卡' : '月卡'}
        </Tag>
      ),
    },
    {
      title: '配送次数',
      dataIndex: 'deliveryCount',
      key: 'deliveryCount',
    },
    {
      title: '原价',
      dataIndex: 'originalPrice',
      key: 'originalPrice',
      render: (val) => `¥${val}`,
    },
    {
      title: '折扣价',
      dataIndex: 'discountPrice',
      key: 'discountPrice',
      render: (val) => <span style={{ color: '#ff4d4f' }}>¥{val}</span>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={status === 'ACTIVE' ? 'green' : 'default'}>
          {status === 'ACTIVE' ? '在售' : '下架'}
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
            查看
          </Button>
          <Popconfirm
            title="确定要下架吗？"
            onConfirm={() => handleDelete(record.id)}
            okText="确定"
            cancelText="取消"
          >
            <Button type="link" danger icon={<DeleteOutlined />}>
              下架
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Table
        columns={columns}
        dataSource={packages}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title="套餐详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={800}
      >
        {selectedPackage && (
          <div>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="套餐名称">{selectedPackage.name}</Descriptions.Item>
              <Descriptions.Item label="类型">
                {selectedPackage.type === 'WEEKLY' ? '周卡' : '月卡'}
              </Descriptions.Item>
              <Descriptions.Item label="配送次数">{selectedPackage.deliveryCount}次</Descriptions.Item>
              <Descriptions.Item label="原价">¥{selectedPackage.originalPrice}</Descriptions.Item>
              <Descriptions.Item label="折扣价">¥{selectedPackage.discountPrice}</Descriptions.Item>
              <Descriptions.Item label="状态">
                {selectedPackage.status === 'ACTIVE' ? '在售' : '下架'}
              </Descriptions.Item>
              <Descriptions.Item label="描述" span={2}>
                {selectedPackage.description}
              </Descriptions.Item>
            </Descriptions>

            <div style={{ marginTop: 24 }}>
              <h4>配送计划</h4>
              {selectedPackage.deliveryDayPlans?.map((plan, index) => (
                <Card
                  key={index}
                  title={`第 ${plan.dayNumber} 次配送`}
                  size="small"
                  style={{ marginTop: 16 }}
                >
                  <Table
                    columns={[
                      {
                        title: '商品',
                        dataIndex: 'productId',
                        key: 'productId',
                        render: (id) => getProductName(id),
                      },
                      {
                        title: '预估重量',
                        dataIndex: 'estimatedWeight',
                        key: 'estimatedWeight',
                        render: (val) => val ? `${val}斤` : '-',
                      },
                      {
                        title: '预估价格',
                        dataIndex: 'estimatedPrice',
                        key: 'estimatedPrice',
                        render: (val) => `¥${val}`,
                      },
                    ]}
                    dataSource={plan.items}
                    rowKey="productId"
                    pagination={false}
                    size="small"
                  />
                </Card>
              ))}
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Packages;
