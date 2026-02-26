import api from './api'

export const login = (username, password, rememberMe = false) =>
  api.post('/auth/login', null, { params: { username, password, rememberMe } })

export const logout = () => api.post('/auth/logout')

export const register = (formData) =>
  api.post('/auth/register', formData)

export const getMe = () => api.get('/auth/me')
