import api from './api'

export const getCart = () => api.get('/cart')

export const addToCart = (productId, quantity = 1) =>
  api.post('/cart', null, { params: { 'product-id': productId, quantity } })

export const removeFromCart = (productId) => api.delete(`/cart/${productId}`)
