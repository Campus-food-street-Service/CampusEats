import request from '@/utils/request'

// 获取看板统计数据
export function getDashboardStats() {
  return request({
    url: '/campus/dashboard/stats',
    method: 'get'
  })
}

// 获取订单趋势数据
export function getOrderTrend(params) {
  return request({
    url: '/campus/dashboard/orderTrend',
    method: 'get',
    params: params
  })
}
