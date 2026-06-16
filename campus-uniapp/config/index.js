const envBaseUrl = import.meta.env?.VITE_API_BASE_URL
const envAmapKey = import.meta.env?.VITE_AMAP_JS_KEY
const envAmapSecurityJsCode = import.meta.env?.VITE_AMAP_SECURITY_JS_CODE

export const appConfig = {
  baseUrl: envBaseUrl || 'http://localhost:8080',
  requestTimeout: 10000,
  amapJsKey: envAmapKey || '8c6d6aebffba0a4e2d0e5fa66f2701b2',
  amapSecurityJsCode: envAmapSecurityJsCode || '4b4dd7ae2bf3fecb72ae5abdf97b85c9'
}
