import { appConfig } from '../config/index.js'

function normalizeUrl(url) {
  if (/^https?:\/\//.test(url)) {
    return url
  }

  const baseUrl = appConfig.baseUrl.replace(/\/$/, '')
  const path = url.startsWith('/') ? url : `/${url}`
  return `${baseUrl}${path}`
}

function getToken() {
  return uni.getStorageSync('token') || ''
}

function handleTokenExpired() {
  uni.removeStorageSync('token')
  uni.showToast({
    title: '登录已过期，请重新登录',
    icon: 'none'
  })
}

export function request(options = {}) {
  const token = getToken()
  const headers = {
    'Content-Type': 'application/json',
    ...(options.header || {})
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  console.log('[request]', options.method || 'GET', options.url, 'hasToken:', !!token)

  return new Promise((resolve, reject) => {
    uni.request({
      timeout: appConfig.requestTimeout,
      ...options,
      url: normalizeUrl(options.url || ''),
      method: options.method || 'GET',
      header: headers,
      success(response) {
        const { statusCode, data } = response

        if (statusCode === 401) {
          uni.removeStorageSync('token')
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => {
            uni.navigateTo({ url: '/pages/login/index' })
          }, 1000)
          reject(new Error('登录已过期'))
          return
        }

        if (statusCode < 200 || statusCode >= 300) {
          const message = data?.message || `请求失败：${statusCode}`
          reject(new Error(message))
          return
        }

        resolve(data)
      },
      fail(error) {
        const message = error?.errMsg || '网络异常，请稍后重试'
        uni.showToast({
          title: '网络异常，请稍后重试',
          icon: 'none'
        })
        reject(new Error(message))
      }
    })
  })
}

export function get(url, data, options = {}) {
  return request({
    ...options,
    url,
    data,
    method: 'GET'
  })
}

export function post(url, data, options = {}) {
  return request({
    ...options,
    url,
    data,
    method: 'POST'
  })
}

export function put(url, data, options = {}) {
  return request({
    ...options,
    url,
    data,
    method: 'PUT'
  })
}

export function del(url, data, options = {}) {
  return request({
    ...options,
    url,
    data,
    method: 'DELETE'
  })
}

export default request
