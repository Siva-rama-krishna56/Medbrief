import { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await register(fullName, email, password);
      navigate('/');
    } catch (err) {
      // Network-level errors only; API validation errors are handled by AuthContext
      setError(err.message || 'Registration failed');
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
          <h1 className="auth-brand-heading">Start caring for your family.</h1>
          <p className="auth-brand-text">
            Create a free account to organize health records, profiles, and reminders for
            everyone you care about.
          </p>
          <div className="auth-features">
            <div className="auth-feature">
              <span className="auth-feature-icon" aria-hidden="true">
                ✨
              </span>
              <span>Private, family-managed health profiles</span>
            </div>
            <div className="auth-feature">
              <span className="auth-feature-icon" aria-hidden="true">
                📋
              </span>
              <span>Simple tools to add and manage members</span>
            </div>
            <div className="auth-feature">
              <span className="auth-feature-icon" aria-hidden="true">
                🔒
              </span>
              <span>Your data stays within your family workspace</span>
            </div>
          </div>
        </div>
      </div>

      <div className="auth-form-panel">
        <div className="auth-form-card">
          <h2 className="auth-form-title">Create account</h2>
          <p className="auth-form-subtitle">
            Join MedBrief to manage your family's health records.
          </p>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="auth-form">
            <div className="form-group">
              <label className="form-label" htmlFor="register-name">
                Full Name
              </label>
              <input
                id="register-name"
                type="text"
                required
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                className="form-input"
                placeholder="Jane Doe"
                autoComplete="name"
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="register-email">
                Email
              </label>
              <input
                id="register-email"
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
              <label className="form-label" htmlFor="register-password">
                Password
              </label>
              <input
                id="register-password"
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="form-input"
                placeholder="At least 6 characters"
                autoComplete="new-password"
              />
            </div>

            <button type="submit" className="btn btn-primary btn-block">
              Create Account
            </button>
          </form>

          <p className="auth-footer">
            Already have an account? <a href="/login">Sign in</a>
          </p>
        </div>
      </div>
    </div>
  );
}