function Navbar({
  activeTab,
  onTabChange,
  searchInput,
  onSearchInputChange,
  onSearchSubmit,
  onClearSearch,
  watchlistCount,
  compareCount,
  user,
  onOpenAuth,
  onLogout,
}) {
  function handleSubmit(event) {
    event.preventDefault()
    onSearchSubmit(searchInput.trim())
  }

  function handleClear() {
    onSearchInputChange('')
    onClearSearch()
  }

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <div className="navbar-left">
          <button
            type="button"
            className="brand"
            onClick={() => {
              onSearchInputChange('')
              onTabChange('discover')
              onClearSearch()
            }}
          >
            <span className="brand-mark" aria-hidden="true">
              ▶
            </span>
            <span className="brand-name">MovieExplorer</span>
          </button>

          <nav className="nav-links" aria-label="Primary navigation">
            <button
              type="button"
              className={`nav-link ${activeTab === 'discover' ? 'active' : ''}`}
              onClick={() => onTabChange('discover')}
            >
              Discover
            </button>
            <button
              type="button"
              className={`nav-link ${activeTab === 'watchlist' ? 'active' : ''}`}
              onClick={() => onTabChange('watchlist')}
            >
              Watchlist
              {user && watchlistCount > 0 && (
                <span className="nav-badge">{watchlistCount}</span>
              )}
            </button>
            <button
              type="button"
              className={`nav-link ${activeTab === 'compare' ? 'active' : ''}`}
              onClick={() => onTabChange('compare')}
            >
              Compare
              {compareCount > 0 && (
                <span className="nav-badge nav-badge-muted">{compareCount}/2</span>
              )}
            </button>
          </nav>
        </div>

        <form className="search-form" onSubmit={handleSubmit} role="search">
          <input
            type="search"
            className="search-input"
            placeholder="Search movies by title..."
            value={searchInput}
            onChange={(e) => onSearchInputChange(e.target.value)}
            aria-label="Search movies"
          />
          {searchInput && (
            <button
              type="button"
              className="search-clear"
              onClick={handleClear}
              aria-label="Clear search"
            >
              ×
            </button>
          )}
          <button type="submit" className="btn btn-primary search-submit">
            Search
          </button>
        </form>

        <div className="navbar-right">
          {user ? (
            <div className="user-menu">
              <span className="user-pill" title={user.email}>
                {user.username}
              </span>
              <button type="button" className="btn btn-ghost" onClick={onLogout}>
                Sign Out
              </button>
            </div>
          ) : (
            <button type="button" className="btn btn-outline" onClick={onOpenAuth}>
              Sign In
            </button>
          )}
        </div>
      </div>
    </header>
  )
}

export default Navbar
