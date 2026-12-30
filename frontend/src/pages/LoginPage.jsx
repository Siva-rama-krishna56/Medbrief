import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export default function LoginPage() {
  const { login, user, error } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  useEffect(() => {
    if (user) {
      navigate('/');
    }
  }, [user, navigate]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await login(email, password);
    } catch (err) {
      // Network-level errors only; API validation errors are handled by AuthContext
      console.error(err);
    }
  };

  return (
    <div className="auth-shell">
      <div className="auth-brand-panel">
        <div className="auth-brand-inner">
          <div className="auth-brand-logo">
            <span className="auth-brand-mark" aria-hidden="true">
              ✚
            </span>
            MedBrief
          </div>
          <h1 className="auth-brand-heading">Family health, all in one place.</h1>
          <p className="auth-brand-text">
            Securely organize your family's health records, profiles, and reminders in a
            simple, private workspace.
          </p>
          <div className="auth-features">
            <div className="auth-feature">
              <span className="auth-feature-icon" aria-hidden="true">
                👥
              </span>
              <span>Shared family health profiles</span>
            </div>
            <div className="auth-feature">
              <span className="auth-feature-icon" aria-hidden="true">
                📁
              </span>
              <span>Document organization and analysis</span>
            </div>
            <div className="auth-feature">
              <span className="auth-feature-icon" aria-hidden="true">
                ⏰
              </span>
              <span>Medicine reminders and rule-based alerts</span>
            </div>
          </div>
        </div>
      </div>

      <div className="auth-form-panel">
        <div className="auth-form-card">
          <h2 className="auth-form-title">Welcome back</h2>
          <p className="auth-form-subtitle">Sign in to your family health account.</p>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="auth-form">
            <div className="form-group">
              <label className="form-label" htmlFor="login-email">
                Email
              </label>
              <input
                id="login-email"
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="form-input"
                placeholder="you@example.com"
                autoComplete="email"
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="login-password">
                Password
              </label>
              <input
                id="login-password"
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="form-input"
                placeholder="Enter your password"
                autoComplete="current-password"
              />
            </div>

            <button type="submit" className="btn btn-primary btn-block">
              Sign in
            </button>
          </form>

          <p className="auth-footer">
            <a href="/forgot-password">Forgot password?</a>
          </p>
          <p className="auth-footer">
            New to MedBrief?{' '}
            <a href="/register">Create an account</a>
          </p>
        </div>
      </div>
    </div>
  );
}