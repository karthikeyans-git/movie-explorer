import { useEffect, useState } from 'react'
import { loginUser, registerUser } from '../api/movieApi'

function AuthModal({ onClose, onSuccess }) {
  const [mode, setMode] = useState('login')
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [usernameOrEmail, setUsernameOrEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') {
        onClose()
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose])

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setFieldErrors(null)
    setSubmitting(true)

    try {
      let data
      if (mode === 'register') {
        data = await registerUser({ username, email, password })
      } else {
        data = await loginUser({ usernameOrEmail, password })
      }
      onSuccess(data)
    } catch (err) {
      setError(err.message || 'Authentication failed')
      setFieldErrors(err.fieldErrors || null)
    } finally {
      setSubmitting(false)
    }
  }

  function switchMode(nextMode) {
    setMode(nextMode)
    setError('')
    setFieldErrors(null)
  }

  return (
    <div
      className="modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-labelledby="auth-modal-title"
      onClick={(e) => {
        if (e.target === e.currentTarget) {
          onClose()
        }
      }}
    >
      <div className="modal-card auth-modal">
        <button
          type="button"
          className="modal-close-btn"
          onClick={onClose}
          aria-label="Close sign in dialog"
        >
          ×
        </button>

        <h2 id="auth-modal-title" className="auth-title">
          {mode === 'login' ? 'Sign In to MovieExplorer' : 'Create Your Account'}
        </h2>
        <p className="auth-subtitle">
          {mode === 'login'
            ? 'Access your personal watchlist and movie reviews.'
            : 'Save movies to watch later and share your ratings.'}
        </p>

        <div className="auth-tabs">
          <button
            type="button"
            className={`auth-tab ${mode === 'login' ? 'active' : ''}`}
            onClick={() => switchMode('login')}
          >
            Sign In
          </button>
          <button
            type="button"
            className={`auth-tab ${mode === 'register' ? 'active' : ''}`}
            onClick={() => switchMode('register')}
          >
            Create Account
          </button>
        </div>

        {error && <div className="alert-error">{error}</div>}

        <form className="auth-form" onSubmit={handleSubmit}>
          {mode === 'register' ? (
            <>
              <label className="field-label">
                Username
                <input
                  type="text"
                  className="field-input"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  placeholder="karthik"
                  required
                  minLength={3}
                  maxLength={50}
                />
                {fieldErrors?.username && (
                  <span className="field-error">{fieldErrors.username}</span>
                )}
              </label>

              <label className="field-label">
                Email
                <input
                  type="email"
                  className="field-input"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@example.com"
                  required
                />
                {fieldErrors?.email && (
                  <span className="field-error">{fieldErrors.email}</span>
                )}
              </label>
            </>
          ) : (
            <label className="field-label">
              Username or Email
              <input
                type="text"
                className="field-input"
                value={usernameOrEmail}
                onChange={(e) => setUsernameOrEmail(e.target.value)}
                placeholder="Enter username or email"
                required
              />
              {fieldErrors?.usernameOrEmail && (
                <span className="field-error">{fieldErrors.usernameOrEmail}</span>
              )}
            </label>
          )}

          <label className="field-label">
            Password
            <input
              type="password"
              className="field-input"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="At least 6 characters"
              required
              minLength={mode === 'register' ? 6 : 1}
            />
            {fieldErrors?.password && (
              <span className="field-error">{fieldErrors.password}</span>
            )}
          </label>

          <button type="submit" className="btn btn-primary auth-submit" disabled={submitting}>
            {submitting
              ? 'Please wait...'
              : mode === 'login'
                ? 'Sign In'
                : 'Create Account'}
          </button>
        </form>
      </div>
    </div>
  )
}

export default AuthModal
