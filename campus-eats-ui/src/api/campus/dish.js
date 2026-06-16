import request from '@/utils/request'

// 查询菜品列表
export function listDish(query) {
  return request({
    url: '/campus/dish/list',
    method: 'get',
    params: query
  })
}

// 查询菜品详细
export function getDish(dishId) {
  return request({
    url: '/campus/dish/' + dishId,
    method: 'get'
  })
}

// 新增菜品
export function addDish(data) {
  return request({
    url: '/campus/dish',
    method: 'post',
    data: data
  })
}

// 修改菜品
export function updateDish(data) {
  return request({
    url: '/campus/dish',
    method: 'put',
    data: data
  })
}

// 删除菜品
export function delDish(dishId) {
  return request({
    url: '/campus/dish/' + dishId,
    method: 'delete'
  })
}

// 菜品上架/下架
export function changeDishStatus(dishId, status) {
  const data = {
    dishId,
    status
  }
  return request({
    url: '/campus/dish/changeStatus',
    method: 'put',
    data: data
  })
}

// 导出菜品
export function exportDish(query) {
  return request({
    url: '/campus/dish/export',
    method: 'post',
    params: query
  })
}
