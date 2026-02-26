import api from './api'

export const getProducts = (page = 1, keyword = '', categoryId = null) =>
  api.get('/products', { params: { page, keyword: keyword || undefined, categoryId: categoryId || undefined } })

export const getProduct = (id) => api.get(`/products/${id}`)

export const getSellerProducts = () => api.get('/products/seller')

export const addProduct = (formData) => api.post('/products/seller', formData)

export const editProduct = (id, formData) => api.put(`/products/seller/${id}`, formData)

export const deleteProduct = (id) => api.delete(`/products/seller/${id}`)
