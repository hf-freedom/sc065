import axios from 'axios';

const API_BASE_URL = '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const productApi = {
  getAll: () => api.get('/products'),
  getById: (id) => api.get(`/products/${id}`),
  getByCategory: (category) => api.get(`/products/category/${category}`),
  create: (data) => api.post('/products', data),
  update: (id, data) => api.put(`/products/${id}`, data),
  delete: (id) => api.delete(`/products/${id}`),
  getAlternatives: (id) => api.get(`/products/${id}/alternatives`),
};

export const inventoryApi = {
  getAll: () => api.get('/inventories'),
  getById: (id) => api.get(`/inventories/${id}`),
  getByProduct: (productId) => api.get(`/inventories/product/${productId}`),
  getAvailable: (productId, deliveryDate) => 
    api.get(`/inventories/product/${productId}/available`, { params: { deliveryDate } }),
  getQuantity: (productId, deliveryDate) => 
    api.get(`/inventories/product/${productId}/quantity`, { params: { deliveryDate } }),
  checkAvailable: (params) => api.get('/inventories/check', { params }),
  create: (data) => api.post('/inventories', data),
  update: (id, data) => api.put(`/inventories/${id}`, data),
};

export const packageApi = {
  getAll: () => api.get('/packages'),
  getActive: () => api.get('/packages/active'),
  getById: (id) => api.get(`/packages/${id}`),
  create: (data) => api.post('/packages', data),
  update: (id, data) => api.put(`/packages/${id}`, data),
  delete: (id) => api.delete(`/packages/${id}`),
};

export const orderApi = {
  getAll: () => api.get('/orders'),
  getActive: () => api.get('/orders/active'),
  getById: (id) => api.get(`/orders/${id}`),
  getByUser: (userId) => api.get(`/orders/user/${userId}`),
  create: (data) => api.post('/orders', data),
  pauseDelivery: (orderId, sequenceNumber) => 
    api.post(`/orders/${orderId}/pause/${sequenceNumber}`),
  resumeDelivery: (orderId, sequenceNumber) => 
    api.post(`/orders/${orderId}/resume/${sequenceNumber}`),
  cancel: (orderId) => api.post(`/orders/${orderId}/cancel`),
};

export const deliveryApi = {
  getAll: () => api.get('/deliveries'),
  getById: (id) => api.get(`/deliveries/${id}`),
  getByOrder: (orderId) => api.get(`/deliveries/order/${orderId}`),
  getByDate: (date) => api.get(`/deliveries/date/${date}`),
  confirmWeighing: (id, data) => api.post(`/deliveries/${id}/weigh`, data),
  markDelivered: (id) => api.post(`/deliveries/${id}/deliver`),
  markFailed: (id, reason, description) => 
    api.post(`/deliveries/${id}/fail`, null, { params: { reason, description } }),
  generateDeliveryOrder: (orderId, sequenceNumber) => 
    api.post('/deliveries/generate', null, { params: { orderId, sequenceNumber } }),
};

export const refundApi = {
  getAll: () => api.get('/refunds'),
  getById: (id) => api.get(`/refunds/${id}`),
  getByOrder: (orderId) => api.get(`/refunds/order/${orderId}`),
  createCancellation: (orderId) => api.post(`/refunds/${orderId}/cancellation`),
  approve: (id) => api.post(`/refunds/${id}/approve`),
  process: (id) => api.post(`/refunds/${id}/process`),
  reject: (id, reason) => api.post(`/refunds/${id}/reject`, null, { params: { reason } }),
};

export const statisticsApi = {
  getAll: () => api.get('/statistics'),
  getByDate: (date) => api.get(`/statistics/date/${date}`),
  generate: (date) => api.post(`/statistics/generate/${date}`),
};

export const schedulerApi = {
  generateDeliveries: (date) => api.post(`/scheduler/deliveries/${date}`),
  generateTodayDeliveries: () => api.post('/scheduler/deliveries/today'),
  generateStatistics: (date) => api.post(`/scheduler/statistics/${date}`),
  generateTodayStatistics: () => api.post('/scheduler/statistics/today'),
};

export default api;
