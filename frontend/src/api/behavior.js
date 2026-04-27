import http from './http'

export function getBehaviorsByUser(userId) {
  return http.get(`/api/behaviors/user/${userId}`)
}

export function recordClick(userId, itemId) {
  return http.post('/api/behaviors/click', null, {
    params: { userId, itemId }
  })
}

export function recordCart(userId, itemId) {
  return http.post('/api/behaviors/cart', null, {
    params: { userId, itemId }
  })
}

export function recordLike(userId, itemId) {
  return http.post('/api/behaviors/like', null, {
    params: { userId, itemId }
  })
}
