import SockJS from 'sockjs-client/dist/sockjs'
import { Client } from '@stomp/stompjs'

let client = null
let connectPromise = null
let reconnectHandler = null

export function setReconnectHandler(handler) {
  reconnectHandler = handler
}

export function connect(token) {
  if (client?.connected) return Promise.resolve()
  if (connectPromise) return connectPromise

  connectPromise = new Promise((resolve, reject) => {
    client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 3000,
      onConnect: () => {
        connectPromise = null
        if (reconnectHandler) reconnectHandler()
        resolve()
      },
      onStompError: (frame) => {
        connectPromise = null
        reject(new Error(frame.headers?.message || 'STOMP error'))
      },
      onWebSocketClose: () => {
        connectPromise = null
      }
    })
    client.activate()
  })

  return connectPromise
}

export function subscribe(destination, callback) {
  if (!client?.connected) return null
  return client.subscribe(destination, msg => {
    callback(JSON.parse(msg.body))
  })
}

export function send(destination, body = {}) {
  if (!client?.connected) return
  client.publish({ destination, body: JSON.stringify(body) })
}

export function disconnect() {
  if (client) {
    client.deactivate()
    client = null
    connectPromise = null
  }
}

export function isConnected() {
  return client?.connected || false
}
