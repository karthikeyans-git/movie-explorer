import { useEffect, useState } from 'react'
import { TMDB_IMAGE_BASE, compareMovies, searchMovies } from '../api/movieApi'

function SlotPicker({ label, movie, quickPicks, otherMovieId, onPick, onClear }) {
  const [query, setQuery] = useState('')
  const [results, setResults] = useState([])
  const [searching, setSearching] = useState(false)
  const [searchError, setSearchError] = useState('')

  async function handleSearch(event) {
    event.preventDefault()
    const trimmed = query.trim()
    if (!trimmed) {
      return
    }
    setSearching(true)
    setSearchError('')
    try {
      const data = await searchMovies(trimmed, 1)
      const filtered = (data?.results || []).filter((item) => item.id !== otherMovieId)
      setResults(filtered.slice(0, 5))
    } catch (err) {
      setSearchError(err.message || 'Search failed')
    } finally {
      setSearching(false)
    }
  }

  if (movie) {
    const posterUrl = movie.posterPath ? `${TMDB_IMAGE_BASE}/w185${movie.posterPath}` : ''
    const year = movie.releaseDate ? movie.releaseDate.slice(0, 4) : 'TBA'

    return (
      <div className="compare-slot filled">
        <div className="compare-slot-header">
          <span className="slot-label">{label}</span>
          <button type="button" className="btn btn-sm btn-ghost" onClick={onClear}>
            Change
          </button>
        </div>
        <div className="compare-slot-movie">
          {posterUrl ? (
            <img src={posterUrl} alt={movie.title} className="slot-poster" />
          ) : (
            <div className="slot-poster-fallback">No Image</div>
          )}
          <div className="slot-movie-info">
            <h3>{movie.title}</h3>
            <p>
              {year} · ★ {typeof movie.rating === 'number' ? movie.rating.toFixed(1) : 'N/A'}
            </p>
          </div>
        </div>
      </div>
    )
  }

  const availablePicks = quickPicks
    .filter((item) => (item.id || item.tmdbId) !== otherMovieId)
    .slice(0, 5)

  return (
    <div className="compare-slot">
      <div className="compare-slot-header">
        <span className="slot-label">{label}</span>
      </div>

      <form className="slot-search-form" onSubmit={handleSearch}>
        <input
          type="search"
          className="field-input"
          placeholder="Search movie to compare..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        <button type="submit" className="btn btn-primary btn-sm" disabled={searching}>
          {searching ? '...' : 'Find'}
        </button>
      </form>

      {searchError && <p className="field-error">{searchError}</p>}

      {results.length > 0 && (
        <div className="slot-suggestions">
          {results.map((item) => (
            <button
              key={item.id}
              type="button"
              className="slot-suggestion-item"
              onClick={() => {
                onPick(item)
                setResults([])
                setQuery('')
              }}
            >
              <span>{item.title}</span>
              <span className="slot-year">
                {item.releaseDate ? item.releaseDate.slice(0, 4) : 'TBA'}
              </span>
            </button>
          ))}
        </div>
      )}

      {results.length === 0 && availablePicks.length > 0 && (
        <div className="slot-quick-picks">
          <span className="slot-hint">Quick picks:</span>
          <div className="slot-chips">
            {availablePicks.map((item) => {
              const id = item.id || item.tmdbId
              return (
                <button
                  key={id}
                  type="button"
                  className="genre-btn"
                  onClick={() => onPick({ ...item, id })}
                >
                  {item.title}
                </button>
              )
            })}
          </div>
        </div>
      )}
    </div>
  )
}

