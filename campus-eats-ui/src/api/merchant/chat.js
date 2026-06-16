import request from '@/utils/request'

export function getChatMessages(orderId) {
  return request({
    url: '/merchant/chat/' + orderId + '/messages',
    method: 'get'
  })
}

export function sendChatMessage(orderId, content) {
  return request({
    url: '/merchant/chat/' + orderId + '/send',
    method: 'post',
    data: { content }
  })
}
