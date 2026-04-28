import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, InputNumber, message, Space, Tag, Descriptions, Card, DatePicker, Select } from 'antd';
import { CheckCircleOutlined, CloseCircleOutlined, EyeOutlined, ReloadOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { deliveryApi, productApi } from '../services/api';

const { Option } = Select;

const Deliveries = () => {
  const [loading, setLoading] = useState(false);
  const [deliveries, setDeliveries] = useState([]);
  const [products, setProducts] = useState([]);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [weighModalVisible, setWeighModalVisible] = useState(false);
  const [selectedDelivery, setSelectedDelivery] = useState(null);
  const [filterDate, setFilterDate] = useState(null);
  const [filterStatus, setFilterStatus] = useState(null);
  const [form] = Form.useForm();

  const loadData = async () => {
    setLoading(true);
    try {
      let res;
      if (filterDate) {
        res = await deliveryApi.getByDate(filterDate.format('YYYY-MM-DD'));
      } else {
        res = await deliveryApi.getAll();
      }
      let data = res.data || [];
      if (filterStatus) {
        data = data.filter(d => d.status === filterStatus);
      }
      setDeliveries(data);

      const prodRes = await productApi.getAll();
      setProducts(prodRes.data || []);
    } catch (error) {
      message.error('加载数据失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [filterDate, filterStatus]);

  const handleView = (record) => {
    setSelectedDelivery(record);
    setDetailModalVisible(true);
  };

  const handleWeigh = (record) => {
    setSelectedDelivery(record);
    const initialValues = {};
    record.items?.forEach(item => {
      initialValues[item.productId] = item.estimatedWeight || item.estimatedQuantity;
    });
    form.setFieldsValue(initialValues);
    setWeighModalVisible(true);
  };

  const handleConfirmWeigh = async () => {
    try {
      const values = await form.validateFields();
      const weighingItems = selectedDelivery.items.map(item => ({
        productId: item.productId,
        actualWeight: values[item.productId] || item.estimatedWeight,
        actualQuantity: values[item.productId] || item.estimatedQuantity,
      }));
      await deliveryApi.confirmWeighing(selectedDelivery.id, weighingItems);
      message.success('称重确认成功');
      setWeighModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleDeliver = async (id) => {
    try {
      await deliveryApi.markDelivered(id);
      message.success('配送完成');
      loadData();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleFail = async (id) => {
    Modal.confirm({
      title: '配送失败处理',
      content: (
        <div>
          <p>请选择失败原因：</p>
          <Select
            style={{ width: '100%', marginTop: 8 }}
            placeholder="选择失败原因"
            onChange={(reason) => {
              handleFailConfirm(id, reason);
            }}
          >
            <Option value="CUSTOMER_ABSENT">客户不在家</Option>
            <Option value="WRONG_ADDRESS">地址错误</Option>
            <Option value="PRODUCT_DAMAGED">商品损坏</Option>
            <Option value="DELIVERY_DELAYED">配送延迟</Option>
            <Option value="OTHER">其他原因</Option>
          </Select>
        </div>
      ),
      okText: '确认',
      cancelText: '取消',
      onOk: () => {},
    });
  };

  const handleFailConfirm = async (id, reason) => {
    try {
      await deliveryApi.markFailed(id, reason, '');
      message.success('已标记为配送失败');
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
      CREATED: 'blue',
      CONFIRMED: 'cyan',
      IN_TRANSIT: 'orange',
      DELIVERED: 'green',
      FAILED: 'red',
      CANCELLED: 'default',
      RETURNED: 'purple',
    };
    return colorMap[status] || 'default';
  };

  const getStatusText = (status) => {
    const textMap = {
      CREATED: '已创建',
      CONFIRMED: '已确认',
      IN_TRANSIT: '配送中',
      DELIVERED: '已送达',
      FAILED: '失败',
      CANCELLED: '已取消',
      RETURNED: '已退回',
    };
    return textMap[status] || status;
  };

  const columns = [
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
    },
    {
      title: '实际配送日期',
      dataIndex: 'actualDeliveryDate',
      key: 'actualDeliveryDate',
      render: (val) => val || '-',
    },
    {
      title: '预估金额',
      dataIndex: 'estimatedTotal',
      key: 'estimatedTotal',
      render: (val) => `¥${val}`,
    },
    {
      title: '实际金额',
      dataIndex: 'actualTotal',
      key: 'actualTotal',
      render: (val) => <span style={{ color: val ? '#1890ff' : '#999' }}>{val ? `¥${val}` : '-'}</span>,
    },
    {
      title: '差价',
      dataIndex: 'priceDifference',
      key: 'priceDifference',
      render: (val) => {
        if (!val || val === 0) return '-';
        const color = val > 0 ? '#ff4d4f' : '#52c41a';
        return <span style={{ color }}>{val > 0 ? `+¥${val}` : `¥${val}`}</span>;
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
          {record.status === 'CREATED' && (
            <Button
              type="link"
              icon={<ReloadOutlined />}
              onClick={() => handleWeigh(record)}
            >
              称重确认
            </Button>
          )}
          {(record.status === 'CONFIRMED' || record.status === 'IN_TRANSIT') && (
            <Button
              type="link"
              icon={<CheckCircleOutlined />}
              onClick={() => handleDeliver(record.id)}
            >
              确认送达
            </Button>
          )}
          {(record.status === 'CONFIRMED' || record.status === 'IN_TRANSIT') && (
            <Button
              type="link"
              danger
              icon={<CloseCircleOutlined />}
              onClick={() => handleFail(record.id)}
            >
              配送失败
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Space>
          <DatePicker
            value={filterDate}
            onChange={setFilterDate}
            placeholder="按日期筛选"
            style={{ width: 200 }}
          />
          <Select
            value={filterStatus}
            onChange={setFilterStatus}
            placeholder="按状态筛选"
            style={{ width: 150 }}
            allowClear
          >
            <Option value="CREATED">已创建</Option>
            <Option value="CONFIRMED">已确认</Option>
            <Option value="IN_TRANSIT">配送中</Option>
            <Option value="DELIVERED">已送达</Option>
            <Option value="FAILED">失败</Option>
          </Select>
          <Button
            icon={<ReloadOutlined />}
            onClick={() => {
              setFilterDate(null);
              setFilterStatus(null);
            }}
          >
            重置
          </Button>
        </Space>
      </div>

      <Table
        columns={columns}
        dataSource={deliveries}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title="配送单详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={900}
      >
        {selectedDelivery && (
          <div>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="配送单号">{selectedDelivery.id}</Descriptions.Item>
              <Descriptions.Item label="订单号">{selectedDelivery.orderId}</Descriptions.Item>
              <Descriptions.Item label="配送日期">{selectedDelivery.scheduledDate}</Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={getStatusColor(selectedDelivery.status)}>
                  {getStatusText(selectedDelivery.status)}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="预估金额">¥{selectedDelivery.estimatedTotal}</Descriptions.Item>
              <Descriptions.Item label="实际金额">
                {selectedDelivery.actualTotal ? `¥${selectedDelivery.actualTotal}` : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="配送地址">{selectedDelivery.deliveryAddress}</Descriptions.Item>
              <Descriptions.Item label="联系人">
                {selectedDelivery.contactPerson} {selectedDelivery.contactPhone}
              </Descriptions.Item>
              {selectedDelivery.failureReason && (
                <Descriptions.Item label="失败原因" span={2}>
                  {selectedDelivery.failureReason}: {selectedDelivery.failureDescription}
                </Descriptions.Item>
              )}
            </Descriptions>

            <div style={{ marginTop: 24 }}>
              <h4>配送商品</h4>
              <Table
                columns={[
                  {
                    title: '商品',
                    dataIndex: 'productId',
                    key: 'productId',
                    render: (id, record) => (
                      <div>
                        {record.isReplaced && <Tag color="orange">已替换</Tag>}
                        <span style={{ marginLeft: 8 }}>{getProductName(id)}</span>
                      </div>
                    ),
                  },
                  {
                    title: '预估重量',
                    dataIndex: 'estimatedWeight',
                    key: 'estimatedWeight',
                    render: (val) => val ? `${val}斤` : '-',
                  },
                  {
                    title: '实际重量',
                    dataIndex: 'actualWeight',
                    key: 'actualWeight',
                    render: (val) => val ? `${val}斤` : '-',
                  },
                  {
                    title: '预估价格',
                    dataIndex: 'estimatedPrice',
                    key: 'estimatedPrice',
                    render: (val) => `¥${val}`,
                  },
                  {
                    title: '实际价格',
                    dataIndex: 'actualPrice',
                    key: 'actualPrice',
                    render: (val) => val ? `¥${val}` : '-',
                  },
                ]}
                dataSource={selectedDelivery.items}
                rowKey="productId"
                pagination={false}
                size="small"
              />
            </div>

            {selectedDelivery.substitutions && selectedDelivery.substitutions.length > 0 && (
              <div style={{ marginTop: 24 }}>
                <h4>替换记录</h4>
                <Table
                  columns={[
                    {
                      title: '原商品',
                      dataIndex: 'originalProductName',
                      key: 'originalProductName',
                    },
                    {
                      title: '替换商品',
                      dataIndex: 'replacementProductName',
                      key: 'replacementProductName',
                    },
                    {
                      title: '原价格',
                      dataIndex: 'originalPrice',
                      key: 'originalPrice',
                      render: (val) => `¥${val}`,
                    },
                    {
                      title: '替换价格',
                      dataIndex: 'replacementPrice',
                      key: 'replacementPrice',
                      render: (val) => `¥${val}`,
                    },
                    {
                      title: '差价',
                      dataIndex: 'priceDifference',
                      key: 'priceDifference',
                      render: (val) => {
                        const color = val > 0 ? '#ff4d4f' : '#52c41a';
                        return <span style={{ color }}>{val > 0 ? `+¥${val}` : `¥${val}`}</span>;
                      },
                    },
                    {
                      title: '原因',
                      dataIndex: 'reason',
                      key: 'reason',
                    },
                  ]}
                  dataSource={selectedDelivery.substitutions}
                  rowKey="id"
                  pagination={false}
                  size="small"
                />
              </div>
            )}
          </div>
        )}
      </Modal>

      <Modal
        title="称重确认"
        open={weighModalVisible}
        onOk={handleConfirmWeigh}
        onCancel={() => setWeighModalVisible(false)}
        width={500}
      >
        {selectedDelivery && (
          <Form form={form} layout="vertical">
            <p style={{ marginBottom: 16 }}>请录入实际称重数据：</p>
            {selectedDelivery.items?.map((item) => (
              <Form.Item
                key={item.productId}
                name={item.productId}
                label={`${getProductName(item.productId)} (预估: ${item.estimatedWeight || item.estimatedQuantity}斤)`}
                rules={[{ required: true, message: '请输入实际重量' }]}
              >
                <InputNumber
                  style={{ width: '100%' }}
                  min={0}
                  precision={2}
                  placeholder="请输入实际重量(斤)"
                />
              </Form.Item>
            ))}
          </Form>
        )}
      </Modal>
    </div>
  );
};

export default Deliveries;
