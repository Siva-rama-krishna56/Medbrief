import { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';

function todayISO() {
  const d = new Date();
  const offset = d.getTimezoneOffset();
  return new Date(d.getTime() - offset * 60000).toISOString().slice(0, 10);
}

function formatDateShort(value) {
  if (!value) return '—';
  const parts = String(value).split('-');
  if (parts.length !== 3) return value;
  return `${parts[2]}/${parts[1]}/${parts[0]}`;
}

function statusBadge(status) {
  switch ((status || '').toUpperCase()) {
    case 'PENDING':
      return 'badge badge-teal';
    case 'COMPLETED':
      return 'badge badge-success';
    default:
      return 'badge badge-gray';
  }
}

export default function FollowUpsPage() {
  const [followups, setFollowups] = useState([]);
  const [pending, setPending] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [type, setType] = useState('');
  const [dueDate, setDueDate] = useState(todayISO);
  const [adding, setAdding] = useState(false);

  const [familyMembers, setFamilyMembers] = useState([]);
  const [uploadMemberId, setUploadMemberId] = useState(null);
  const [errors, setErrors] = useState({});

  useEffect(() => {
    loadData();
    loadFamilyMembers();
  }, []);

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

  const loadData = async () => {
    setLoading(true);
    try {
      const [all, pend] = await Promise.all([api.get('/followups'), api.get('/followups/pending')]);
      setFollowups(all.data);
      setPending(pend.data);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load follow-ups');
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    const newErrors = {};
    if (!title.trim()) newErrors.title = 'Title is required';
    if (!dueDate) newErrors.dueDate = 'Due date is required';
    setErrors(newErrors);
    if (Object.keys(newErrors).length > 0) return;
    setError('');
    setAdding(true);
    try {
      await api.post('/followups', {
        title,
        description: description || null,
        type: type || null,
        dueDate,
        familyMemberId: uploadMemberId || null,
      });
      setTitle('');
      setDescription('');
      setType('');
      setDueDate(todayISO);
      setUploadMemberId(null);
      await loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add follow-up');
    } finally {
      setAdding(false);
    }
  };

  const handleToggle = async (id, currentStatus) => {
    setError('');
    try {
      await api.put(`/followups/${id}/status`);
      await loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update follow-up');
    }
  };

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in">
          <header className="page-header">
            <div className="page-header-text">
              <h1 className="page-title">Follow-Ups</h1>
              <p className="page-subtitle">
                Track upcoming appointments, lab reviews, and pending actions for your family.
              </p>
            </div>
            <span className="badge badge-teal">{pending.length} pending</span>
          </header>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <section className="card card-hover mb-4">
            <div className="card-header">
              <div>
                <h2 className="card-title">Add follow-up</h2>
                <p className="card-subtitle">Record a pending action or appointment.</p>
              </div>
            </div>
            <div className="card-body">
              <form onSubmit={handleAdd} className="form">
                <div className="form-row">
                    <div className="form-group">
                      <label className="form-label" htmlFor="fu-title">
                        Title <span style={{ color: 'var(--danger)' }}>*</span>
                      </label>
                      <input
                        id="fu-title"
                        type="text"
                        value={title}
                        onChange={(e) => setTitle(e.target.value)}
                        className="form-input"
                        placeholder="e.g., Lab review"
                      />
                      {errors.title && (
                        <span className="field-error">{errors.title}</span>
                      )}
                    </div>
                    <div className="form-group">
                      <label className="form-label" htmlFor="fu-type">
                        Type
                      </label>
                      <select
                        id="fu-type"
                        value={type}
                        onChange={(e) => setType(e.target.value)}
                        className="form-input"
                      >
                        <option value="">Select type</option>
                        <option value="Lab Review">Lab Review</option>
                        <option value="Specialist">Specialist</option>
                        <option value="Dental">Dental</option>
                        <option value="Refill">Refill</option>
                        <option value="Checkup">Checkup</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>
                </div>
                <div className="form-row">
                  <div className="form-group">
                    <label className="form-label" htmlFor="fu-description">
                      Description
                    </label>
                    <input
                      id="fu-description"
                      type="text"
                      value={description}
                      onChange={(e) => setDescription(e.target.value)}
                      className="form-input"
                      placeholder="e.g., Review cholesterol results"
                    />
                  </div>
                    <div className="form-group">
                      <label className="form-label" htmlFor="fu-due-date">
                        Due date <span style={{ color: 'var(--danger)' }}>*</span>
                      </label>
                      <input
                        id="fu-due-date"
                        type="date"
                        value={dueDate}
                        onChange={(e) => setDueDate(e.target.value)}
                        className="form-input"
                      />
                      {errors.dueDate && (
                        <span className="field-error">{errors.dueDate}</span>
                      )}
                     </div>
                 </div>
                 {familyMembers.length > 0 && (
                   <div className="form-group">
                     <label className="form-label" htmlFor="fu-member">Family member (optional)</label>
                     <select
                       id="fu-member"
                       className="form-select"
                       value={uploadMemberId || ''}
                       onChange={(e) => setUploadMemberId(e.target.value ? Number(e.target.value) : null)}
                     >
                       <option value="">None</option>
                       {familyMembers.map((m) => (
                         <option key={m.id} value={m.id}>{m.fullName} ({m.familyName})</option>
                       ))}
                     </select>
                   </div>
                 )}
                 <button type="submit" className="btn btn-primary" disabled={adding}>
                  {adding ? 'Adding...' : 'Add Follow-Up'}
                </button>
              </form>
            </div>
          </section>

          <section className="card">
            <div className="card-header">
              <div>
                <h2 className="card-title">Pending follow-ups</h2>
                <p className="card-subtitle">Items still awaiting action.</p>
              </div>
            </div>
            <div className="card-body">
              {loading ? (
                <p className="muted">Loading follow-ups...</p>
              ) : pending.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-state-icon" aria-hidden="true">
                    ✅
                  </div>
                  <p>No pending follow-ups.</p>
                </div>
              ) : (
                <div className="followup-list">
                  {pending.map((f) => (
                    <div key={f.id} className="followup-item">
                      <div className="followup-item-info">
                        <p className="followup-item-name" style={{ color: '#1f2937' }}>{f.title}</p>
                        <p className="followup-item-meta">
                          {f.type ? `${f.type} · ` : ''}{formatDateShort(f.dueDate)} · {f.description || '—'}
                        </p>
                      </div>
                      <div className="item-actions">
                        <span
                          className={`status-pill ${
                            f.status === 'COMPLETED' ? 'status-completed'
                            : (f.dueDate && String(f.dueDate) < todayISO) ? 'status-overdue'
                            : 'status-pending'
                          }`}
                        >
                          {f.status === 'COMPLETED' ? 'Completed' : (f.dueDate && String(f.dueDate) < todayISO) ? 'Overdue' : 'Pending'}
                        </span>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => handleToggle(f.id, f.status)}
                        >
                          Mark Completed
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </section>

          <section className="card">
            <div className="card-header">
              <div>
                <h2 className="card-title">All follow-ups</h2>
                <p className="card-subtitle">Complete history of follow-up items.</p>
              </div>
            </div>
            <div className="card-body">
              {loading ? (
                <p className="muted">Loading follow-ups...</p>
              ) : followups.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-state-icon" aria-hidden="true">
                    📋
                  </div>
                  <p>No follow-ups yet. Add your first item above.</p>
                </div>
              ) : (
                <div className="followup-list">
                  {followups.map((f) => (
                    <div key={f.id} className="followup-item">
                      <div className="followup-item-info">
                        <p className="followup-item-name" style={{ color: '#1f2937' }}>{f.title}</p>
                        <p className="followup-item-meta">
                          {f.type ? `${f.type} · ` : ''}{formatDateShort(f.dueDate)} · {f.description || '—'}
                        </p>
                      </div>
                      <div className="item-actions">
                        <span
                          className={`status-pill ${
                            f.status === 'COMPLETED' ? 'status-completed'
                            : (f.dueDate && String(f.dueDate) < todayISO) ? 'status-overdue'
                            : 'status-pending'
                          }`}
                        >
                          {f.status === 'COMPLETED' ? 'Completed' : (f.dueDate && String(f.dueDate) < todayISO) ? 'Overdue' : 'Pending'}
                        </span>
                        <button
                          type="button"
                          className={`btn btn-sm ${f.status === 'COMPLETED' ? 'btn-secondary' : 'btn-secondary'}`}
                          onClick={() => handleToggle(f.id, f.status)}
                        >
                          {f.status === 'PENDING' ? 'Mark Completed' : 'Reopen'}
                        </button>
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
