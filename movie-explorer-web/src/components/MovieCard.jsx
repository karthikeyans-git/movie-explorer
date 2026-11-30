import { TMDB_IMAGE_BASE } from '../api/movieApi'

function MovieCard({
  movie,
  inWatchlist,
  inCompare,
  onSelect,
  onToggleWatchlist,
  onToggleCompare,
}) {
  const movieId = movie.id || movie.tmdbId
  const posterUrl = movie.posterPath ? `${TMDB_IMAGE_BASE}/w500${movie.posterPath}` : ''
  const year = movie.releaseDate ? movie.releaseDate.slice(0, 4) : 'TBA'
  const formattedRating = typeof movie.rating === 'number' ? movie.rating.toFixed(1) : 'N/A'

  return (
    <article className="movie-card">
      <button
        type="button"
        className="movie-card-trigger"
        onClick={() => onSelect(movieId)}
        aria-label={`View details for ${movie.title}`}
      >
        <div className="movie-poster-wrap">
          {posterUrl ? (
            <img
              src={posterUrl}
              alt={`${movie.title} poster`}
              className="movie-poster"
              loading="lazy"
            />
          ) : (
            <div className="movie-poster-fallback">
              <span>No Poster</span>
            </div>
          )}

          <span className="rating-badge" aria-label={`Rating ${formattedRating}`}>
            ★ {formattedRating}
          </span>
        </div>

        <div className="movie-card-body">
          <h3 className="movie-title" title={movie.title}>
            {movie.title}
          </h3>
          <div className="movie-meta">
            <span>{year}</span>
            {movie.language && (
              <span className="lang-tag">{movie.language.toUpperCase()}</span>
            )}
          </div>
        </div>
      </button>

      <button
        type="button"
        className={`compare-quick-btn ${inCompare ? 'selected' : ''}`}
        onClick={() => onToggleCompare(movie)}
        aria-label={inCompare ? `Remove ${movie.title} from comparison` : `Select ${movie.title} to compare`}
        title={inCompare ? 'Selected for Compare' : 'Add to Compare'}
      >
        {inCompare ? 'VS ✓' : 'VS'}
      </button>

      <button
        type="button"
        className={`watchlist-quick-btn ${inWatchlist ? 'saved' : ''}`}
        onClick={() => onToggleWatchlist(movie)}
        aria-label={inWatchlist ? `Remove ${movie.title} from watchlist` : `Add ${movie.title} to watchlist`}
        title={inWatchlist ? 'Saved in Watchlist' : 'Add to Watchlist'}
      >
        {inWatchlist ? '✓' : '+'}
      </button>
    </article>
  )
}

export default MovieCard
