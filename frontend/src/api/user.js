import http from './http'

export function getUsers() {
  return http.get('/api/users')
}

export function login(payload) {
  return http.post('/api/users/login', payload)
}
