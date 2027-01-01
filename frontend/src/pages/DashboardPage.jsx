import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import Sidebar from '../components/Sidebar';

const QUICK_ACTIONS = [
  { to: '/reports', label: 'Upload Report', icon: '📄', variant: 'teal' },
  { to: '/medicines', label: 'Add Medicine', icon: '💊', variant: 'blue' },
  { to: '/followups', label: 'Add Follow-Up', icon: '📅', variant: 'amber' },
];

export default function DashboardPage() {
  const { user, logout } = useAuth();
  const [counts, setCounts] = useState({ reports: 0, followups: 0, medicines: 0, families: 0 });
  const [alerts, setAlerts] = useState([]);
  const [loadingCounts, setLoadingCounts] = useState(true);

  useEffect(() => {
    let cancelled = false;
    async function loadCounts() {
      try {
        const [reportsRes, followupsRes, medicinesRes, familiesRes, alertsRes] = await Promise.allSettled([
          api.get('/reports'),
          api.get('/followups'),
          api.get('/medicines'),
          api.get('/families'),
          api.get('/dashboard/risk-alerts'),
        ]);
        if (cancelled) return;
        setCounts({
          reports: reportsRes.status === 'fulfilled' ? (reportsRes.value.data?.length || 0) : 0,
          followups: followupsRes.status === 'fulfilled' ? (followupsRes.value.data?.length || 0) : 0,
          medicines: medicinesRes.status === 'fulfilled' ? (medicinesRes.value.data?.length || 0) : 0,
          families: familiesRes.status === 'fulfilled' ? (familiesRes.value.data?.length || 0) : 0,
        });
        setAlerts(alertsRes.status === 'fulfilled' ? (alertsRes.value.data || []) : []);
      } catch {
        // ignore
      } finally {
        if (!cancelled) setLoadingCounts(false);
      }
    }
    loadCounts();
    return () => { cancelled = true; };
  }, []);

  const statCards = [
    { to: '/reports', label: 'Reports uploaded', value: counts.reports, icon: '📄', tone: 'teal' },
    { to: '/medicines', label: 'Active medicines', value: counts.medicines, icon: '💊', tone: 'blue' },
    { to: '/followups', label: 'Pending follow-ups', value: counts.followups, icon: '📅', tone: 'amber' },
    { to: '/family', label: 'Family profiles', value: counts.families, icon: '👨‍👩‍👧', tone: 'slate' },
  ];

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in">
          <section className="page-hero">
            <div className="page-hero-text">
              <h1 className="hero-title">Welcome back, {user?.fullName?.split(' ')[0] || 'there'} 👋</h1>
              <p className="hero-subtitle">
                Here is an overview of your family health workspace. Review records, track prescriptions, and keep follow-ups on schedule.
              </p>
              <div className="hero-actions mt-3">
                <Link to="/reports" className="btn btn-white">Upload Report</Link>
                <Link to="/medicines" className="btn" style={{ background: 'rgba(255,255,255,0.14)', color: '#ffffff', border: '1px solid rgba(255,255,255,0.35)' }}>Add Medicine</Link>
                <Link to="/followups" className="btn" style={{ background: 'rgba(255,255,255,0.14)', color: '#ffffff', border: '1px solid rgba(255,255,255,0.35)' }}>Add Follow-Up</Link>
              </div>
            </div>
            <button type="button" className="btn btn-secondary" onClick={logout}>
              Sign out
            </button>
          </section>

          <div className="quick-actions" aria-label="Quick actions">
            {QUICK_ACTIONS.map((action) => (
              <Link key={action.to} to={action.to} className="quick-action">
                <span className="quick-action-icon" aria-hidden="true">{action.icon}</span>
                {action.label}
              </Link>
            ))}
          </div>

          <section className="stats-grid" aria-label="Account overview">
            {statCards.map((stat) => (
              <Link key={stat.label} to={stat.to} className="stat-link">
                <div className="stat-card card-hover">
                  <div className={`stat-icon stat-icon-lg stat-icon-${stat.tone}`} aria-hidden="true">
                    {stat.icon}
                  </div>
                  <div className="stat-content">
                    <div className="stat-value">
                      {loadingCounts ? '…' : stat.value}
                    </div>
                    <div className="stat-label">{stat.label}</div>
                    <div className="stat-count">Open →</div>
                  </div>
                </div>
              </Link>
            ))}
          </section>

          <section className="card mb-4">
            <div className="card-header">
              <div>
                <h2 className="card-title">Risk Alerts</h2>
                <p className="card-subtitle">Recent out-of-range readings from your reports.</p>
              </div>
              <Link to="/comparison" className="btn btn-secondary btn-sm">View comparison</Link>
            </div>
            <div className="card-body">
              {alerts.length === 0 ? (
                <div className="empty-state" style={{ padding: '1.75rem' }}>
                  <div className="empty-state-icon" aria-hidden="true">✅</div>
                  <div className="empty-state-title">All clear</div>
                  <p className="empty-state-text mb-0">No out-of-range readings right now.</p>
                </div>
              ) : (
                <div className="report-list">
                  {alerts.slice(0, 6).map((alert) => (
                    <div key={alert.id} className="report-item">
                      <div className="report-item-info">
                        <p className="report-item-name">{alert.testName}</p>
                        <p className="report-item-meta">
                          {alert.value} {alert.unit || ''} · {alert.riskReason || 'Out of range'} · {alert.testDate || ''}
                        </p>
                        <span className="member-pill">{alert.familyMemberName || 'Unassigned'}</span>
                      </div>
                      <div className="item-actions">
                        <span className="status-pill status-overdue">{alert.riskStatus}</span>
                        <Link to="/comparison" className="btn btn-secondary btn-sm">Compare</Link>
                      </div>
                    </div>
                  ))}
                </div>
              )}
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
                <span className="feature-card-icon" aria-hidden="true">👨‍👩‍👧</span>
                <span className="feature-card-title">Family Health Profiles</span>
                <span className="feature-card-desc">
                  Manage family members and their health records in one place.
                </span>
                <span className="feature-card-cta">
                  Open Family Profiles <span aria-hidden="true">→</span>
                </span>
              </Link>

              <Link to="/reports" className="feature-card card-hover">
                <span className="feature-card-icon" aria-hidden="true">📄</span>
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
                <span className="feature-card-icon" aria-hidden="true">💊</span>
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
                <span className="feature-card-icon" aria-hidden="true">📅</span>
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