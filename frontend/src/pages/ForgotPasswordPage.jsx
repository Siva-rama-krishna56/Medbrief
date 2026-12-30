import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [sending, setSending] = useState(false);

  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setSending(true);
    try {
      await api.post('/forgot-password', { email });
      setSuccess(
        'If an account exists for this email, a password reset link has been sent. Check your inbox.'
      );
      setEmail('');
    } catch (err) {
      setError(err.response && err.response.data
        ? err.response.data.message
        : 'Failed to send reset link. Please try again.');
    } finally {
      setSending(false);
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
          <h1 className="auth-brand-heading">Reset your password.</h1>
          <p className="auth-brand-text">
            Enter your email address and we will send you a secure link to reset your password.
          </p>
        </div>
      </div>

      <div className="auth-form-panel">
        <div className="auth-form-card">
          <h2 className="auth-form-title">Forgot Password</h2>
          <p className="auth-form-subtitle">
            We will email you a link to create a new password.
          </p>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          {success && (
            <div className="alert alert-success" role="alert">
              {success}
            </div>
          )}

          <form onSubmit={handleSubmit} className="auth-form">
            <div className="form-group">
              <label className="form-label" htmlFor="forgot-email">
                Email address
              </label>
              <input
                id="forgot-email"
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="form-input"
                placeholder="you@example.com"
                autoComplete="email"
              />
            </div>

            <button type="submit" className="btn btn-primary btn-block" disabled={sending}>
              {sending ? 'Sending...' : 'Send Reset Link'}
            </button>
          </form>

          <p className="auth-footer">
            Remember your password?{' '}
            <a href="/login">Sign in</a>
          </p>
        </div>
      </div>
    </div>
  );
}