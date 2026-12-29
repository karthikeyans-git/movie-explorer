const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/+$/, '')
export const TMDB_IMAGE_BASE = 'https://image.tmdb.org/t/p'

export function getToken() {
  return localStorage.getItem('movie_explorer_token') || ''
}

export function setToken(token) {
  if (token) {
    localStorage.setItem('movie_explorer_token', token)
  } else {
    localStorage.removeItem('movie_explorer_token')
  }
}

async function request(path, options = {}) {
  const token = getToken()
  const headers = {
    ...(options.body ? { 'Content-Type': 'application/json' } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  })

  if (response.status === 204) {
    return null
  }

  const text = await response.text()
  const data = text ? JSON.parse(text) : null

  if (!response.ok) {
    const error = new Error(data?.message || `Request failed (${response.status})`)
    error.status = response.status
    error.fieldErrors = data?.errors || null
    throw error
  }

  return data
}

export function getTrendingMovies(page = 1) {
  return request(`/api/movies/trending?page=${page}`)
}

export function getPopularMovies(page = 1) {
  return request(`/api/movies/popular?page=${page}`)
}

export function getTopRatedMovies(page = 1) {
  return request(`/api/movies/top-rated?page=${page}`)
}

export function searchMovies(query, page = 1) {
  return request(`/api/movies/search?query=${encodeURIComponent(query)}&page=${page}`)
}

export function getGenres() {
  return request('/api/movies/genres')
}

export function discoverByGenre(genreId, page = 1) {
  return request(`/api/movies/discover?genreId=${genreId}&page=${page}`)
}

export function getMovieDetails(movieId) {
  return request(`/api/movies/${movieId}`)
}

export function compareMovies(firstId, secondId) {
  return request(`/api/movies/compare?firstId=${firstId}&secondId=${secondId}`)
}

export function registerUser(payload) {
  return request('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function loginUser(payload) {
  return request('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getCurrentUser() {
  return request('/api/auth/me')
}

export function getWatchlist() {
  return request('/api/watchlist')
}

export function addToWatchlist(movie) {
  return request('/api/watchlist', {
    method: 'POST',
    body: JSON.stringify({
      tmdbId: movie.id || movie.tmdbId,
      title: movie.title,
      overview: movie.overview || '',
      posterPath: movie.posterPath || '',
      backdropPath: movie.backdropPath || '',
      releaseDate: movie.releaseDate || '',
      rating: movie.rating ?? 0,
      language: movie.language || '',
      watched: false,
    }),
  })
}

export function updateWatchedStatus(tmdbId, watched) {
  return request(`/api/watchlist/${tmdbId}?watched=${watched}`, {
    method: 'PATCH',
  })
}

export function removeFromWatchlist(tmdbId) {
  return request(`/api/watchlist/${tmdbId}`, {
    method: 'DELETE',
  })
}

export function getMovieReviews(tmdbId) {
  return request(`/api/reviews/movie/${tmdbId}`)
}

export function saveMovieReview(payload) {
  return request('/api/reviews', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function deleteMovieReview(reviewId) {
  return request(`/api/reviews/${reviewId}`, {
    method: 'DELETE',
  })
}
