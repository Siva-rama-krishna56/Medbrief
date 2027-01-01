import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import Sidebar from '../components/Sidebar';

function riskBadge(risk) {
  switch ((risk || '').toUpperCase()) {
    case 'NORMAL':
      return 'status-pill status-active';
    case 'LOW':
      return 'status-pill status-due';
    case 'HIGH':
      return 'status-pill status-overdue';
    case 'CRITICAL':
      return 'status-pill status-overdue';
    default:
      return 'status-pill status-admin';
  }
}

function trendBadge(trend) {
  switch ((trend || '').toUpperCase()) {
    case 'UP':
      return 'status-pill status-due';
    case 'DOWN':
      return 'status-pill status-blue';
    case 'STABLE':
      return 'status-pill status-admin';
    default:
      return 'status-pill status-admin';
  }
}

export default function MonitoringPage() {
  const [metrics, setMetrics] = useState([]);
  const [familyMembers, setFamilyMembers] = useState([]);
  const [selectedMemberId, setSelectedMemberId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadMembers();
  }, []);

  const loadMembers = async () => {
    try {
      const famRes = await api.get('/families');
      const fams = famRes.data || [];
      const allMembers = [];
      for (const fam of fams) {
        try {
          const memRes = await api.get(`/families/${fam.id}/members`);
          for (const m of memRes.data || []) {
            allMembers.push({ ...m, familyName: fam.name });
          }
        } catch { /* ignore */ }
      }
      setFamilyMembers(allMembers);
    } catch { /* ignore */ }
  };

  const loadMetrics = async (memberId) => {
    setLoading(true);
    try {
      const params = memberId ? { params: { familyMemberId: memberId } } : {};
      const res = await api.get('/monitoring', params);
      setMetrics(res.data || []);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load health monitoring data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadMetrics(selectedMemberId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedMemberId]);

  const grouped = metrics.reduce((acc, m) => {
    const key = m.category || 'Other';
    if (!acc[key]) acc[key] = [];
    acc[key].push(m);
    return acc;
  }, {});

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in">
          <header className="page-header">
            <div className="page-header-text">
              <h1 className="page-title">Health Monitoring</h1>
              <p className="page-subtitle">
                Track key vitals and labs over time with risk badges and trends.
              </p>
            </div>
            {familyMembers.length > 0 && (
              <div style={{ minWidth: '240px' }}>
                <label className="form-label">Family member</label>
                <select
                  className="form-select"
                  value={selectedMemberId || 'all'}
                  onChange={(e) => setSelectedMemberId(e.target.value ? Number(e.target.value) : null)}
                >
                  <option value="all">All members</option>
                  {familyMembers.map((m) => (
                    <option key={m.id} value={m.id}>{m.fullName} ({m.familyName})</option>
                  ))}
                </select>
              </div>
            )}
          </header>

          {error && <div className="alert alert-error" role="alert">{error}</div>}

          {loading ? (
            <p className="muted">Loading health monitoring...</p>
          ) : metrics.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" aria-hidden="true">🩺</div>
              <div className="empty-state-title">No health data yet</div>
              <p className="empty-state-text">
                Upload a lab report with measurements to start monitoring key metrics. Add a family member first if needed.
              </p>
              <div className="empty-state-actions">
                <Link to="/reports" className="btn btn-primary">Upload a report</Link>
                <Link to="/family" className="btn btn-secondary">Manage family</Link>
              </div>
            </div>
          ) : (
            <>
              <div className="grid grid-2">
                {Object.entries(grouped).map(([category, items]) => (
                  <section key={category} className="card card-hover">
                    <div className="card-header">
                      <div>
                        <h2 className="card-title">{category}</h2>
                        <p className="card-subtitle">{items.length} metric{items.length !== 1 ? 's' : ''}</p>
                      </div>
                    </div>
                    <div className="card-body">
                      <div className="metric-grid">
                        {items.map((m) => (
                          <div key={m.testName} className="metric-card">
                            <div className="metric-card-header">
                              <span className="metric-name">{m.testName}</span>
                              {riskBadge(m.riskStatus)}
                            </div>
                            <div className="metric-value">
                              {m.latestValue} {m.unit || ''}
                            </div>
                            <div className="metric-range">
                              Range: {m.referenceMin || '—'} – {m.referenceMax || '—'}
                            </div>
                            <div className="metric-footer">
                              <span className="trend-indicator">{m.trend || '—'}</span>
                              <span className="metric-count">{m.readingCount} reading{m.readingCount !== 1 ? 's' : ''}</span>
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  </section>
                ))}
              </div>

              <section className="card mt-4">
                <div className="card-header">
                  <div>
                    <h2 className="card-title">Recent readings</h2>
                    <p className="card-subtitle">Latest measurements across all metrics.</p>
                  </div>
                </div>
                <div className="card-body">
                  <div className="member-table-wrap">
                    <table className="member-table">
                      <thead>
                        <tr>
                          <th scope="col">Test</th>
                          <th scope="col">Latest</th>
                          <th scope="col">Range</th>
                          <th scope="col">Risk</th>
                          <th scope="col">Trend</th>
                          <th scope="col">Readings</th>
                        </tr>
                      </thead>
                      <tbody>
                        {metrics.map((m) => (
                          <tr key={m.testName}>
                            <td className="member-name">{m.testName}</td>
                            <td>{m.latestValue} {m.unit || ''}</td>
                            <td>{m.referenceMin || '—'} – {m.referenceMax || '—'}</td>
                            <td><span className={riskBadge(m.riskStatus)}>{m.riskStatus || 'UNKNOWN'}</span></td>
                            <td><span className={trendBadge(m.trend)}>{m.trend || 'UNKNOWN'}</span></td>
                            <td>{m.readingCount}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              </section>
            </>
          )}
        </div>
      </main>
    </div>
  );
}