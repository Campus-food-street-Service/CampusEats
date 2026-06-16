import request from '@/utils/request'

export function getOverview() {
  return request({
    url: '/merchant/dashboard/overview',
    method: 'get'
  })
}

export function getOrderTrend(params) {
  return request({
    url: '/merchant/dashboard/orderTrend',
    method: 'get',
    params
  })
}

export function getSalesCategory(params) {
  return request({
    url: '/merchant/dashboard/salesCategory',
    method: 'get',
    params
  })
}
