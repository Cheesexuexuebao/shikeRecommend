import http from './http'

export function getProducts(params = {}) {
  return http.get('/api/products', { params })
}

export function getProduct(id) {
  return http.get(`/api/products/${id}`)
}
