import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import Sidebar from '../components/Sidebar';

export default function DashboardPage() {
  const { user, logout } = useAuth();
  const [counts, setCounts] = useState({ reports: 0, followups: 0, medicines: 0 });
  const [loadingCounts, setLoadingCounts] = useState(true);

  useEffect(() => {
    let cancelled = false;
    async function loadCounts() {
      try {
        const [reportsRes, followupsRes, medicinesRes] = await Promise.allSettled([
          api.get('/reports'),
          api.get('/followups'),
          api.get('/medicines'),
        ]);
        if (cancelled) return;
        setCounts({
          reports: reportsRes.status === 'fulfilled' ? (reportsRes.value.data?.length || 0) : 0,
          followups: followupsRes.status === 'fulfilled' ? (followupsRes.value.data?.length || 0) : 0,
          medicines: medicinesRes.status === 'fulfilled' ? (medicinesRes.value.data?.length || 0) : 0,
        });
      } catch {
        // ignore
      } finally {
        if (!cancelled) setLoadingCounts(false);
      }
    }
    loadCounts();
    return () => { cancelled = true; };
  }, []);

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in">
          <header className="page-header">
            <div className="page-header-text">
              <h1 className="page-title">Dashboard</h1>
              <p className="page-subtitle">
                Welcome back, {user?.fullName}. Here is an overview of your family health workspace.
              </p>
            </div>
            <button type="button" className="btn btn-secondary" onClick={logout}>
              Sign out
            </button>
          </header>

          <section className="stats-grid" aria-label="Account overview">
            <div className="stat-card">
              <div className="stat-icon stat-icon-teal" aria-hidden="true">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                  <circle cx="12" cy="7" r="4"></circle>
                </svg>
              </div>
              <div className="stat-content">
                <div className="stat-value">{user?.fullName || '—'}</div>
                <div className="stat-label">Account holder</div>
              </div>
            </div>
            <div className="stat-card">
              <div className="stat-icon stat-icon-blue" aria-hidden="true">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
                  <polyline points="22,6 12,13 2,6"></polyline>
                </svg>
              </div>
              <div className="stat-content">
                <div className="stat-value" style={{ fontSize: '1rem', wordBreak: 'break-word' }}>
                  {user?.email || '—'}
                </div>
                <div className="stat-label">Email address</div>
              </div>
            </div>
            <div className="stat-card">
              <div className="stat-icon stat-icon-slate" aria-hidden="true">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                  <polyline points="14 2 14 8 20 8"></polyline>
                </svg>
              </div>
              <div className="stat-content">
                <div className="stat-value">
                  {loadingCounts ? '…' : counts.reports}
                </div>
                <div className="stat-label">Reports uploaded</div>
              </div>
            </div>
          </section>

          <section className="mt-4">
            <div className="page-header-text mb-3">
              <h2 className="page-title" style={{ fontSize: '1.35rem' }}>
                Features
              </h2>
              <p className="page-subtitle">
                Tools to help you manage your family's health records.
              </p>
            </div>

            <div className="feature-grid">
              <Link to="/family" className="feature-card card-hover">
                <span className="feature-card-icon" aria-hidden="true">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                    <circle cx="9" cy="7" r="4"></circle>
                    <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                    <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                  </svg>
                </span>
                <span className="feature-card-title">Family Health Profiles</span>
                <span className="feature-card-desc">
                  Manage family members and their health records in one place.
                </span>
                <span className="feature-card-cta">
                  Open Family Profiles <span aria-hidden="true">→</span>
                </span>
              </Link>

              <Link to="/reports" className="feature-card card-hover">
                <span className="feature-card-icon" aria-hidden="true">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                    <polyline points="14 2 14 8 20 8"></polyline>
                  </svg>
                </span>
                <span className="feature-card-title">Reports</span>
                <span className="feature-card-desc">
                  Upload medical reports and keep track of your documents.
                </span>
                <span className="feature-card-count">
                  {loadingCounts ? '…' : counts.reports} uploaded
                </span>
                <span className="feature-card-cta">
                  Open Reports <span aria-hidden="true">→</span>
                </span>
              </Link>

              <Link to="/medicines" className="feature-card card-hover">
                <span className="feature-card-icon" aria-hidden="true">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                    <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                    <line x1="12" y1="8" x2="12" y2="16"></line>
                    <line x1="8" y1="12" x2="16" y2="12"></line>
                  </svg>
                </span>
                <span className="feature-card-title">Medicines &amp; Alerts</span>
                <span className="feature-card-desc">
                  Track prescriptions, daily reminders, and rule-based risk alerts.
                </span>
                <span className="feature-card-count">
                  {loadingCounts ? '…' : counts.medicines} medicines
                </span>
                <span className="feature-card-cta">
                  Open Medicines <span aria-hidden="true">→</span>
                </span>
              </Link>

              <Link to="/followups" className="feature-card card-hover">
                <span className="feature-card-icon" aria-hidden="true">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                    <path d="M9 11l3 3L22 4"></path>
                    <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"></path>
                  </svg>
                </span>
                <span className="feature-card-title">Follow-Ups</span>
                <span className="feature-card-desc">
                  Track pending appointments, lab reviews, and actions.
                </span>
                <span className="feature-card-count">
                  {loadingCounts ? '…' : counts.followups} pending
                </span>
                <span className="feature-card-cta">
                  Open Follow-Ups <span aria-hidden="true">→</span>
                </span>
              </Link>
            </div>
          </section>
        </div>
      </main>
    </div>
  );
}