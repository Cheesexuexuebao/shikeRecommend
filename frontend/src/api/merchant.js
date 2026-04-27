import http from './http'

export function getMerchants() {
  return http.get('/api/merchants')
}

export function getMerchant(id) {
  return http.get(`/api/merchants/${id}`)
}
