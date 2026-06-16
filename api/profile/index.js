import request from '@/utils/request'

export function getProfile() {
  return request({
    url: '/profile/info',
    method: 'get'
  })
}

export function updateProfile(data) {
  return request({
    url: '/profile/info',
    method: 'put',
    data
  })
}

export function getOrderCount() {
  return request({
    url: '/profile/orderCount',
    method: 'get'
  })
}

export function logout() {
  return request({
    url: '/logout',
    method: 'post'
  })
}

export function getFavorites(params) {
  return request({
    url: '/profile/favorites',
    method: 'get',
    params
  })
}

export function removeFavorite(id) {
  return request({
    url: '/profile/favorites/' + id,
    method: 'delete'
  })
}

export function getAddressList() {
  return request({
    url: '/profile/address',
    method: 'get'
  })
}
