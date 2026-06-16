import request from '@/utils/request'

// 查询店铺类型列表
export function listShopType(query) {
  return request({
    url: '/campus/shop-type/list',
    method: 'get',
    params: query
  })
}

// 查询店铺类型详细
export function getShopType(shopTypeId) {
  return request({
    url: '/campus/shop-type/' + shopTypeId,
    method: 'get'
  })
}

// 新增店铺类型
export function addShopType(data) {
  return request({
    url: '/campus/shop-type',
    method: 'post',
    data: data
  })
}

// 修改店铺类型
export function updateShopType(data) {
  return request({
    url: '/campus/shop-type',
    method: 'put',
    data: data
  })
}

// 删除店铺类型
export function delShopType(shopTypeId) {
  return request({
    url: '/campus/shop-type/' + shopTypeId,
    method: 'delete'
  })
}

// 导出店铺类型
export function exportShopType(query) {
  return request({
    url: '/campus/shop-type/export',
    method: 'post',
    params: query
  })
}
