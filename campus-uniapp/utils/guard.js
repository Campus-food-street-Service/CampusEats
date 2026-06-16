import { useUserStore } from '../stores/user.js'

const LOGIN_URL = '/pages/login/index'
const VERIFY_URL = '/pages/auth/verify'

const PROTECTED_PATHS = [
  '/pages/order/list',
  '/pages/order/checkout',
  '/pages/order/payment',
  '/pages/address/list',
  '/pages/address/edit',
  '/pages/cart/index',
  '/pages/profile/index',
  '/pages/favorites/index',
  '/pages/auth/verify'
]

const VERIFIED_PATHS = [
  '/pages/order/list',
  '/pages/order/checkout',
  '/pages/order/payment',
  '/pages/address/list',
  '/pages/address/edit',
  '/pages/cart/index',
  '/pages/profile/index',
  '/pages/favorites/index'
]

function normalizePath(url = '') {
  const index = url.indexOf('?')
  return index > -1 ? url.slice(0, index) : url
}

function rememberRedirect(url) {
  if (!url) return
  uni.setStorageSync('pendingRedirect', url)
}

function shouldProtect(path) {
  return PROTECTED_PATHS.includes(path)
}

function guardTo(url) {
  const path = normalizePath(url)
  const userStore = useUserStore()

  // 1) 未登录：访问受保护页面 -> 登录页
  if (shouldProtect(path) && !userStore.isLoggedIn) {
    rememberRedirect(url)
    uni.reLaunch({ url: LOGIN_URL })
    return false
  }

  // 2) 已登录未认证：访问订单/购物车/我的 -> 认证页（认证页本身允许）
  if (
    VERIFIED_PATHS.includes(path) &&
    userStore.isLoggedIn &&
    !userStore.isVerified
  ) {
    rememberRedirect(url)
    uni.reLaunch({ url: VERIFY_URL })
    return false
  }

  return true
}

function addInterceptor(name) {
  uni.addInterceptor(name, {
    invoke(args) {
      const url = args && args.url
      if (!url) return args
      const ok = guardTo(url)
      if (!ok) return false
      return args
    }
  })
}

export function setupRouteGuard() {
  addInterceptor('navigateTo')
  addInterceptor('redirectTo')
  addInterceptor('reLaunch')
  addInterceptor('switchTab')

  // 兜底：直接打开 tabBar/页面（不走拦截器）时，尝试在启动后纠正
  setTimeout(() => {
    const pages = typeof getCurrentPages === 'function' ? getCurrentPages() : []
    const current = pages[pages.length - 1]
    const currentPath = current && current.route ? `/${current.route}` : ''
    if (currentPath) {
      guardTo(currentPath)
    }
  }, 0)
}
