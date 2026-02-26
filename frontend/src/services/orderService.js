import api from './api'

export const getOrders = () => api.get('/orders')

export const getOrderDetail = (id) => api.get(`/orders/${id}`)

export const checkout = (params) =>
  api.post('/orders', null, { params })

export const getSellerOrders = () => api.get('/orders/seller')
