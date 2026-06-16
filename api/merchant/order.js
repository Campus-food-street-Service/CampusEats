import request from '@/utils/request'

export function listOrder(query) {
  return request({
    url: '/merchant/order/list',
    method: 'get',
    params: query
  })
}

export function getOrder(id) {
  return request({
    url: '/merchant/order/' + id,
    method: 'get'
  })
}

export function acceptOrder(orderId) {
  return request({
    url: '/merchant/order/accept',
    method: 'put',
    data: { orderId }
  })
}

export function rejectOrder(orderId, rejectReason) {
  return request({
    url: '/merchant/order/reject',
    method: 'put',
    data: { orderId, rejectReason }
  })
}

export function cookOrder(orderId) {
  return request({
    url: '/merchant/order/cook',
    method: 'put',
    data: { orderId }
  })
}

export function deliverOrder(orderId) {
  return request({
    url: '/merchant/order/deliver',
    method: 'put',
    data: { orderId }
  })
}