function CompareView({
  compareList,
  quickPicks,
  onSetSlot,
  onClearSlot,
  onSwap,
  onClearAll,
  onSelectMovie,
}) {
  const firstSlot = compareList[0] || null
  const secondSlot = compareList[1] || null
  const compareKey =
    firstSlot && secondSlot ? `${firstSlot.id}|${secondSlot.id}` : ''

  const [compareState, setCompareState] = useState({
    key: '',
    data: null,
    error: '',
  })

  useEffect(() => {
    if (!compareKey) {
      return undefined
    }

    let active = true
    compareMovies(firstSlot.id, secondSlot.id)
      .then((result) => {
        if (active) {
          setCompareState({ key: compareKey, data: result, error: '' })
        }
      })
      .catch((err) => {
        if (active) {
          setCompareState({
            key: compareKey,
            data: null,
            error: err.message || 'Unable to compare movies',
          })
        }
      })

    return () => {
      active = false
    }
  }, [compareKey, firstSlot, secondSlot])

  const loading = Boolean(compareKey) && compareState.key !== compareKey
  const comparison = compareState.key === compareKey ? compareState.data : null
  const error = compareState.key === compareKey ? compareState.error : ''

  const first = comparison?.firstMovie
  const second = comparison?.secondMovie

  const firstRating = typeof first?.rating === 'number' ? first.rating : 0
  const secondRating = typeof second?.rating === 'number' ? second.rating : 0
  const firstRuntime = first?.runtime || 0
  const secondRuntime = second?.runtime || 0

  return (
    <section className="compare-section">
      <div className="section-header">
        <div>
          <h1 className="page-title">Compare 2 Movies</h1>
          <p className="page-subtitle">
            Pick any two movies to compare ratings, runtime, shared genres, shared cast, and community reviews.
          </p>
        </div>

        {(firstSlot || secondSlot) && (
          <div className="compare-header-actions">
            {firstSlot && secondSlot && (
              <button type="button" className="btn btn-outline btn-sm" onClick={onSwap}>
                ⇄ Swap
              </button>
            )}
            <button type="button" className="btn btn-ghost btn-sm" onClick={onClearAll}>
              Clear Both
            </button>
          </div>
        )}
      </div>

      <div className="compare-pickers">
        <SlotPicker
          label="Movie A"
          movie={firstSlot}
          quickPicks={quickPicks}
          otherMovieId={secondSlot?.id}
          onPick={(movie) => onSetSlot(0, movie)}
          onClear={() => onClearSlot(0)}
        />

        <div className="compare-vs-divider" aria-hidden="true">
          VS
        </div>

        <SlotPicker
          label="Movie B"
          movie={secondSlot}
          quickPicks={quickPicks}
          otherMovieId={firstSlot?.id}
          onPick={(movie) => onSetSlot(1, movie)}
          onClear={() => onClearSlot(1)}
        />
      </div>

      {!compareKey && (
        <div className="empty-panel">
          <h2>Select Two Movies to Compare</h2>
          <p>
            Search above, click a quick pick, or press <strong>VS</strong> on any movie card in Discover.
          </p>
        </div>
      )}

      {loading && (
        <div className="empty-panel">
          <p>Analyzing both movies...</p>
        </div>
      )}

      {!loading && error && (
        <div className="empty-panel">
          <h2>Comparison unavailable</h2>
          <p>{error}</p>
        </div>
      )}

      {!loading && comparison && first && second && (
        <div className="compare-results">
          <div className="dna-banner">
            <div className="dna-score-ring">
              <span className="dna-score-value">{comparison.compatibilityScore}%</span>
              <span className="dna-score-label">DNA Match</span>
            </div>

            <div className="dna-summary">
              <h2>Comparison Breakdown</h2>
              <p>{comparison.comparisonSummary}</p>

              <div className="dna-tags">
                {comparison.sharedGenres && comparison.sharedGenres.length > 0 ? (
                  comparison.sharedGenres.map((genre) => (
                    <span key={genre} className="genre-chip shared">
                      Shared: {genre}
                    </span>
                  ))
                ) : (
                  <span className="genre-chip">No shared genres</span>
                )}
              </div>
            </div>
          </div>

          <div className="compare-heroes">
            {[first, second].map((movie) => {
              const posterUrl = movie.posterPath
                ? `${TMDB_IMAGE_BASE}/w342${movie.posterPath}`
                : ''
              return (
                <article key={movie.id} className="compare-hero-card">
                  {posterUrl ? (
                    <img src={posterUrl} alt={movie.title} className="compare-hero-poster" />
                  ) : (
                    <div className="watchlist-poster-fallback">No Image</div>
                  )}
                  <div className="compare-hero-info">
                    <h3>{movie.title}</h3>
                    {movie.tagline && <p className="compare-tagline">{movie.tagline}</p>}
                    <p className="compare-overview">
                      {movie.overview || 'No overview available.'}
                    </p>
                    <button
                      type="button"
                      className="btn btn-sm btn-outline"
                      onClick={() => onSelectMovie(movie.id)}
                    >
                      Open Full Details
                    </button>
                  </div>
                </article>
              )
            })}
          </div>

          <div className="compare-table">
            <div className="compare-row">
              <div className={`compare-cell ${firstRating > secondRating ? 'winner' : ''}`}>
                <strong>★ {firstRating.toFixed(1)}</strong> / 10
              </div>
              <div className="compare-metric">TMDB Rating</div>
              <div className={`compare-cell ${secondRating > firstRating ? 'winner' : ''}`}>
                <strong>★ {secondRating.toFixed(1)}</strong> / 10
              </div>
            </div>

            <div className="compare-row">
              <div className="compare-cell">
                {comparison.firstCommunityRating != null
                  ? `★ ${comparison.firstCommunityRating}/10 (${comparison.firstReviewCount})`
                  : 'No community reviews'}
              </div>
              <div className="compare-metric">Community Reviews</div>
              <div className="compare-cell">
                {comparison.secondCommunityRating != null
                  ? `★ ${comparison.secondCommunityRating}/10 (${comparison.secondReviewCount})`
                  : 'No community reviews'}
              </div>
            </div>

            <div className="compare-row">
              <div className={`compare-cell ${firstRuntime > secondRuntime ? 'winner' : ''}`}>
                {firstRuntime > 0 ? `${firstRuntime} min` : 'N/A'}
              </div>
              <div className="compare-metric">
                Runtime
                {comparison.runtimeDifferenceMinutes > 0 && (
                  <span className="metric-sub">
                    Δ {comparison.runtimeDifferenceMinutes} min
                  </span>
                )}
              </div>
              <div className={`compare-cell ${secondRuntime > firstRuntime ? 'winner' : ''}`}>
                {secondRuntime > 0 ? `${secondRuntime} min` : 'N/A'}
              </div>
            </div>

            <div className="compare-row">
              <div className="compare-cell">{first.releaseDate || 'TBA'}</div>
              <div className="compare-metric">
                Release Date
                {comparison.newerMovieTitle && comparison.newerMovieTitle !== 'N/A' && (
                  <span className="metric-sub">Newer: {comparison.newerMovieTitle}</span>
                )}
              </div>
              <div className="compare-cell">{second.releaseDate || 'TBA'}</div>
            </div>

            <div className="compare-row">
              <div
                className={`compare-cell ${first.voteCount > second.voteCount ? 'winner' : ''}`}
              >
                {first.voteCount.toLocaleString()} votes
              </div>
              <div className="compare-metric">Popularity (Votes)</div>
              <div
                className={`compare-cell ${second.voteCount > first.voteCount ? 'winner' : ''}`}
              >
                {second.voteCount.toLocaleString()} votes
              </div>
            </div>

            <div className="compare-row">
              <div className="compare-cell">
                {(first.genres || []).map((g) => g.name).join(', ') || '—'}
              </div>
              <div className="compare-metric">Genres</div>
              <div className="compare-cell">
                {(second.genres || []).map((g) => g.name).join(', ') || '—'}
              </div>
            </div>

            <div className="compare-row">
              <div className="compare-cell">
                {(first.cast || [])
                  .slice(0, 4)
                  .map((c) => c.name)
                  .join(', ') || '—'}
              </div>
              <div className="compare-metric">Top Cast</div>
              <div className="compare-cell">
                {(second.cast || [])
                  .slice(0, 4)
                  .map((c) => c.name)
                  .join(', ') || '—'}
              </div>
            </div>
          </div>

          {comparison.sharedCast && comparison.sharedCast.length > 0 && (
            <div className="shared-cast-box">
              <h3>Shared Cast ({comparison.sharedCast.length})</h3>
              <div className="cast-list">
                {comparison.sharedCast.map((member) => (
                  <div key={member.id} className="cast-card">
                    {member.profilePath ? (
                      <img
                        src={`${TMDB_IMAGE_BASE}/w185${member.profilePath}`}
                        alt={member.name}
                        className="cast-avatar"
                      />
                    ) : (
                      <div className="cast-avatar-fallback">
                        {member.name.slice(0, 2).toUpperCase()}
                      </div>
                    )}
                    <div className="cast-info">
                      <span className="cast-name">{member.name}</span>
                      <span className="cast-role">Appears in both movies</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </section>
  )
}

export default CompareView
