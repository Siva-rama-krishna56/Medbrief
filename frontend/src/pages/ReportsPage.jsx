import { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';

function statusBadge(status) {
  switch ((status || '').toUpperCase()) {
    case 'COMPLETED':
      return 'badge badge-success';
    case 'FAILED':
      return 'badge badge-danger';
    default:
      return 'badge badge-teal';
  }
}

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

export default function ReportsPage() {
  const [reports, setReports] = useState([]);
  const [selectedReportId, setSelectedReportId] = useState(null);
  const [file, setFile] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);

  // measurements
  const [measurements, setMeasurements] = useState([]);
  const [mTestName, setMTestName] = useState('');
  const [mValue, setMValue] = useState('');
  const [mUnit, setMUnit] = useState('');
  const [mRefMin, setMRefMin] = useState('');
  const [mRefMax, setMRefMax] = useState('');
  const [mTestDate, setMTestDate] = useState('');
  const [addingMeasurement, setAddingMeasurement] = useState(false);

  // visit validation errors
  const [vErrors, setVErrors] = useState({});
  // visits
  const [visits, setVisits] = useState([]);
  const [vVisitDate, setVVisitDate] = useState('');
  const [vDoctorName, setVDoctorName] = useState('');
  const [vPurpose, setVPurpose] = useState('');
  const [vFindings, setVFindings] = useState('');
  const [vRecommendations, setVRecommendations] = useState('');
  const [vNextVisitDate, setVNextVisitDate] = useState('');
  const [vSummaryText, setVSummaryText] = useState('');
  const [addingVisit, setAddingVisit] = useState(false);

  useEffect(() => {
    loadReports();
  }, []);

  const loadReports = async () => {
    setLoading(true);
    try {
      const res = await api.get('/reports');
      setReports(res.data);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load reports');
    } finally {
      setLoading(false);
    }
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!file) {
      setError('Please choose a file to upload.');
      return;
    }
    setError('');
    setUploading(true);
    const form = e.currentTarget;
    try {
      const formData = new FormData();
      formData.append('file', file);
      await api.post('/reports/upload', formData);
      setFile(null);
      form.reset();
      await loadReports();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to upload report');
    } finally {
      setUploading(false);
    }
  };

  const selectReport = (reportId) => {
    setSelectedReportId(reportId);
    loadMeasurements(reportId);
    loadVisits(reportId);
  };

  const loadMeasurements = async (reportId) => {
    try {
      const res = await api.get(`/reports/${reportId}/measurements`);
      setMeasurements(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load measurements');
    }
  };

  const loadVisits = async (reportId) => {
    try {
      const res = await api.get(`/reports/${reportId}/visits`);
      setVisits(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load visit summaries');
    }
  };

  const handleAddMeasurement = async (e) => {
    e.preventDefault();
    if (!selectedReportId) return;
    setError('');
    setAddingMeasurement(true);
    try {
      await api.post(`/reports/${selectedReportId}/measurements`, {
        testName: mTestName,
        value: mValue,
        unit: mUnit || null,
        referenceMin: mRefMin || null,
        referenceMax: mRefMax || null,
        testDate: mTestDate,
      });
      setMTestName('');
      setMValue('');
      setMUnit('');
      setMRefMin('');
      setMRefMax('');
      setMTestDate('');
      await loadMeasurements(selectedReportId);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add measurement');
    } finally {
      setAddingMeasurement(false);
    }
  };

  const handleAddVisit = async (e) => {
    e.preventDefault();
    if (!selectedReportId) return;
    const newErrors = {};
    if (!vVisitDate) newErrors.visitDate = 'Visit date is required';
    if (!vDoctorName.trim()) newErrors.doctorName = 'Doctor name is required';
    setVErrors(newErrors);
    if (Object.keys(newErrors).length > 0) return;
    setError('');
    setAddingVisit(true);
    try {
      await api.post(`/reports/${selectedReportId}/visits`, {
        visitDate: vVisitDate,
        doctorName: vDoctorName,
        purpose: vPurpose || null,
        findings: vFindings || null,
        recommendations: vRecommendations || null,
        nextVisitDate: vNextVisitDate || null,
        summaryText: vSummaryText || null,
      });
      setVVisitDate('');
      setVDoctorName('');
      setVPurpose('');
      setVFindings('');
      setVRecommendations('');
      setVNextVisitDate('');
      setVSummaryText('');
      await loadVisits(selectedReportId);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add visit summary');
    } finally {
      setAddingVisit(false);
    }
  };

  const formatDate = (value) => {
    if (!value) return '—';
    try {
      return new Date(value).toLocaleString();
    } catch {
      return value;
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
              <h1 className="page-title">Reports</h1>
              <p className="page-subtitle">
                Upload medical reports and track measurements, visit summaries, and follow-ups.
              </p>
            </div>
          </header>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <section className="card card-hover mb-4">
            <div className="card-header">
              <div>
                <h2 className="card-title">Upload a report</h2>
                <p className="card-subtitle">Add a document to your reports list.</p>
              </div>
            </div>
            <div className="card-body">
              <form onSubmit={handleUpload} className="form">
                <div className="form-group">
                  <label className="form-label" htmlFor="report-file">
                    Report file
                  </label>
                  <input
                    id="report-file"
                    type="file"
                    onChange={(e) => setFile(e.target.files?.[0] || null)}
                    className="file-input"
                  />
                </div>
                <button type="submit" className="btn btn-primary" disabled={uploading || !file}>
                  {uploading ? 'Uploading...' : 'Upload Report'}
                </button>
              </form>
            </div>
          </section>

          <section className="card">
            <div className="card-header">
              <div>
                <h2 className="card-title">Your Reports</h2>
                <p className="card-subtitle">Documents you have uploaded.</p>
              </div>
              <span className="badge badge-teal">{reports.length} total</span>
            </div>
            <div className="card-body">
              {loading ? (
                <p className="muted">Loading reports...</p>
              ) : reports.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-state-icon" aria-hidden="true">
                    📄
                  </div>
                  <p>No reports yet. Upload your first report above.</p>
                </div>
              ) : (
                <div className="report-list">
                  {reports.map((report) => (
                    <div
                      key={report.id}
                      className={`report-item ${selectedReportId === report.id ? 'selected' : ''}`}
                      onClick={() => selectReport(report.id)}
                      role="button"
                      tabIndex={0}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter' || e.key === ' ') {
                          e.preventDefault();
                          selectReport(report.id);
                        }
                      }}
                    >
                    <div className="report-item-info">
                      <p className="report-item-name">{report.originalFilename || 'Report'}</p>
                      <p className="report-item-meta">
                        {report.fileType || 'file'} · Uploaded {formatDate(report.uploadedAt)}
                      </p>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                      <span className={statusBadge(report.uploadStatus)}>
                        {report.uploadStatus || 'UPLOADED'}
                      </span>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={(e) => {
                          e.stopPropagation();
                          selectReport(report.id);
                        }}
                      >
                        View
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={async (e) => {
                          e.stopPropagation();
                          if (!window.confirm('Delete this report?')) return;
                          try {
                            await api.delete(`/reports/${report.id}`);
                            await loadReports();
                            if (selectedReportId === report.id) setSelectedReportId(null);
                          } catch (err) {
                            setError(err.response?.data?.message || 'Failed to delete report');
                          }
                        }}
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

          {selectedReportId && (
            <section className="card card-hover mt-4 fade-in">
              <div className="card-header">
                <div>
                  <h2 className="card-title">Report Details</h2>
                  <p className="card-subtitle">
                    Measurements, visit summaries, and follow-ups for this report.
                  </p>
                </div>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={() => setSelectedReportId(null)}
                >
                  Back to Reports
                </button>
              </div>
              <div className="card-body">
                <div className="grid grid-2">
                  <div className="form">
                    <h3 style={{ fontSize: '1rem', marginBottom: '0.75rem', fontWeight: 700 }}>
                      Add Measurement
                    </h3>
                    <form onSubmit={handleAddMeasurement} className="form">
                      <div className="form-row">
                        <div className="form-group">
                          <label className="form-label" htmlFor="m-test-name">
                            Test name
                          </label>
                          <input
                            id="m-test-name"
                            type="text"
                            required
                            value={mTestName}
                            onChange={(e) => setMTestName(e.target.value)}
                            className="form-input"
                            placeholder="e.g., Blood Pressure"
                          />
                        </div>
                        <div className="form-group">
                          <label className="form-label" htmlFor="m-value">
                            Value
                          </label>
                          <input
                            id="m-value"
                            type="text"
                            required
                            value={mValue}
                            onChange={(e) => setMValue(e.target.value)}
                            className="form-input"
                            placeholder="e.g., 120"
                          />
                        </div>
                      </div>
                      <div className="form-row">
                        <div className="form-group">
                          <label className="form-label" htmlFor="m-unit">
                            Unit
                          </label>
                          <input
                            id="m-unit"
                            type="text"
                            value={mUnit}
                            onChange={(e) => setMUnit(e.target.value)}
                            className="form-input"
                            placeholder="e.g., mmHg"
                          />
                        </div>
                        <div className="form-group">
                          <label className="form-label" htmlFor="m-ref-min">
                            Reference min
                          </label>
                          <input
                            id="m-ref-min"
                            type="text"
                            value={mRefMin}
                            onChange={(e) => setMRefMin(e.target.value)}
                            className="form-input"
                            placeholder="e.g., 90"
                          />
                        </div>
                        <div className="form-group">
                          <label className="form-label" htmlFor="m-ref-max">
                            Reference max
                          </label>
                          <input
                            id="m-ref-max"
                            type="text"
                            value={mRefMax}
                            onChange={(e) => setMRefMax(e.target.value)}
                            className="form-input"
                            placeholder="e.g., 140"
                          />
                        </div>
                      </div>
                      <div className="form-row">
                        <div className="form-group">
                          <label className="form-label" htmlFor="m-test-date">
                            Test date
                          </label>
                          <input
                            id="m-test-date"
                            type="date"
                            required
                            value={mTestDate}
                            onChange={(e) => setMTestDate(e.target.value)}
                            className="form-input"
                          />
                        </div>
                      </div>
                      <button type="submit" className="btn btn-primary" disabled={addingMeasurement}>
                        {addingMeasurement ? 'Adding...' : 'Add Measurement'}
                      </button>
                    </form>
                  </div>

                  <div className="card card-flat">
                    <h3 style={{ fontSize: '1rem', marginBottom: '0.75rem', fontWeight: 700 }}>
                      Measurements
                    </h3>
                    <div className="member-table-wrap" style={{ maxHeight: '300px', overflowY: 'auto', overflowX: measurements.length === 0 ? 'hidden' : 'auto' }}>
                      <table className="member-table">
                        <thead>
                          <tr>
                            <th scope="col">Test</th>
                            <th scope="col">Value</th>
                            <th scope="col">Unit</th>
                            <th scope="col">Reference</th>
                            <th scope="col">Date</th>
                            <th scope="col">Status</th>
                          </tr>
                        </thead>
                        <tbody>
                          {measurements.length === 0 ? (
                            <tr>
                              <td colSpan={6} className="text-center muted" style={{ padding: '1.5rem' }}>
                                No measurements yet. Add one above.
                              </td>
                            </tr>
                          ) : (
                            measurements.map((m) => (
                              <tr key={m.id}>
                                <td>{m.testName}</td>
                                <td>{m.value}</td>
                                <td>{m.unit || '—'}</td>
                                <td>
                                  {(m.referenceMin || m.referenceMax)
                                    ? `${m.referenceMin || '—'} – ${m.referenceMax || '—'}`
                                    : '—'}
                                </td>
                                <td>{formatDateShort(m.testDate)}</td>
                                <td>
                                  <span className={measurementStatusBadge(m.status)}>
                                    {m.status || 'UNKNOWN'}
                                  </span>
                                </td>
                              </tr>
                            ))
                          )}
                        </tbody>
                      </table>
                    </div>
                  </div>
                </div>

                <div className="grid grid-2 mt-4">
                  <div className="form">
                    <h3 style={{ fontSize: '1rem', marginBottom: '0.75rem', fontWeight: 700 }}>
                      Add Visit Summary
                    </h3>
                    <form onSubmit={handleAddVisit} className="form">
                      <div className="form-row">
                        <div className="form-group">
                          <label className="form-label" htmlFor="v-visit-date">
                            Visit date <span style={{ color: 'var(--danger)' }}>*</span>
                          </label>
                          <input
                            id="v-visit-date"
                            type="date"
                            value={vVisitDate}
                            onChange={(e) => setVVisitDate(e.target.value)}
                            className="form-input"
                          />
                          {vErrors.visitDate && (
                            <span className="field-error">{vErrors.visitDate}</span>
                          )}
                        </div>
                        <div className="form-group">
                          <label className="form-label" htmlFor="v-doctor-name">
                            Doctor name <span style={{ color: 'var(--danger)' }}>*</span>
                          </label>
                          <input
                            id="v-doctor-name"
                            type="text"
                            value={vDoctorName}
                            onChange={(e) => setVDoctorName(e.target.value)}
                            className="form-input"
                            placeholder="e.g., Dr. Smith"
                          />
                          {vErrors.doctorName && (
                            <span className="field-error">{vErrors.doctorName}</span>
                          )}
                        </div>
                      </div>
                      <div className="form-row">
                        <div className="form-group">
                          <label className="form-label" htmlFor="v-purpose">
                            Purpose
                          </label>
                          <input
                            id="v-purpose"
                            type="text"
                            value={vPurpose}
                            onChange={(e) => setVPurpose(e.target.value)}
                            className="form-input"
                            placeholder="e.g., Annual checkup"
                          />
                        </div>
                      </div>
                      <div className="form-row">
                        <div className="form-group">
                          <label className="form-label" htmlFor="v-findings">
                            Findings
                          </label>
                          <input
                            id="v-findings"
                            type="text"
                            value={vFindings}
                            onChange={(e) => setVFindings(e.target.value)}
                            className="form-input"
                            placeholder="e.g., Stable"
                          />
                        </div>
                        <div className="form-group">
                          <label className="form-label" htmlFor="v-recommendations">
                            Recommendations
                          </label>
                          <input
                            id="v-recommendations"
                            type="text"
                            value={vRecommendations}
                            onChange={(e) => setVRecommendations(e.target.value)}
                            className="form-input"
                            placeholder="e.g., Continue meds"
                          />
                        </div>
                      </div>
                      <div className="form-row">
                        <div className="form-group">
                          <label className="form-label" htmlFor="v-next-visit-date">
                            Next visit date
                          </label>
                          <input
                            id="v-next-visit-date"
                            type="date"
                            value={vNextVisitDate}
                            onChange={(e) => setVNextVisitDate(e.target.value)}
                            className="form-input"
                          />
                        </div>
                        <div className="form-group">
                          <label className="form-label" htmlFor="v-summary-text">
                            Summary text
                          </label>
                          <input
                            id="v-summary-text"
                            type="text"
                            value={vSummaryText}
                            onChange={(e) => setVSummaryText(e.target.value)}
                            className="form-input"
                            placeholder="e.g., Visit summary text"
                          />
                        </div>
                      </div>
                      <button type="submit" className="btn btn-primary" disabled={addingVisit}>
                        {addingVisit ? 'Adding...' : 'Add Visit Summary'}
                      </button>
                    </form>
                  </div>

                  <div className="card card-flat">
                    <h3 style={{ fontSize: '1rem', marginBottom: '0.75rem', fontWeight: 700 }}>
                      Visit Summaries
                    </h3>
                    <div className="member-table-wrap" style={{ maxHeight: '300px', overflowY: 'auto', overflowX: visits.length === 0 ? 'hidden' : 'auto' }}>
                      <table className="member-table">
                        <thead>
                          <tr>
                            <th scope="col">Date</th>
                            <th scope="col">Doctor</th>
                            <th scope="col">Purpose</th>
                            <th scope="col">Next Visit</th>
                          </tr>
                        </thead>
                        <tbody>
                          {visits.length === 0 ? (
                            <tr>
                              <td colSpan={4} className="text-center muted" style={{ padding: '1.5rem' }}>
                                No visit summaries yet. Add one above.
                              </td>
                            </tr>
                          ) : (
                            visits.map((v) => (
                              <tr key={v.id}>
                                <td>{formatDateShort(v.visitDate)}</td>
                                <td>{v.doctorName || '—'}</td>
                                <td>{v.purpose || '—'}</td>
                                <td>{v.nextVisitDate ? formatDateShort(v.nextVisitDate) : '—'}</td>
                              </tr>
                            ))
                          )}
                        </tbody>
                      </table>
                    </div>
                  </div>
                </div>
              </div>
            </section>
          )}
        </div>
      </main>
    </div>
  );
}