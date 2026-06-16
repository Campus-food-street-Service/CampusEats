import request from '@/utils/request'

// 查询评价列表
export function listReview(query) {
  return request({
    url: '/campus/review/list',
    method: 'get',
    params: query
  })
}

// 查询评价详细
export function getReview(reviewId) {
  return request({
    url: '/campus/review/' + reviewId,
    method: 'get'
  })
}

// 新增评价
export function addReview(data) {
  return request({
    url: '/campus/review',
    method: 'post',
    data: data
  })
}

// 修改评价
export function updateReview(data) {
  return request({
    url: '/campus/review',
    method: 'put',
    data: data
  })
}

// 删除评价
export function delReview(reviewId) {
  return request({
    url: '/campus/review/' + reviewId,
    method: 'delete'
  })
}

// 审核评价
export function auditReview(reviewId, status) {
  const data = {
    reviewId,
    status
  }
  return request({
    url: '/campus/review/audit',
    method: 'put',
    data: data
  })
}

// 导出评价
export function exportReview(query) {
  return request({
    url: '/campus/review/export',
    method: 'post',
    params: query
  })
}
