import request from './request'

export const getConversations = () => request({ url: '/messages/conversations', method: 'get' })
export const getMessages = (peerId) => request({ url: `/messages/${peerId}`, method: 'get' })
export const sendMessage = (peerId, content) => request({ url: `/messages/${peerId}`, method: 'post', data: { content } })
export const getPeerInfo = (peerId) => request({ url: `/messages/user/${peerId}`, method: 'get' })
export const getUnreadCount = () => request({ url: '/messages/unread', method: 'get' })
