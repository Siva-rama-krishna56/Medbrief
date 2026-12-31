import { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';

function todayISO() {
  const d = new Date();
  const offset = d.getTimezoneOffset();
  return new Date(d.getTime() - offset * 60000).toISOString().slice(0, 10);
}

function formatDate(value) {
  if (!value) return '—';
  const parts = String(value).split('-');
  if (parts.length !== 3) return value;
  return `${parts[2]}/${parts[1]}/${parts[0]}`;
}

function severityBadge(severity) {
  switch ((severity || '').toUpperCase()) {
    case 'HIGH':
      return 'badge badge-danger';
    case 'MEDIUM':
      return 'badge badge-blue';
    default:
      return 'badge badge-gray';
  }
}

export default function MedicinePage() {
  const [medicines, setMedicines] = useState([]);
  const [reminders, setReminders] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const [name, setName] = useState('');
  const [dosage, setDosage] = useState('');
  const [reminderTimes, setReminderTimes] = useState('08:00');
  const [startDate, setStartDate] = useState(todayISO);
  const [endDate, setEndDate] = useState('');
  const [active, setActive] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const [familyMembers, setFamilyMembers] = useState([]);
  const [selectedMemberId, setSelectedMemberId] = useState(null);
  const [uploadMemberId, setUploadMemberId] = useState(null);

  useEffect(() => {
    loadData();
    loadFamilyMembers();
  }, []);

  const loadData = async (memberId) => {
    setLoading(true);
    try {
      const params = memberId ? { params: { familyMemberId: memberId } } : {};
      const [meds, rems, alts] = await Promise.all([
        api.get('/medicines', params),
        api.get('/reminders/today'),
        api.get('/alerts'),
      ]);
      setMedicines(meds.data);
      setReminders(rems.data);
      setAlerts(alts.data);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load medicine data');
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
    loadData(memberId);
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await api.post('/medicines', {
        name,
        dosage,
        reminderTimes,
        startDate,
        endDate: endDate || null,
        active,
        familyMemberId: uploadMemberId || null,
      });
      setName('');
      setDosage('');
      setReminderTimes('08:00');
      setEndDate('');
      setActive(true);
      setUploadMemberId(null);
      await loadData(selectedMemberId);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add medicine');
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggle = async (medicine) => {
    setError('');
    try {
      await api.put(`/medicines/${medicine.id}`, {
        name: medicine.name,
        dosage: medicine.dosage || '',
        reminderTimes: medicine.reminderTimes,
        startDate: medicine.startDate,
        endDate: medicine.endDate || null,
        active: !medicine.active,
      });
      await loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update medicine');
    }
  };

  const handleDelete = async (medicine) => {
    setError('');
    try {
      await api.delete(`/medicines/${medicine.id}`);
      await loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete medicine');
    }
  };

  const handleTake = async (reminder) => {
    setError('');
    try {
      await api.post(`/reminders/${reminder.medicineId}/intakes`, {
        date: reminder.date,
        time: reminder.time,
      });
      await loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to mark dose taken');
    }
  };

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in">
          <header className="page-header">
            <div className="page-header-text">
              <h1 className="page-title">Medicines &amp; Alerts</h1>
              <p className="page-subtitle">
                Manage your prescriptions and review today's reminders and any rule-based alerts.
              </p>
            </div>
          </header>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <div className="grid grid-2 mb-4">
            <section className="card card-hover">
              <div className="card-header">
                <div>
                  <h2 className="card-title">Add medicine</h2>
                  <p className="card-subtitle">Record a prescription and its reminder times.</p>
                </div>
              </div>
              <div className="card-body">
                <form onSubmit={handleAdd} className="form">
                  <div className="form-row">
                    <div className="form-group">
                      <label className="form-label" htmlFor="med-name">
                        Medicine name
                      </label>
                      <input
                        id="med-name"
                        type="text"
                        required
                        value={name}
                        onChange={(e) => setName(e.target.value)}
                        className="form-input"
                        placeholder="e.g., Paracetamol"
                      />
                    </div>
                    <div className="form-group">
                      <label className="form-label" htmlFor="med-dosage">
                        Dosage
                      </label>
                      <input
                        id="med-dosage"
                        type="text"
                        value={dosage}
                        onChange={(e) => setDosage(e.target.value)}
                        className="form-input"
                        placeholder="e.g., 500mg"
                      />
                    </div>
                  </div>

                  <div className="form-row">
                    <div className="form-group">
                      <label className="form-label" htmlFor="med-times">
                        Reminder times (HH:mm)
                      </label>
                      <input
                        id="med-times"
                        type="text"
                        required
                        value={reminderTimes}
                        onChange={(e) => setReminderTimes(e.target.value)}
                        className="form-input"
                        placeholder="08:00,20:00"
                      />
                    </div>
                    <div className="form-group">
                      <label className="form-label" htmlFor="med-start">
                        Start date
                      </label>
                      <input
                        id="med-start"
                        type="date"
                        required
                        value={startDate}
                        onChange={(e) => setStartDate(e.target.value)}
                        className="form-input"
                      />
                    </div>
                  </div>

                  <div className="form-row">
                    <div className="form-group">
                      <label className="form-label" htmlFor="med-end">
                        End date (optional)
                      </label>
                      <input
                        id="med-end"
                        type="date"
                        value={endDate}
                        onChange={(e) => setEndDate(e.target.value)}
                        className="form-input"
                      />
                    </div>
                    <div className="form-group">
                      <label className="checkbox-row">
                        <input
                          type="checkbox"
                          checked={active}
                          onChange={(e) => setActive(e.target.checked)}
                        />
                        Active
                      </label>
                     </div>
                   </div>
                   {familyMembers.length > 0 && (
                     <div className="form-group">
                       <label className="form-label" htmlFor="med-member">Family member (optional)</label>
                       <select
                         id="med-member"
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
                   <button type="submit" className="btn btn-primary" disabled={submitting}>
                    {submitting ? 'Adding...' : 'Add Medicine'}
                  </button>
                </form>
              </div>
            </section>

            <section className="card card-hover">
              <div className="card-header">
                <div>
                  <h2 className="card-title">Today's Reminders</h2>
                  <p className="card-subtitle">Mark doses as you take them.</p>
                </div>
                <span className="badge badge-teal">{reminders.length} total</span>
              </div>
              <div className="card-body">
                {loading ? (
                  <p className="muted">Loading reminders...</p>
                ) : reminders.length === 0 ? (
                  <div className="empty-state">
                    <div className="empty-state-icon" aria-hidden="true">
                      ⏰
                    </div>
                    <p>No reminders for today. Add a medicine to get started.</p>
                  </div>
                ) : (
                  <div className="reminder-list">
                    {reminders.map((reminder) => (
                      <div key={`${reminder.medicineId}-${reminder.time}`} className="reminder-item">
                        <div className="reminder-item-info">
                          <p className="reminder-item-name">
                            {reminder.medicineName}
                            {reminder.dosage ? ` · ${reminder.dosage}` : ''}
                          </p>
                          <p className="reminder-item-meta">
                            {formatDate(reminder.date)} at {reminder.time}
                          </p>
                        </div>
                        {reminder.taken ? (
                          <span className="badge badge-success">Taken</span>
                        ) : reminder.overdue ? (
                          <div className="reminder-item-side">
                            <span className="badge badge-danger">Overdue</span>
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              onClick={() => handleTake(reminder)}
                            >
                              Mark taken
                            </button>
                          </div>
                        ) : (
                          <div className="reminder-item-side">
                            <span className="badge badge-gray">Upcoming</span>
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              onClick={() => handleTake(reminder)}
                            >
                              Mark taken
                            </button>
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </section>
          </div>

          <section className="card mb-4">
            <div className="card-header">
              <div>
                <h2 className="card-title">Your Medicines</h2>
                <p className="card-subtitle">Activate, deactivate, or remove medicines.</p>
              </div>
               <span className="badge badge-teal">{medicines.length} total</span>
             </div>
             {familyMembers.length > 0 && (
               <div style={{ marginBottom: '1rem' }}>
                 <label className="form-label" style={{ display: 'inline-block', marginRight: '0.5rem' }}>Filter by member:</label>
                 <select className="form-select" value={selectedMemberId || 'all'} onChange={handleMemberFilterChange} style={{ width: 'auto', display: 'inline-block' }}>
                   <option value="all">All members</option>
                   {familyMembers.map((m) => (
                     <option key={m.id} value={m.id}>{m.fullName} ({m.familyName})</option>
                   ))}
                 </select>
               </div>
             )}
             <div className="card-body">
              {loading ? (
                <p className="muted">Loading medicines...</p>
              ) : medicines.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-state-icon" aria-hidden="true">
                    💊
                  </div>
                  <p>No medicines yet. Add your first prescription above.</p>
                </div>
              ) : (
                <div className="medicine-list">
                  {medicines.map((medicine) => (
                    <div key={medicine.id} className="medicine-item">
                      <div className="medicine-item-info">
                        <p className="medicine-item-name">
                          {medicine.name}
                          {medicine.dosage ? ` · ${medicine.dosage}` : ''}
                        </p>
                         <p className="medicine-item-meta">
                           Times: {medicine.reminderTimes} · {formatDate(medicine.startDate)}
                           {medicine.endDate ? ` → ${formatDate(medicine.endDate)}` : ' → ongoing'}
                         </p>
                         {medicine.familyMemberId && (
                           <span className="badge badge-soft" style={{ marginTop: '0.25rem' }}>
                             {familyMembers.find((m) => m.id === medicine.familyMemberId)?.fullName || 'Member'}
                           </span>
                         )}
                      </div>
                      <div className="item-actions">
                        <span className={medicine.active ? 'badge badge-success' : 'badge badge-gray'}>
                          {medicine.active ? 'Active' : 'Inactive'}
                        </span>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => handleToggle(medicine)}
                        >
                          {medicine.active ? 'Deactivate' : 'Activate'}
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDelete(medicine)}
                        >
                          Delete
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
                <h2 className="card-title">Risk Alerts</h2>
                <p className="card-subtitle">Rule-based reminders about missed doses, course ends, and upcoming starts.</p>
              </div>
              <button type="button" className="btn btn-secondary btn-sm" onClick={loadData}>
                Refresh
              </button>
            </div>
            <div className="card-body">
              {loading ? (
                <p className="muted">Loading alerts...</p>
              ) : alerts.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-state-icon" aria-hidden="true">
                    ✅
                  </div>
                  <p>No alerts right now.</p>
                </div>
              ) : (
                <div className="alert-list">
                  {alerts.map((alert, index) => (
                    <div key={`${alert.type}-${alert.medicineName}-${alert.date}-${index}`} className={`alert-item sev-${alert.severity}`}>
                      <div className="alert-item-info">
                        <p className="alert-item-name">{alert.message}</p>
                        <p className="alert-item-meta">
                          {alert.medicineName || 'Medication'} · {formatDate(alert.date)}
                        </p>
                      </div>
                      <span className={severityBadge(alert.severity)}>{alert.severity}</span>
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
