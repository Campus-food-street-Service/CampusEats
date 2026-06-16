import request from '@/utils/request'

// 查询商家列表
export function listShop(query) {
  return request({
    url: '/campus/shop/list',
    method: 'get',
    params: query
  })
}

// 查询商家详细
export function getShop(shopId) {
  return request({
    url: '/campus/shop/' + shopId,
    method: 'get'
  })
}

// 新增商家
export function addShop(data) {
  return request({
    url: '/campus/shop',
    method: 'post',
    data: data
  })
}

// 修改商家
export function updateShop(data) {
  return request({
    url: '/campus/shop',
    method: 'put',
    data: data
  })
}

// 删除商家
export function delShop(shopId) {
  return request({
    url: '/campus/shop/' + shopId,
    method: 'delete'
  })
}

// 商家状态修改
export function changeShopStatus(shopId, status) {
  const data = {
    shopId,
    status
  }
  return request({
    url: '/campus/shop/changeStatus',
    method: 'put',
    data: data
  })
}

// 审核店铺
export function auditShop(shopId, data) {
  return request({
    url: '/campus/shop/audit/' + shopId,
    method: 'put',
    data: data
  })
}

// 导出商家
export function exportShop(query) {
  return request({
    url: '/campus/shop/export',
    method: 'post',
    params: query
  })
}
