import http from './http'

export function getAvailableStrategies() {
  return http.get('/recommend/strategies')
}

export function getUserRecommendations(userId, n = 10, strategy = 'classic') {
  return http.get(`/recommend/user/${userId}`, {
    params: { n, strategy }
  })
}

export function getUserRecommendationPage(userId, page = 1, pageSize = 8, strategy = 'classic') {
  return http.get(`/recommend/user/${userId}/page`, {
    params: { page, pageSize, strategy }
  })
}

export function getItemRecommendations(itemId, n = 10, strategy = 'classic') {
  return http.get(`/recommend/item/${itemId}`, {
    params: { n, strategy }
  })
}

export function getHotProducts(page = 1, pageSize = 8) {
  return http.get('/recommend/hot', {
    params: { page, pageSize }
  })
}
