import { appConfig } from '../config/index.js'

let socketTask = null
let reconnectTimer = null
let listeners = []
let userId = null

function getToken() {
  try {
    return uni.getStorageSync('token') || ''
  } catch (e) {
    return ''
  }
}

function getWebSocketUrl() {
  const baseUrl = appConfig.baseUrl.replace(/^http/, 'ws').replace(/\/$/, '')
  const token = getToken()
  return `${baseUrl}/ws/notification/${userId}?token=${token}`
}

export function connectNotificationWebSocket(uid) {
  if (!uid || !getToken()) return
  userId = uid

  if (socketTask) {
    try { socketTask.close({ code: 1000, reason: 'reconnect' }) } catch (e) {}
    socketTask = null
  }

  const url = getWebSocketUrl()
  socketTask = uni.connectSocket({
    url,
    success() {
      console.log('[notification-ws] connecting to', url)
    },
    fail(err) {
      console.error('[notification-ws] connect failed:', err)
      scheduleReconnect()
    }
  })

  socketTask.onOpen(() => {
    console.log('[notification-ws] connected')
    clearReconnect()
  })

  socketTask.onMessage((res) => {
    try {
      const notification = JSON.parse(res.data)
      console.log('[notification-ws] received:', notification)
      listeners.forEach(fn => {
        try { fn(notification) } catch (e) {}
      })
    } catch (e) {
      console.error('[notification-ws] parse error:', e)
    }
  })

  socketTask.onClose(() => {
    console.log('[notification-ws] closed')
    socketTask = null
    scheduleReconnect()
  })

  socketTask.onError((err) => {
    console.error('[notification-ws] error:', err)
    socketTask = null
    scheduleReconnect()
  })
}

export function disconnectNotificationWebSocket() {
  clearReconnect()
  if (socketTask) {
    try { socketTask.close({ code: 1000, reason: 'user logout' }) } catch (e) {}
    socketTask = null
  }
}

export function onNotificationReceived(fn) {
  listeners.push(fn)
  return () => {
    const idx = listeners.indexOf(fn)
    if (idx >= 0) listeners.splice(idx, 1)
  }
}

function scheduleReconnect() {
  clearReconnect()
  reconnectTimer = setTimeout(() => {
    if (userId && getToken()) {
      connectNotificationWebSocket(userId)
    }
  }, 5000)
}

function clearReconnect() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
}
