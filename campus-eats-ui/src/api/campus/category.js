import request from '@/utils/request'

// 查询分类列表
export function listCategory(query) {
  return request({
    url: '/campus/category/list',
    method: 'get',
    params: query
  })
}

// 查询分类树
export function treeCategory() {
  return request({
    url: '/campus/category/treeselect',
    method: 'get'
  })
}

// 查询分类详细
export function getCategory(categoryId) {
  return request({
    url: '/campus/category/' + categoryId,
    method: 'get'
  })
}

// 新增分类
export function addCategory(data) {
  return request({
    url: '/campus/category',
    method: 'post',
    data: data
  })
}

// 修改分类
export function updateCategory(data) {
  return request({
    url: '/campus/category',
    method: 'put',
    data: data
  })
}

// 删除分类
export function delCategory(categoryId) {
  return request({
    url: '/campus/category/' + categoryId,
    method: 'delete'
  })
}

// 导出分类
export function exportCategory(query) {
  return request({
    url: '/campus/category/export',
    method: 'post',
    params: query
  })
}
