import { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';

function measurementStatusBadge(status) {
  switch ((status || '').toUpperCase()) {
    case 'HIGH':
      return 'badge badge-danger';
    case 'LOW':
      return 'badge badge-blue';
    case 'NORMAL':
      return 'badge badge-success';
    default:
      return 'badge badge-gray';
  }
}

export default function ComparisonPage() {
  const [comparisons, setComparisons] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadComparison();
  }, []);

  const loadComparison = async () => {
    setLoading(true);
    try {
      const res = await api.get('/comparison');
      setComparisons(res.data);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load comparison');
    } finally {
      setLoading(false);
    }
  };

  const formatDateShort = (value) => {
    if (!value) return '—';
    const parts = String(value).split('-');
    if (parts.length !== 3) return value;
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  };

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in">
          <header className="page-header">
            <div className="page-header-text">
              <h1 className="page-title">Measurement Comparison</h1>
              <p className="page-subtitle">
                Smart comparison of your test results over time, grouped by test name.
              </p>
            </div>
          </header>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <section className="card">
            <div className="card-header">
              <div>
                <h2 className="card-title">Trends by Test</h2>
                <p className="card-subtitle">
                  Each test shows all readings across reports, flagged against reference ranges.
                </p>
              </div>
              <button type="button" className="btn btn-secondary btn-sm" onClick={loadComparison}>
                Refresh
              </button>
            </div>
            <div className="card-body">
              {loading ? (
                <p className="muted">Loading comparison...</p>
              ) : comparisons.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-state-icon" aria-hidden="true">
                    📊
                  </div>
                  <p>
                    No measurements yet. Add measurements to a report to see comparisons here.
                  </p>
                </div>
              ) : (
                <div className="comparison-list">
                  {comparisons.map((comp) => (
                    <div key={comp.testName} className="comparison-card card">
                      <div className="card-body tight">
                        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.75rem' }}>
                          <div>
                            <p className="comparison-test-name">{comp.testName}</p>
                            {comp.unit && <p className="comparison-unit">Unit: {comp.unit}</p>}
                          </div>
                          <span className="badge badge-teal">{comp.trend.length} reading{(comp.trend.length !== 1 ? 's' : '')}</span>
                        </div>
                        <div className="member-table-wrap" style={{ border: 'none', boxShadow: 'none' }}>
                          <table className="member-table">
                            <thead>
                              <tr>
                                <th scope="col">Date</th>
                                <th scope="col">Value</th>
                                <th scope="col">Unit</th>
                                <th scope="col">Status</th>
                              </tr>
                            </thead>
                            <tbody>
                              {comp.trend.map((entry, idx) => (
                                <tr key={`${comp.testName}-${idx}`}>
                                  <td>{formatDateShort(entry.testDate)}</td>
                                  <td>{entry.value}</td>
                                  <td>{entry.unit || '—'}</td>
                                  <td>
                                    <span className={measurementStatusBadge(entry.status)}>
                                      {entry.status || 'UNKNOWN'}
                                    </span>
                                  </td>
                                </tr>
                              ))}
                            </tbody>
                          </table>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </section>
        </div>
      </main>
    </div>
  );
}