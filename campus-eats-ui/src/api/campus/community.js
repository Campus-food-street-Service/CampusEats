import request from '@/utils/request'

// ==================== 帖子管理 ====================

// 查询帖子列表
export function listPost(query) {
  return request({
    url: '/campus/post/list',
    method: 'get',
    params: query
  })
}

// 查询帖子详细
export function getPost(postId) {
  return request({
    url: '/campus/post/' + postId,
    method: 'get'
  })
}

// 删除帖子
export function delPost(postId) {
  return request({
    url: '/campus/post/' + postId,
    method: 'delete'
  })
}

// 导出帖子
export function exportPost(query) {
  return request({
    url: '/campus/post/export',
    method: 'post',
    params: query
  })
}

// ==================== 拼单管理 ====================

// 查询拼单列表
export function listGroupOrder(query) {
  return request({
    url: '/campus/groupOrder/list',
    method: 'get',
    params: query
  })
}

// 查询拼单详细
export function getGroupOrder(groupOrderId) {
  return request({
    url: '/campus/groupOrder/' + groupOrderId,
    method: 'get'
  })
}

// 关闭拼单
export function closeGroupOrder(groupOrderId) {
  return request({
    url: '/campus/groupOrder/close/' + groupOrderId,
    method: 'put'
  })
}

// 导出拼单
export function exportGroupOrder(query) {
  return request({
    url: '/campus/groupOrder/export',
    method: 'post',
    params: query
  })
}
