import request from '@/utils/request'

// 查询店内分组列表
export function listMenuGroup(query) {
  return request({
    url: '/campus/menu-group/list',
    method: 'get',
    params: query
  })
}

// 查询店内分组详细
export function getMenuGroup(menuGroupId) {
  return request({
    url: '/campus/menu-group/' + menuGroupId,
    method: 'get'
  })
}

// 新增店内分组
export function addMenuGroup(data) {
  return request({
    url: '/campus/menu-group',
    method: 'post',
    data: data
  })
}

// 修改店内分组
export function updateMenuGroup(data) {
  return request({
    url: '/campus/menu-group',
    method: 'put',
    data: data
  })
}

// 删除店内分组
export function delMenuGroup(menuGroupId) {
  return request({
    url: '/campus/menu-group/' + menuGroupId,
    method: 'delete'
  })
}

// 导出店内分组
export function exportMenuGroup(query) {
  return request({
    url: '/campus/menu-group/export',
    method: 'post',
    params: query
  })
}
