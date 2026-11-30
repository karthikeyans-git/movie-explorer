import { useCallback, useEffect, useState } from 'react'
import {
  addToWatchlist,
  discoverByGenre,
  getCurrentUser,
  getGenres,
  getPopularMovies,
  getToken,
  getTopRatedMovies,
  getTrendingMovies,
  getWatchlist,
  removeFromWatchlist,
  searchMovies,
  setToken,
  updateWatchedStatus,
} from './api/movieApi'
import AuthModal from './components/AuthModal'
import CompareView from './components/CompareView'
import MovieCard from './components/MovieCard'
import MovieModal from './components/MovieModal'
import Navbar from './components/Navbar'
import WatchlistView from './components/WatchlistView'
import './App.css'

const CATEGORIES = [
  { id: 'trending', label: 'Trending' },
  { id: 'popular', label: 'Popular' },
  { id: 'top-rated', label: 'Top Rated' },
]

function normalizeMovieSummary(movie) {
  return {
    id: movie.id || movie.tmdbId,
    title: movie.title,
    posterPath: movie.posterPath || '',
    releaseDate: movie.releaseDate || '',
    rating: movie.rating,
  }
}

function App() {
  const [activeTab, setActiveTab] = useState('discover')
  const [category, setCategory] = useState('trending')
  const [selectedGenre, setSelectedGenre] = useState(null)
  const [searchInput, setSearchInput] = useState('')
  const [searchQuery, setSearchQuery] = useState('')
  const [page, setPage] = useState(1)

  const [fetchState, setFetchState] = useState({
    key: '',
    movies: [],
    totalPages: 1,
    totalResults: 0,
    error: '',
  })
  const [genres, setGenres] = useState([])

  const [user, setUser] = useState(null)
  const [watchlist, setWatchlist] = useState([])
  const [watchlistLoading, setWatchlistLoading] = useState(false)
  const [compareSlots, setCompareSlots] = useState([null, null])

  const [selectedMovieId, setSelectedMovieId] = useState(null)
  const [showAuthModal, setShowAuthModal] = useState(false)
  const [toast, setToast] = useState('')

  const requestKey = `${category}|${selectedGenre?.id || ''}|${searchQuery}|${page}`
  const loading = activeTab === 'discover' && fetchState.key !== requestKey
  const { movies, totalPages, totalResults, error } = fetchState

  const compareCount = (compareSlots[0] ? 1 : 0) + (compareSlots[1] ? 1 : 0)

  useEffect(() => {
    if (!toast) {
      return undefined
    }
    const timer = setTimeout(() => setToast(''), 3000)
    return () => clearTimeout(timer)
  }, [toast])

  const loadWatchlist = useCallback(async () => {
    if (!getToken()) {
      setWatchlist([])
      return
    }
    setWatchlistLoading(true)
    try {
      const items = await getWatchlist()
      setWatchlist(items || [])
    } catch {
      setWatchlist([])
    } finally {
      setWatchlistLoading(false)
    }
  }, [])

  useEffect(() => {
    getGenres()
      .then((list) => setGenres(list || []))
      .catch(() => setGenres([]))

    if (getToken()) {
      getCurrentUser()
        .then((profile) => {
          setUser(profile)
          loadWatchlist()
        })
        .catch(() => {
          setToken('')
          setUser(null)
        })
    }
  }, [loadWatchlist])

  useEffect(() => {
    if (activeTab !== 'discover') {
      return undefined
    }

    let active = true
    let requestPromise
    if (searchQuery) {
      requestPromise = searchMovies(searchQuery, page)
    } else if (selectedGenre) {
      requestPromise = discoverByGenre(selectedGenre.id, page)
    } else if (category === 'popular') {
      requestPromise = getPopularMovies(page)
    } else if (category === 'top-rated') {
      requestPromise = getTopRatedMovies(page)
    } else {
      requestPromise = getTrendingMovies(page)
    }

    requestPromise
      .then((data) => {
        if (!active) {
          return
        }
        setFetchState({
          key: requestKey,
          movies: data?.results || [],
          totalPages: Math.min(data?.totalPages || 1, 500),
          totalResults: data?.totalResults || 0,
          error: '',
        })
      })
      .catch((err) => {
        if (active) {
          setFetchState({
            key: requestKey,
            movies: [],
            totalPages: 1,
            totalResults: 0,
            error: err.message || 'Failed to load movies',
          })
        }
      })

    return () => {
      active = false
    }
  }, [activeTab, category, selectedGenre, searchQuery, page, requestKey])

  function handleCategoryChange(nextCategory) {
    setActiveTab('discover')
    setSearchInput('')
    setSearchQuery('')
    setSelectedGenre(null)
    setCategory(nextCategory)
    setPage(1)
  }

  function handleGenreSelect(genre) {
    setActiveTab('discover')
    setSearchInput('')
    setSearchQuery('')
    setSelectedGenre((prev) => (prev && prev.id === genre.id ? null : genre))
    setPage(1)
  }

  function handleSearchSubmit(query) {
    if (!query) {
      handleClearSearch()
      return
    }
    setActiveTab('discover')
    setSelectedGenre(null)
    setSearchQuery(query)
    setPage(1)
  }

  function handleClearSearch() {
    setSearchInput('')
    setSearchQuery('')
    setSelectedGenre(null)
    setPage(1)
  }

  function handleAuthSuccess(authData) {
    setToken(authData.token)
    setUser({
      id: authData.id,
      username: authData.username,
      email: authData.email,
      role: authData.role,
    })
    setShowAuthModal(false)
    loadWatchlist()
    setToast(`Welcome, ${authData.username}!`)
  }

  function handleLogout() {
    setToken('')
    setUser(null)
    setWatchlist([])
    setToast('Signed out')
  }

  function handleToggleCompare(movie) {
    const normalized = normalizeMovieSummary(movie)
    setCompareSlots(([first, second]) => {
      if (first?.id === normalized.id) {
        setToast(`Removed "${normalized.title}" from compare`)
        return [null, second]
      }
      if (second?.id === normalized.id) {
        setToast(`Removed "${normalized.title}" from compare`)
        return [first, null]
      }
      if (!first) {
        setToast(second ? '2 movies ready — click Compare Now!' : `Selected "${normalized.title}" (1/2)`)
        return [normalized, second]
      }
      setToast(`Ready to compare "${first.title}" vs "${normalized.title}"`)
      return [first, normalized]
    })
  }

  function handleSetCompareSlot(index, movie) {
    const normalized = normalizeMovieSummary(movie)
    setCompareSlots(([first, second]) =>
      index === 0 ? [normalized, second] : [first, normalized]
    )
  }

  function handleClearCompareSlot(index) {
    setCompareSlots(([first, second]) =>
      index === 0 ? [null, second] : [first, null]
    )
  }

  async function handleToggleWatchlist(movie) {
    if (!user) {
      setShowAuthModal(true)
      return
    }

    const movieId = movie.id || movie.tmdbId
    const existing = watchlist.find((item) => item.tmdbId === movieId)

    try {
      if (existing) {
        await removeFromWatchlist(movieId)
        setWatchlist((prev) => prev.filter((item) => item.tmdbId !== movieId))
        setToast(`Removed "${movie.title}" from watchlist`)
      } else {
        const added = await addToWatchlist(movie)
        setWatchlist((prev) => [added, ...prev])
        setToast(`Added "${movie.title}" to watchlist`)
      }
    } catch (err) {
      setToast(err.message || 'Watchlist action failed')
    }
  }

  async function handleToggleWatched(tmdbId, watched) {
    try {
      const updated = await updateWatchedStatus(tmdbId, watched)
      setWatchlist((prev) =>
        prev.map((item) => (item.tmdbId === tmdbId ? updated : item))
      )
      setToast(watched ? 'Marked as watched' : 'Moved back to want to watch')
    } catch (err) {
      setToast(err.message || 'Could not update status')
    }
  }

  async function handleRemoveFromWatchlist(tmdbId) {
    try {
      await removeFromWatchlist(tmdbId)
      setWatchlist((prev) => prev.filter((item) => item.tmdbId !== tmdbId))
      setToast('Removed from watchlist')
    } catch (err) {
      setToast(err.message || 'Could not remove movie')
    }
  }

  const activeHeading = searchQuery
    ? `Search results for "${searchQuery}"`
    : selectedGenre
      ? `${selectedGenre.name} Movies`
      : `${CATEGORIES.find((c) => c.id === category)?.label || 'Trending'} Movies`

  const selectedWatchlistItem = selectedMovieId
    ? watchlist.find((item) => item.tmdbId === selectedMovieId) || null
    : null

  const selectedInCompare = selectedMovieId
    ? compareSlots[0]?.id === selectedMovieId || compareSlots[1]?.id === selectedMovieId
    : false

  const quickPicks = movies.length > 0 ? movies : watchlist

  return (
    <div className="app-shell">
      <Navbar
        activeTab={activeTab}
        onTabChange={setActiveTab}
        searchInput={searchInput}
        onSearchInputChange={setSearchInput}
        onSearchSubmit={handleSearchSubmit}
        onClearSearch={handleClearSearch}
        watchlistCount={watchlist.length}
        compareCount={compareCount}
        user={user}
        onOpenAuth={() => setShowAuthModal(true)}
        onLogout={handleLogout}
      />

      <main className="main-content">
        {activeTab === 'watchlist' ? (
          <WatchlistView
            user={user}
            items={watchlist}
            loading={watchlistLoading}
            onSelectMovie={setSelectedMovieId}
            onToggleWatched={handleToggleWatched}
            onRemove={handleRemoveFromWatchlist}
            onOpenAuth={() => setShowAuthModal(true)}
            onGoDiscover={() => setActiveTab('discover')}
          />
        ) : activeTab === 'compare' ? (
          <CompareView
            compareList={compareSlots}
            quickPicks={quickPicks}
            onSetSlot={handleSetCompareSlot}
            onClearSlot={handleClearCompareSlot}
            onSwap={() => setCompareSlots(([a, b]) => [b, a])}
            onClearAll={() => setCompareSlots([null, null])}
            onSelectMovie={setSelectedMovieId}
          />
        ) : (
          <>
            <section className="discover-controls">
              <div className="section-header">
                <div>
                  <h1 className="page-title">{activeHeading}</h1>
                  {!loading && !error && (
                    <p className="page-subtitle">
                      {totalResults.toLocaleString()} movies found · Page {page} of {totalPages}
                    </p>
                  )}
                </div>

                <div className="category-tabs" role="tablist" aria-label="Movie categories">
                  {CATEGORIES.map((item) => (
                    <button
                      key={item.id}
                      type="button"
                      role="tab"
                      aria-selected={!searchQuery && !selectedGenre && category === item.id}
                      className={`pill ${
                        !searchQuery && !selectedGenre && category === item.id ? 'active' : ''
                      }`}
                      onClick={() => handleCategoryChange(item.id)}
                    >
                      {item.label}
                    </button>
                  ))}
                </div>
              </div>

              {genres.length > 0 && (
                <div className="genre-strip" aria-label="Filter by genre">
                  <button
                    type="button"
                    className={`genre-btn ${!selectedGenre && !searchQuery ? 'active' : ''}`}
                    onClick={() => {
                      setSearchInput('')
                      setSearchQuery('')
                      setSelectedGenre(null)
                      setPage(1)
                    }}
                  >
                    All Genres
                  </button>
                  {genres.map((genre) => (
                    <button
                      key={genre.id}
                      type="button"
                      className={`genre-btn ${selectedGenre?.id === genre.id ? 'active' : ''}`}
                      onClick={() => handleGenreSelect(genre)}
                    >
                      {genre.name}
                    </button>
                  ))}
                </div>
              )}

              {(searchQuery || selectedGenre) && (
                <div className="active-filter-bar">
                  <span>
                    Showing:{' '}
                    <strong>
                      {searchQuery ? `"${searchQuery}"` : selectedGenre.name}
                    </strong>
                  </span>
                  <button
                    type="button"
                    className="btn btn-sm btn-ghost"
                    onClick={handleClearSearch}
                  >
                    Clear filter
                  </button>
                </div>
              )}
            </section>

            {error && (
              <div className="empty-panel">
                <h2>Could not load movies</h2>
                <p>{error}</p>
              </div>
            )}

            {!error && loading && (
              <div className="movies-grid" aria-label="Loading movies">
                {Array.from({ length: 10 }).map((_, index) => (
                  <div key={index} className="movie-skeleton" />
                ))}
              </div>
            )}

            {!error && !loading && movies.length === 0 && (
              <div className="empty-panel">
                <h2>No movies matched</h2>
                <p>Try another search term or switch back to Trending movies.</p>
                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={handleClearSearch}
                >
                  Back to Trending
                </button>
              </div>
            )}

            {!error && !loading && movies.length > 0 && (
              <>
                <div className="movies-grid">
                  {movies.map((movie) => (
                    <MovieCard
                      key={movie.id}
                      movie={movie}
                      inWatchlist={watchlist.some((w) => w.tmdbId === movie.id)}
                      inCompare={
                        compareSlots[0]?.id === movie.id ||
                        compareSlots[1]?.id === movie.id
                      }
                      onSelect={setSelectedMovieId}
                      onToggleWatchlist={handleToggleWatchlist}
                      onToggleCompare={handleToggleCompare}
                    />
                  ))}
                </div>

                {totalPages > 1 && (
                  <nav className="pagination" aria-label="Movie pages">
                    <button
                      type="button"
                      className="btn btn-outline"
                      disabled={page <= 1}
                      onClick={() => {
                        setPage((p) => Math.max(1, p - 1))
                        window.scrollTo({ top: 0, behavior: 'smooth' })
                      }}
                    >
                      ← Previous
                    </button>
                    <span className="pagination-info">
                      Page {page} of {totalPages}
                    </span>
                    <button
                      type="button"
                      className="btn btn-outline"
                      disabled={page >= totalPages}
                      onClick={() => {
                        setPage((p) => Math.min(totalPages, p + 1))
                        window.scrollTo({ top: 0, behavior: 'smooth' })
                      }}
                    >
                      Next →
                    </button>
                  </nav>
                )}
              </>
            )}
          </>
        )}
      </main>

      {compareCount > 0 && activeTab !== 'compare' && (
        <div className="compare-tray" role="region" aria-label="Compare tray">
          <div className="compare-tray-items">
            <span className="compare-tray-chip">
              {compareSlots[0] ? compareSlots[0].title : 'Pick Movie A'}
            </span>
            <span className="compare-tray-vs">VS</span>
            <span className="compare-tray-chip">
              {compareSlots[1] ? compareSlots[1].title : 'Pick Movie B'}
            </span>
          </div>
          <div className="compare-tray-actions">
            <button
              type="button"
              className="btn btn-primary btn-sm"
              onClick={() => setActiveTab('compare')}
            >
              {compareCount === 2 ? 'Compare Now' : 'Open Compare'}
            </button>
            <button
              type="button"
              className="btn btn-ghost btn-sm"
              onClick={() => setCompareSlots([null, null])}
            >
              Clear
            </button>
          </div>
        </div>
      )}

      <footer className="footer">
        <p>MovieExplorer · Spring Boot, MySQL &amp; React · Data powered by TMDB</p>
      </footer>

      {selectedMovieId && (
        <MovieModal
          key={selectedMovieId}
          movieId={selectedMovieId}
          user={user}
          watchlistItem={selectedWatchlistItem}
          inCompare={selectedInCompare}
          onClose={() => setSelectedMovieId(null)}
          onToggleWatchlist={handleToggleWatchlist}
          onToggleWatched={handleToggleWatched}
          onToggleCompare={handleToggleCompare}
          onOpenAuth={() => setShowAuthModal(true)}
        />
      )}

      {showAuthModal && (
        <AuthModal
          onClose={() => setShowAuthModal(false)}
          onSuccess={handleAuthSuccess}
        />
      )}

      {toast && (
        <div className="toast" role="status" aria-live="polite">
          {toast}
        </div>
      )}
    </div>
  )
}

export default App
