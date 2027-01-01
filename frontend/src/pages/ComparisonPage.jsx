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
  const [familyMembers, setFamilyMembers] = useState([]);
  const [selectedMemberId, setSelectedMemberId] = useState(null);

  useEffect(() => {
    loadComparison();
    loadFamilyMembers();
  }, []);

  const loadComparison = async (memberId) => {
    setLoading(true);
    try {
      const params = memberId ? { params: { familyMemberId: memberId } } : {};
      const res = await api.get('/comparison', params);
      setComparisons(res.data);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load comparison');
    } finally {
      setLoading(false);
    }
  };

  const loadFamilyMembers = async () => {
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

  const handleMemberFilterChange = (e) => {
    const val = e.target.value;
    const memberId = val === 'all' ? null : Number(val);
    setSelectedMemberId(memberId);
    loadComparison(memberId);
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
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => loadComparison(selectedMemberId)}>
                Refresh
              </button>
             {familyMembers.length > 0 && (
               <div style={{ marginTop: '0.5rem' }}>
                 <label className="form-label" style={{ display: 'inline-block', marginRight: '0.5rem' }}>Filter by member:</label>
                 <select className="form-select" value={selectedMemberId || 'all'} onChange={handleMemberFilterChange} style={{ width: 'auto', display: 'inline-block' }}>
                   <option value="all">All members</option>
                   {familyMembers.map((m) => (
                     <option key={m.id} value={m.id}>{m.fullName} ({m.familyName})</option>
                   ))}
                 </select>
               </div>
             )}
            </div>
            {selectedMemberId && (() => {
              const member = familyMembers.find((m) => m.id === selectedMemberId);
              if (!member) return null;
              return (
                <div className="comparison-patient-strip">
                  <div className="member-avatar bg-slate" aria-hidden="true">
                    {(member.fullName || '?').split(' ').map((p) => p.charAt(0)).slice(0, 2).join('').toUpperCase()}
                  </div>
                  <div className="comparison-patient-info">
                    <div className="comparison-patient-name">{member.fullName}</div>
                    <div className="comparison-patient-meta">
                      {member.relation || '—'} · {member.familyName || '—'} · ID #{member.id}
                    </div>
                  </div>
                  <span className="badge badge-teal">Filtered</span>
                </div>
              );
            })()}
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
                                    <span className="status-pill status-admin" style={{ marginRight: '0.35rem' }}>
                                      {entry.riskStatus || 'UNKNOWN'}
                                    </span>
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