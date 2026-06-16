import request from '@/utils/request'

// 查询商品类别列表
export function listProductType(query) {
  return request({
    url: '/campus/product-type/list',
    method: 'get',
    params: query
  })
}

// 查询商品类别详细
export function getProductType(productTypeId) {
  return request({
    url: '/campus/product-type/' + productTypeId,
    method: 'get'
  })
}

// 新增商品类别
export function addProductType(data) {
  return request({
    url: '/campus/product-type',
    method: 'post',
    data: data
  })
}

// 修改商品类别
export function updateProductType(data) {
  return request({
    url: '/campus/product-type',
    method: 'put',
    data: data
  })
}

// 删除商品类别
export function delProductType(productTypeId) {
  return request({
    url: '/campus/product-type/' + productTypeId,
    method: 'delete'
  })
}

// 导出商品类别
export function exportProductType(query) {
  return request({
    url: '/campus/product-type/export',
    method: 'post',
    params: query
  })
}
