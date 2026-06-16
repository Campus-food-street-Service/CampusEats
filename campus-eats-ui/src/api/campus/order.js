import request from '@/utils/request'

// 查询订单列表
export function listOrder(query) {
  return request({
    url: '/campus/order/list',
    method: 'get',
    params: query
  })
}

// 查询订单详细
export function getOrder(orderId) {
  return request({
    url: '/campus/order/' + orderId,
    method: 'get'
  })
}

// 新增订单
export function addOrder(data) {
  return request({
    url: '/campus/order',
    method: 'post',
    data: data
  })
}

// 修改订单
export function updateOrder(data) {
  return request({
    url: '/campus/order',
    method: 'put',
    data: data
  })
}

// 删除订单
export function delOrder(orderId) {
  return request({
    url: '/campus/order/' + orderId,
    method: 'delete'
  })
}

// 取消订单
export function cancelOrder(orderId) {
  return request({
    url: '/campus/order/cancel/' + orderId,
    method: 'put'
  })
}

// 订单接单
export function acceptOrder(orderId) {
  return request({
    url: '/campus/order/accept/' + orderId,
    method: 'put'
  })
}

// 订单完成
export function completeOrder(orderId) {
  return request({
    url: '/campus/order/complete/' + orderId,
    method: 'put'
  })
}

// 导出订单
export function exportOrder(query) {
  return request({
    url: '/campus/order/export',
    method: 'post',
    params: query
  })
}
