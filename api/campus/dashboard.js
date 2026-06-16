import request from '@/utils/request'

export function getOverview() {
  return request({
    url: '/campus/dashboard/overview',
    method: 'get'
  })
}

export function getOrderTrend(params) {
  return request({
    url: '/campus/dashboard/orderTrend',
    method: 'get',
    params
  })
}

export function getRevenueTrend(params) {
  return request({
    url: '/campus/dashboard/revenueTrend',
    method: 'get',
    params
  })
}

export function getOrderStatusDistribution(params) {
  return request({
    url: '/campus/dashboard/orderStatus',
    method: 'get',
    params
  })
}

export function getMerchantRanking(params) {
  return request({
    url: '/campus/dashboard/merchantRanking',
    method: 'get',
    params
  })
}
