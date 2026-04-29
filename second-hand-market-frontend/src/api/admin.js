import request from './request'

const base = '/admin'

export const getStats = () => request({ url: `${base}/stats`, method: 'get' })

export const getAdminUsers = (params) => request({ url: `${base}/users`, method: 'get', params })
export const updateUserStatus = (id, status) => request({ url: `${base}/users/${id}/status`, method: 'put', data: { status } })

export const getAdminProducts = (params) => request({ url: `${base}/products`, method: 'get', params })
export const updateProductStatus = (id, status) => request({ url: `${base}/products/${id}/status`, method: 'put', data: { status } })
export const adminDeleteProduct = (id) => request({ url: `${base}/products/${id}`, method: 'delete' })

export const getAdminOrders = (params) => request({ url: `${base}/orders`, method: 'get', params })
