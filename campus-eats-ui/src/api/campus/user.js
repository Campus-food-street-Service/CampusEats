import request from '@/utils/request'

// 查询用户列表
export function listUser(query) {
  return request({
    url: '/campus/user/list',
    method: 'get',
    params: query
  })
}

// 查询用户详细
export function getUser(userId) {
  return request({
    url: '/campus/user/' + userId,
    method: 'get'
  })
}

// 新增用户
export function addUser(data) {
  return request({
    url: '/campus/user',
    method: 'post',
    data: data
  })
}

// 修改用户
export function updateUser(data) {
  return request({
    url: '/campus/user',
    method: 'put',
    data: data
  })
}

// 删除用户
export function delUser(userId) {
  return request({
    url: '/campus/user/' + userId,
    method: 'delete'
  })
}

// 重置密码
export function resetPwd(userId) {
  return request({
    url: '/campus/user/resetPwd/' + userId,
    method: 'put'
  })
}

// 修改用户状态
export function changeUserStatus(userId, status) {
  const data = {
    userId,
    status
  }
  return request({
    url: '/campus/user/changeStatus',
    method: 'put',
    data: data
  })
}

// 导出用户
export function exportUser(query) {
  return request({
    url: '/campus/user/export',
    method: 'post',
    params: query
  })
}
