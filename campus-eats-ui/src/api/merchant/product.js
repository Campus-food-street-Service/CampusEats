import request from '@/utils/request'

export function listCategory() {
  return request({
    url: '/merchant/product/category/list',
    method: 'get'
  })
}

export function addCategory(data) {
  return request({
    url: '/merchant/product/category',
    method: 'post',
    data
  })
}

export function updateCategory(data) {
  return request({
    url: '/merchant/product/category',
    method: 'put',
    data
  })
}

export function deleteCategory(id) {
  return request({
    url: '/merchant/product/category/' + id,
    method: 'delete'
  })
}

export function listProduct(query) {
  return request({
    url: '/merchant/product/list',
    method: 'get',
    params: query
  })
}

export function getProduct(id) {
  return request({
    url: '/merchant/product/' + id,
    method: 'get'
  })
}

export function addProduct(data) {
  return request({
    url: '/merchant/product',
    method: 'post',
    data
  })
}

export function updateProduct(data) {
  return request({
    url: '/merchant/product',
    method: 'put',
    data
  })
}

export function deleteProduct(ids) {
  return request({
    url: '/merchant/product/' + ids,
    method: 'delete'
  })
}

export function updateProductStatus(productId, status) {
  return request({
    url: '/merchant/product/status',
    method: 'put',
    data: { productId, status }
  })
}
