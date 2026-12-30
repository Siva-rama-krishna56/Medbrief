import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

export default function ResetPasswordPage() {
  const [token, setToken] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [resetting, setResetting] = useState(false);

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const t = params.get('token');
    if (t) {
      setToken(t);
    } else {
      setError('No reset token provided. Please request a new password reset.');
    }
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setResetting(true);
    try {
      await api.post('/reset-password', {
        token,
        password,
        confirmPassword,
      });
      setSuccess('Your password has been reset successfully. You can now sign in.');
      setPassword('');
      setConfirmPassword('');
    } catch (err) {
      setError(err.response && err.response.data
        ? err.response.data.message
        : 'Failed to reset password. Please try again.');
    } finally {
      setResetting(false);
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
            Enter a new password for your MedBrief account.
          </p>
        </div>
      </div>

      <div className="auth-form-panel">
        <div className="auth-form-card">
          {!token ? (
            <div>
              <h2 className="auth-form-title">Invalid Reset Link</h2>
              <p className="auth-form-subtitle">
                {error || 'No reset token was provided.'}
              </p>
              <p className="auth-footer">
                <a href="/forgot-password">Request a new reset link</a>
              </p>
            </div>
          ) : (
            <>
              <h2 className="auth-form-title">Reset Password</h2>
              <p className="auth-form-subtitle">
                Choose a new password. Your reset link will expire shortly.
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
                  <label className="form-label" htmlFor="reset-password">
                    New Password
                  </label>
                  <input
                    id="reset-password"
                    type="password"
                    required
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="form-input"
                    placeholder="New password"
                    autoComplete="new-password"
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" htmlFor="reset-confirm-password">
                    Confirm Password
                  </label>
                  <input
                    id="reset-confirm-password"
                    type="password"
                    required
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    className="form-input"
                    placeholder="Confirm new password"
                    autoComplete="new-password"
                  />
                </div>

                <button type="submit" className="btn btn-primary btn-block" disabled={resetting}>
                  {resetting ? 'Resetting...' : 'Reset Password'}
                </button>
              </form>

              <p className="auth-footer">
                Remember your password?{' '}
                <a href="/login">Sign in</a>
              </p>
            </>
          )}
        </div>
      </div>
    </div>
  );
}