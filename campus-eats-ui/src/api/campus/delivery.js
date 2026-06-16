import request from '@/utils/request'

// 查询配送列表
export function listDelivery(query) {
  return request({
    url: '/campus/delivery/list',
    method: 'get',
    params: query
  })
}

// 查询配送详细
export function getDelivery(deliveryId) {
  return request({
    url: '/campus/delivery/' + deliveryId,
    method: 'get'
  })
}

// 新增配送记录
export function addDelivery(data) {
  return request({
    url: '/campus/delivery',
    method: 'post',
    data: data
  })
}

// 修改配送记录
export function updateDelivery(data) {
  return request({
    url: '/campus/delivery',
    method: 'put',
    data: data
  })
}

// 删除配送记录
export function delDelivery(deliveryId) {
  return request({
    url: '/campus/delivery/' + deliveryId,
    method: 'delete'
  })
}

// 分配配送员
export function assignDeliver(deliveryId, deliverId) {
  const data = {
    deliveryId,
    deliverId
  }
  return request({
    url: '/campus/delivery/assign',
    method: 'put',
    data: data
  })
}

// 更新配送状态
export function updateDeliveryStatus(deliveryId, status) {
  const data = {
    deliveryId,
    status
  }
  return request({
    url: '/campus/delivery/updateStatus',
    method: 'put',
    data: data
  })
}

// 导出配送记录
export function exportDelivery(query) {
  return request({
    url: '/campus/delivery/export',
    method: 'post',
    params: query
  })
}
