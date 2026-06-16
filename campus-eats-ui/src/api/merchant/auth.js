import request from '@/utils/request'

export function merchantRegister(data) {
  return request({
    url: '/api/merchant/register',
    method: 'post',
    data: data
  })
}

export function merchantLogin(data) {
  return request({
    url: '/api/merchant/login',
    method: 'post',
    data: data
  })
}
