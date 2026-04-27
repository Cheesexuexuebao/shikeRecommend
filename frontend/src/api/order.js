import http from './http'

export function getOrdersByUser(userId) {
  return http.get(`/api/orders/user/${userId}`)
}

export function createOrder(payload) {
  return http.post('/api/orders', payload)
}
