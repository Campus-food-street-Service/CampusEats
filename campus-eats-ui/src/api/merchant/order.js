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
    url: '/merchant/order/' + orderId + '/accept',
    method: 'put'
  })
}

export function rejectOrder(orderId, reason) {
  return request({
    url: '/merchant/order/' + orderId + '/reject',
    method: 'put',
    data: { reason }
  })
}

// 备货完成/出餐 → 进入配送
export function prepareOrder(orderId) {
  return request({
    url: '/merchant/order/' + orderId + '/prepare',
    method: 'put'
  })
}
