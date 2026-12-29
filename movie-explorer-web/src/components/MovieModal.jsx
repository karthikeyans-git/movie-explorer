import { useEffect, useState } from 'react'
import {
  TMDB_IMAGE_BASE,
  deleteMovieReview,
  getMovieDetails,
  getMovieReviews,
  saveMovieReview,
} from '../api/movieApi'

function MovieModal({
  movieId,
  user,
  watchlistItem,
  inCompare,
  onClose,
  onToggleWatchlist,
  onToggleWatched,
  onToggleCompare,
  onOpenAuth,
}) {
  const [movie, setMovie] = useState(null)
  const [reviews, setReviews] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [showTrailer, setShowTrailer] = useState(false)

  const [reviewRating, setReviewRating] = useState(8)
  const [reviewComment, setReviewComment] = useState('')
  const [reviewError, setReviewError] = useState('')
  const [savingReview, setSavingReview] = useState(false)

  useEffect(() => {
    let active = true

    Promise.all([getMovieDetails(movieId), getMovieReviews(movieId)])
      .then(([details, movieReviews]) => {
        if (!active) {
          return
        }
        setMovie(details)
        setReviews(movieReviews || [])

        if (user && movieReviews) {
          const mine = movieReviews.find((r) => r.userId === user.id)
          if (mine) {
            setReviewRating(mine.rating)
            setReviewComment(mine.comment)
          } else {
            setReviewRating(8)
            setReviewComment('')
          }
        }
      })
      .catch((err) => {
        if (active) {
          setError(err.message || 'Unable to load movie details')
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false)
        }
      })

    return () => {
      active = false
    }
  }, [movieId, user])

  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') {
        onClose()
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose])

  async function handleReviewSubmit(event) {
    event.preventDefault()
    if (!movie) {
      return
    }
    setReviewError('')
    setSavingReview(true)

    try {
      const saved = await saveMovieReview({
        tmdbId: movie.id,
        movieTitle: movie.title,
        rating: Number(reviewRating),
        comment: reviewComment,
      })

      setReviews((prev) => {
        const filtered = prev.filter((item) => item.id !== saved.id)
        return [saved, ...filtered]
      })
    } catch (err) {
      setReviewError(err.message || 'Could not save review')
    } finally {
      setSavingReview(false)
    }
  }

  async function handleDeleteReview(reviewId) {
    try {
      await deleteMovieReview(reviewId)
      setReviews((prev) => prev.filter((item) => item.id !== reviewId))
      setReviewComment('')
      setReviewRating(8)
    } catch (err) {
      setReviewError(err.message || 'Could not delete review')
    }
  }

  const backdropUrl = movie?.backdropPath
    ? `${TMDB_IMAGE_BASE}/w1280${movie.backdropPath}`
    : ''
  const posterUrl = movie?.posterPath
    ? `${TMDB_IMAGE_BASE}/w500${movie.posterPath}`
    : ''

  return (
    <div
      className="modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-label={movie ? movie.title : 'Movie details'}
      onClick={(e) => {
        if (e.target === e.currentTarget) {
          onClose()
        }
      }}
    >
      <div className="modal-card movie-detail-modal">
        <button
          type="button"
          className="modal-close-btn"
          onClick={onClose}
          aria-label="Close movie details"
        >
          ×
        </button>

        {loading && (
          <div className="modal-loading">
            <p>Loading movie details...</p>
          </div>
        )}

        {!loading && error && (
          <div className="modal-loading">
            <p className="alert-error">{error}</p>
          </div>
        )}

        {!loading && movie && (
          <>
            <div
              className="detail-hero"
              style={
                backdropUrl
                  ? { backgroundImage: `url(${backdropUrl})` }
                  : undefined
              }
            >
              <div className="detail-hero-overlay" />
              <div className="detail-hero-content">
                {posterUrl && (
                  <img
                    src={posterUrl}
                    alt={`${movie.title} poster`}
                    className="detail-poster"
                  />
                )}
                <div className="detail-header-text">
                  <h2 className="detail-title">{movie.title}</h2>
                  {movie.tagline && (
                    <p className="detail-tagline">{movie.tagline}</p>
                  )}

                  <div className="detail-facts">
                    <span className="rating-pill">
                      ★ {typeof movie.rating === 'number' ? movie.rating.toFixed(1) : 'N/A'}
                    </span>
                    {movie.releaseDate && <span>{movie.releaseDate}</span>}
                    {movie.runtime > 0 && <span>{movie.runtime} min</span>}
                    {movie.language && <span>{movie.language.toUpperCase()}</span>}
                  </div>

                  {movie.genres && movie.genres.length > 0 && (
                    <div className="detail-genres">
                      {movie.genres.map((genre) => (
                        <span key={genre.id} className="genre-chip">
                          {genre.name}
                        </span>
                      ))}
                    </div>
                  )}

                  <div className="detail-actions">
                    <button
                      type="button"
                      className={`btn ${watchlistItem ? 'btn-outline' : 'btn-primary'}`}
                      onClick={() => onToggleWatchlist(movie)}
                    >
                      {watchlistItem ? '✓ In Watchlist (Remove)' : '+ Add to Watchlist'}
                    </button>

                    {watchlistItem && (
                      <button
                        type="button"
                        className={`btn ${watchlistItem.watched ? 'btn-success' : 'btn-outline'}`}
                        onClick={() =>
                          onToggleWatched(movie.id, !watchlistItem.watched)
                        }
                      >
                        {watchlistItem.watched ? '✓ Watched' : 'Mark as Watched'}
                      </button>
                    )}

                    {movie.trailerKey && (
                      <button
                        type="button"
                        className="btn btn-ghost"
                        onClick={() => setShowTrailer((prev) => !prev)}
                      >
                        {showTrailer ? 'Hide Trailer' : '▶ Watch Trailer'}
                      </button>
                    )}

                    <button
                      type="button"
                      className={`btn ${inCompare ? 'btn-success' : 'btn-outline'}`}
                      onClick={() => onToggleCompare(movie)}
                    >
                      {inCompare ? '✓ Selected for Compare' : 'VS Compare'}
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <div className="detail-body">
              {showTrailer && movie.trailerKey && (
                <div className="trailer-box">
                  <iframe
                    src={`https://www.youtube-nocookie.com/embed/${movie.trailerKey}`}
                    title={`${movie.title} trailer`}
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                    allowFullScreen
                  />
                </div>
              )}

              <section className="detail-section">
                <h3>Overview</h3>
                <p className="detail-overview">
                  {movie.overview || 'No overview available for this movie.'}
                </p>
              </section>

              {movie.cast && movie.cast.length > 0 && (
                <section className="detail-section">
                  <h3>Top Cast</h3>
                  <div className="cast-list">
                    {movie.cast.map((member) => (
                      <div key={member.id} className="cast-card">
                        {member.profilePath ? (
                          <img
                            src={`${TMDB_IMAGE_BASE}/w185${member.profilePath}`}
                            alt={member.name}
                            className="cast-avatar"
                            loading="lazy"
                          />
                        ) : (
                          <div className="cast-avatar-fallback">
                            {member.name.slice(0, 2).toUpperCase()}
                          </div>
                        )}
                        <div className="cast-info">
                          <span className="cast-name">{member.name}</span>
                          {member.character && (
                            <span className="cast-role">{member.character}</span>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                </section>
              )}

              <section className="detail-section">
                <h3>Community Reviews ({reviews.length})</h3>

                {user ? (
                  <form className="review-form" onSubmit={handleReviewSubmit}>
                    {reviewError && (
                      <div className="alert-error">{reviewError}</div>
                    )}
                    <div className="review-form-row">
                      <label className="review-rating-label">
                        Your Rating:
                        <select
                          className="review-select"
                          value={reviewRating}
                          onChange={(e) => setReviewRating(Number(e.target.value))}
                        >
                          {[10, 9, 8, 7, 6, 5, 4, 3, 2, 1].map((val) => (
                            <option key={val} value={val}>
                              ★ {val} / 10
                            </option>
                          ))}
                        </select>
                      </label>
                    </div>

                    <textarea
                      className="review-textarea"
                      rows={3}
                      placeholder="Write your thoughts about this movie..."
                      value={reviewComment}
                      onChange={(e) => setReviewComment(e.target.value)}
                      required
                      minLength={3}
                      maxLength={1000}
                    />

                    <div className="review-form-actions">
                      <button
                        type="submit"
                        className="btn btn-primary btn-sm"
                        disabled={savingReview}
                      >
                        {savingReview ? 'Saving...' : 'Post Review'}
                      </button>
                    </div>
                  </form>
                ) : (
                  <div className="review-signin-prompt">
                    <p>Sign in to rate and review this movie.</p>
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={onOpenAuth}
                    >
                      Sign In
                    </button>
                  </div>
                )}

                {reviews.length === 0 ? (
                  <p className="no-reviews">No community reviews yet. Be the first to review!</p>
                ) : (
                  <div className="reviews-list">
                    {reviews.map((review) => (
                      <div key={review.id} className="review-card">
                        <div className="review-card-top">
                          <div className="review-author">
                            <strong>{review.username}</strong>
                            <span className="review-score">★ {review.rating}/10</span>
                          </div>
                          {user && user.id === review.userId && (
                            <button
                              type="button"
                              className="btn btn-sm btn-danger-ghost"
                              onClick={() => handleDeleteReview(review.id)}
                            >
                              Delete
                            </button>
                          )}
                        </div>
                        <p className="review-text">{review.comment}</p>
                      </div>
                    ))}
                  </div>
                )}
              </section>
            </div>
          </>
        )}
      </div>
    </div>
  )
}

export default MovieModal
