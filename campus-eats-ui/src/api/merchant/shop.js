import request from '@/utils/request'

// 获取商家店铺信息
export function getMerchantShop() {
  return request({ url: '/merchant/shop', method: 'get' })
}

// 修改商家店铺信息
export function updateMerchantShop(data) {
  return request({ url: '/merchant/shop', method: 'put', data })
}

// 切换营业状态
export function updateShopStatus(data) {
  return request({ url: '/merchant/shop/status', method: 'put', data })
}
