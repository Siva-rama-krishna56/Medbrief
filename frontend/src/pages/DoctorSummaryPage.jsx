import { useEffect, useState } from 'react';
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

function formatDate(value) {
  if (!value) return '—';
  const parts = String(value).split('-');
  if (parts.length !== 3) return value;
  return `${parts[2]}/${parts[1]}/${parts[0]}`;
}

export default function DoctorSummaryPage() {
  const [summary, setSummary] = useState(null);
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

  const loadSummary = async (memberId) => {
    setLoading(true);
    try {
      const params = memberId ? { params: { familyMemberId: memberId } } : {};
      const res = await api.get('/summary/doctor', params);
      setSummary(res.data || null);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load doctor summary');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadSummary(selectedMemberId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedMemberId]);

  const handlePrint = () => window.print();

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in doctor-summary-page">
          <header className="page-header no-print">
            <div className="page-header-text">
              <h1 className="page-title">Doctor Summary</h1>
              <p className="page-subtitle">
                A printable medical history summary for your doctor visits.
              </p>
            </div>
            <div className="flex items-center gap-2 no-print">
              {familyMembers.length > 0 && (
                <div style={{ minWidth: '240px' }}>
                  <label className="form-label">Family member</label>
                  <select
                    className="form-select"
                    value={selectedMemberId || 'all'}
                    onChange={(e) => setSelectedMemberId(e.target.value ? Number(e.target.value) : null)}
                  >
                    <option value="all">All members / Self</option>
                    {familyMembers.map((m) => (
                      <option key={m.id} value={m.id}>{m.fullName} ({m.familyName})</option>
                    ))}
                  </select>
                </div>
              )}
              <button type="button" className="btn btn-primary" onClick={handlePrint}>
                Print / Save as PDF
              </button>
            </div>
          </header>

          {error && <div className="alert alert-error" role="alert">{error}</div>}

          {loading ? (
            <p className="muted">Loading summary...</p>
          ) : !summary ? (
            <div className="empty-state">
              <div className="empty-state-icon" aria-hidden="true">🗂️</div>
              <div className="empty-state-title">No summary available</div>
              <p className="empty-state-text">Add reports, medicines, or follow-ups to build your doctor summary.</p>
            </div>
          ) : (
            <div className="doctor-sheet">
              <div className="doctor-sheet-header">
                <div>
                  <h2 className="doctor-sheet-title">Medical History Summary</h2>
                  <p className="doctor-sheet-subtitle">
                    {summary.patientName} · {summary.relation} · {summary.familyName}
                  </p>
                </div>
                <div className="doctor-sheet-meta">
                  <div><span>Generated</span><strong>{formatDate(summary.generatedDate)}</strong></div>
                  <div><span>Scope</span><strong>{summary.scope}</strong></div>
                  <div><span>Reports</span><strong>{summary.reportCount}</strong></div>
                </div>
              </div>

              <section className="doctor-section">
                <h3 className="doctor-section-title">Key &amp; out-of-range lab results</h3>
                {summary.labs.length === 0 ? (
                  <p className="muted">No lab results available.</p>
                ) : (
                  <div className="member-table-wrap">
                    <table className="member-table">
                      <thead>
                        <tr>
                          <th scope="col">Test</th>
                          <th scope="col">Latest value</th>
                          <th scope="col">Reference range</th>
                          <th scope="col">Risk</th>
                          <th scope="col">Date</th>
                        </tr>
                      </thead>
                      <tbody>
                        {summary.labs.map((lab) => (
                          <tr key={lab.testName}>
                            <td className="member-name">{lab.testName}</td>
                            <td>{lab.latestValue} {lab.unit || ''}</td>
                            <td>{lab.referenceMin || '—'} – {lab.referenceMax || '—'}</td>
                            <td><span className={riskBadge(lab.riskStatus)}>{lab.riskStatus || 'UNKNOWN'}</span></td>
                            <td>{formatDate(lab.testDate)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>

              <section className="doctor-section">
                <h3 className="doctor-section-title">Active medicines</h3>
                {summary.medicines.length === 0 ? (
                  <p className="muted">No medicines recorded.</p>
                ) : (
                  <div className="member-table-wrap">
                    <table className="member-table">
                      <thead>
                        <tr>
                          <th scope="col">Medicine</th>
                          <th scope="col">Dosage</th>
                          <th scope="col">Schedule</th>
                          <th scope="col">Start / End</th>
                          <th scope="col">Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {summary.medicines.map((med) => (
                          <tr key={med.name + med.startDate}>
                            <td className="member-name">{med.name}</td>
                            <td>{med.dosage || '—'}</td>
                            <td>{med.reminderTimes || '—'}</td>
                            <td>{formatDate(med.startDate)}{med.endDate ? ` → ${formatDate(med.endDate)}` : ' → ongoing'}</td>
                            <td>
                              <span className={med.active ? 'status-pill status-active' : 'status-pill status-admin'}>
                                {med.active ? 'Active' : 'Inactive'}
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>

              <section className="doctor-section">
                <h3 className="doctor-section-title">Upcoming / pending follow-ups</h3>
                {summary.followUps.length === 0 ? (
                  <p className="muted">No follow-ups recorded.</p>
                ) : (
                  <div className="member-table-wrap">
                    <table className="member-table">
                      <thead>
                        <tr>
                          <th scope="col">Title</th>
                          <th scope="col">Type</th>
                          <th scope="col">Due date</th>
                          <th scope="col">Status</th>
                          <th scope="col">Notes</th>
                        </tr>
                      </thead>
                      <tbody>
                        {summary.followUps.map((fu, idx) => (
                          <tr key={`${fu.title}-${idx}`}>
                            <td className="member-name">{fu.title}</td>
                            <td>{fu.type || '—'}</td>
                            <td>{formatDate(fu.dueDate)}</td>
                            <td>
                              <span className={`status-pill ${fu.status === 'COMPLETED' ? 'status-completed' : 'status-pending'}`}>
                                {fu.status === 'COMPLETED' ? 'Completed' : 'Pending'}
                              </span>
                            </td>
                            <td>{fu.description || '—'}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>

              <div className="doctor-sheet-footer">
                <p className="muted" style={{ fontSize: '0.8rem', margin: 0 }}>
                  This summary is generated for informational and care-coordination purposes. It is not a medical diagnosis.
                </p>
              </div>
            </div>
          )}
        </div>
      </main>
    </div>
  );
}