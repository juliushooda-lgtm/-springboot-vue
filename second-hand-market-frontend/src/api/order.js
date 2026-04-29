import request from './request'

export const createOrder = (data) => request({ url: '/orders', method: 'post', data })
export const payOrder = (orderNo) => request({ url: `/orders/${orderNo}/pay`, method: 'put' })
export const cancelOrder = (orderNo) => request({ url: `/orders/${orderNo}/cancel`, method: 'put' })
export const getOrder = (orderNo) => request({ url: `/orders/${orderNo}`, method: 'get' })
export const getMyOrders = (params) => request({ url: '/orders', method: 'get', params })
