import React, { useState } from 'react';
import { Layout, Menu } from 'antd';
import {
  DashboardOutlined,
  ShoppingCartOutlined,
  AppstoreOutlined,
  TruckOutlined,
  MoneyCollectOutlined,
  BarChartOutlined,
  SettingOutlined,
  HomeOutlined,
} from '@ant-design/icons';
import { Routes, Route, useNavigate, useLocation } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import Products from './pages/Products';
import Packages from './pages/Packages';
import Orders from './pages/Orders';
import Deliveries from './pages/Deliveries';
import Refunds from './pages/Refunds';
import Statistics from './pages/Statistics';
import Inventories from './pages/Inventories';

const { Header, Content, Sider } = Layout;

function App() {
  const navigate = useNavigate();
  const location = useLocation();
  const [collapsed, setCollapsed] = useState(false);

  const menuItems = [
    {
      key: '/',
      icon: <DashboardOutlined />,
      label: '仪表盘',
    },
    {
      key: '/products',
      icon: <ShoppingCartOutlined />,
      label: '商品管理',
    },
    {
      key: '/inventories',
      icon: <HomeOutlined />,
      label: '库存管理',
    },
    {
      key: '/packages',
      icon: <AppstoreOutlined />,
      label: '套餐管理',
    },
    {
      key: '/orders',
      icon: <ShoppingCartOutlined />,
      label: '订单管理',
    },
    {
      key: '/deliveries',
      icon: <TruckOutlined />,
      label: '配送管理',
    },
    {
      key: '/refunds',
      icon: <MoneyCollectOutlined />,
      label: '退款管理',
    },
    {
      key: '/statistics',
      icon: <BarChartOutlined />,
      label: '统计报表',
    },
  ];

  const handleMenuClick = (e) => {
    navigate(e.key);
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        collapsible
        collapsed={collapsed}
        onCollapse={(value) => setCollapsed(value)}
        theme="dark"
      >
        <div style={{ height: 32, margin: 16, background: 'rgba(255, 255, 255, 0.2)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'white', fontWeight: 'bold' }}>
          {collapsed ? '生鲜' : '生鲜订购系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={handleMenuClick}
        />
      </Sider>
      <Layout>
        <Header style={{ padding: 0, background: '#fff', boxShadow: '0 1px 4px rgba(0,21,41,0.08)' }}>
          <div style={{ padding: '0 24px', fontSize: 18, fontWeight: 'bold', color: '#333' }}>
            生鲜周期订购系统
          </div>
        </Header>
        <Content style={{ margin: '16px', padding: 24, background: '#f0f2f5', minHeight: 280 }}>
          <div className="page-container">
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/products" element={<Products />} />
              <Route path="/inventories" element={<Inventories />} />
              <Route path="/packages" element={<Packages />} />
              <Route path="/orders" element={<Orders />} />
              <Route path="/deliveries" element={<Deliveries />} />
              <Route path="/refunds" element={<Refunds />} />
              <Route path="/statistics" element={<Statistics />} />
            </Routes>
          </div>
        </Content>
      </Layout>
    </Layout>
  );
}

export default App;
