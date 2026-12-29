import { useState } from 'react'
import { TMDB_IMAGE_BASE } from '../api/movieApi'

function WatchlistView({
  user,
  items,
  loading,
  onSelectMovie,
  onToggleWatched,
  onRemove,
  onOpenAuth,
  onGoDiscover,
}) {
  const [filter, setFilter] = useState('all')

  if (!user) {
    return (
      <section className="empty-panel">
        <h2>Your Personal Watchlist</h2>
        <p>Sign in or create a free account to save movies and track what you have watched.</p>
        <button type="button" className="btn btn-primary" onClick={onOpenAuth}>
          Sign In / Register
        </button>
      </section>
    )
  }

  const watchedCount = items.filter((item) => item.watched).length
  const pendingCount = items.length - watchedCount

  const visibleItems = items.filter((item) => {
    if (filter === 'watched') {
      return item.watched
    }
    if (filter === 'pending') {
      return !item.watched
    }
    return true
  })

  return (
    <section className="watchlist-section">
      <div className="section-header">
        <div>
          <h1 className="page-title">My Watchlist</h1>
          <p className="page-subtitle">
            {items.length} saved · {pendingCount} to watch · {watchedCount} watched
          </p>
        </div>

        <div className="filter-pills">
          <button
            type="button"
            className={`pill ${filter === 'all' ? 'active' : ''}`}
            onClick={() => setFilter('all')}
          >
            All ({items.length})
          </button>
          <button
            type="button"
            className={`pill ${filter === 'pending' ? 'active' : ''}`}
            onClick={() => setFilter('pending')}
          >
            Want to Watch ({pendingCount})
          </button>
          <button
            type="button"
            className={`pill ${filter === 'watched' ? 'active' : ''}`}
            onClick={() => setFilter('watched')}
          >
            Watched ({watchedCount})
          </button>
        </div>
      </div>

      {loading ? (
        <div className="empty-panel">
          <p>Loading your watchlist...</p>
        </div>
      ) : visibleItems.length === 0 ? (
        <div className="empty-panel">
          <h2>No movies here yet</h2>
          <p>Browse Trending or Top Rated movies and click + to add them to your watchlist.</p>
          <button type="button" className="btn btn-primary" onClick={onGoDiscover}>
            Browse Movies
          </button>
        </div>
      ) : (
        <div className="watchlist-grid">
          {visibleItems.map((item) => {
            const posterUrl = item.posterPath ? `${TMDB_IMAGE_BASE}/w342${item.posterPath}` : ''
            const year = item.releaseDate ? item.releaseDate.slice(0, 4) : 'TBA'
            const ratingText = typeof item.rating === 'number' ? item.rating.toFixed(1) : 'N/A'

            return (
              <article key={item.id} className="watchlist-card">
                <button
                  type="button"
                  className="watchlist-poster-btn"
                  onClick={() => onSelectMovie(item.tmdbId)}
                >
                  {posterUrl ? (
                    <img src={posterUrl} alt={`${item.title} poster`} className="watchlist-poster" />
                  ) : (
                    <div className="watchlist-poster-fallback">No Image</div>
                  )}
                </button>

                <div className="watchlist-info">
                  <button
                    type="button"
                    className="watchlist-title-btn"
                    onClick={() => onSelectMovie(item.tmdbId)}
                  >
                    {item.title}
                  </button>
                  <div className="watchlist-meta">
                    <span>{year}</span>
                    <span>★ {ratingText}</span>
                    {item.language && <span>{item.language.toUpperCase()}</span>}
                  </div>
                  {item.overview && (
                    <p className="watchlist-overview">{item.overview}</p>
                  )}

                  <div className="watchlist-actions">
                    <button
                      type="button"
                      className={`btn btn-sm ${item.watched ? 'btn-success' : 'btn-outline'}`}
                      onClick={() => onToggleWatched(item.tmdbId, !item.watched)}
                    >
                      {item.watched ? '✓ Watched' : 'Mark Watched'}
                    </button>
                    <button
                      type="button"
                      className="btn btn-sm btn-danger-ghost"
                      onClick={() => onRemove(item.tmdbId)}
                    >
                      Remove
                    </button>
                  </div>
                </div>
              </article>
            )
          })}
        </div>
      )}
    </section>
  )
}

export default WatchlistView
