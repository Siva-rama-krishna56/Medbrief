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
  const [vErrors, setVErrors] = useState({});

  // extracted measurements
  const [extracted, setExtracted] = useState([]);
  const [showExtractModal, setShowExtractModal] = useState(false);
  const [extracting, setExtracting] = useState(false);
  const [savingExtracted, setSavingExtracted] = useState(false);
  const [showExplainModal, setShowExplainModal] = useState(false);
  const [explanations, setExplanations] = useState([]);
  const [explainLoading, setExplainLoading] = useState(false);
  const [explainError, setExplainError] = useState('');

  // family member filter
  const [familyMembers, setFamilyMembers] = useState([]);
  const [selectedMemberId, setSelectedMemberId] = useState(null);
  const [uploadMemberId, setUploadMemberId] = useState(null);

  useEffect(() => {
    loadReports();
    loadFamilyMembers();
  }, []);

  const loadReports = async (memberId) => {
    setLoading(true);
    try {
      const params = memberId ? { params: { familyMemberId: memberId } } : {};
      const res = await api.get('/reports', params);
      setReports(res.data);
      setError('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load reports');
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
        } catch {
          // ignore
        }
      }
      setFamilyMembers(allMembers);
    } catch {
      // ignore
    }
  };

  const handleMemberFilterChange = (e) => {
    const val = e.target.value;
    const memberId = val === 'all' ? null : Number(val);
    setSelectedMemberId(memberId);
    loadReports(memberId);
  };

  const memberNameById = (id) => {
    if (!id) return null;
    const m = familyMembers.find((fm) => fm.id === id);
    return m ? m.fullName : null;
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
    if (uploadMemberId) formData.append('familyMemberId', uploadMemberId);
    await api.post('/reports/upload', formData);
    setFile(null);
    setUploadMemberId(null);
    form.reset();
    await loadReports(selectedMemberId);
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
      setVErrors({});
      await loadVisits(selectedReportId);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add visit summary');
    } finally {
      setAddingVisit(false);
    }
  };

  const handleExtract = async () => {
    if (!selectedReportId) return;
    setExtracting(true);
    setError('');
    try {
      const res = await api.post(`/reports/${selectedReportId}/extract-measurements`);
      const items = (res.data || []).map((m, idx) => ({ ...m, _checked: true, _key: idx }));
      setExtracted(items);
      setShowExtractModal(true);
      if (items.length === 0) {
        setError('No measurements could be extracted from this PDF. You can still add them manually.');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to extract measurements from PDF');
    } finally {
      setExtracting(false);
    }
  };

  const handleExplain = async (reportId) => {
    setExplainLoading(true);
    setExplainError('');
    setExplanations([]);
    setShowExplainModal(true);
    try {
      const res = await api.get(`/reports/${reportId}/explanations`);
      setExplanations(res.data || []);
    } catch (err) {
      setExplainError(err.response?.data?.message || 'Failed to load explanations');
    } finally {
      setExplainLoading(false);
    }
  };

  const handleSaveExtracted = async () => {
    if (!selectedReportId) return;
    const selected = extracted.filter((m) => m._checked);
    if (selected.length === 0) {
      setError('Please select at least one measurement to save.');
      return;
    }
    setSavingExtracted(true);
    setError('');
    try {
      await api.post(`/reports/${selectedReportId}/measurements/bulk`, selected.map(({ _checked, _key, ...m }) => m));
      setShowExtractModal(false);
      setExtracted([]);
      await loadMeasurements(selectedReportId);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save extracted measurements');
    } finally {
      setSavingExtracted(false);
    }
  };

  const updateExtracted = (idx, field, value) => {
    setExtracted((prev) => prev.map((m, i) => (i === idx ? { ...m, [field]: value } : m)));
  };

  const toggleExtracted = (idx) => {
    setExtracted((prev) => prev.map((m, i) => (i === idx ? { ...m, _checked: !m._checked } : m)));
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
                    <label className={`dropzone ${file ? 'has-file' : ''}`}>
                      <input
                        id="report-file"
                        type="file"
                        onChange={(e) => setFile(e.target.files?.[0] || null)}
                        className="file-input"
                        style={{ display: 'none' }}
                      />
                      <div className="dropzone-icon" aria-hidden="true">📄</div>
                      <div className="dropzone-title">
                        {file ? file.name : 'Click to choose a report file'}
                      </div>
                      <div className="dropzone-hint">
                        {file ? 'Click the file name to change it, or press the button below.' : 'PDF or image · up to 25 MB'}
                      </div>
                      {file && (
                        <span className="dropzone-file">
                          ✔ Selected
                        </span>
                      )}
                    </label>
                  </div>
                 {familyMembers.length > 0 && (
                   <div className="form-group">
                     <label className="form-label" htmlFor="upload-member">
                       Family member (optional)
                     </label>
                     <select
                       id="upload-member"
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
{report.familyMemberId && (
                            <span className="member-pill">
                              {familyMembers.find((m) => m.id === report.familyMemberId)?.fullName || 'Member'}
                            </span>
                          )}
                      </div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                        <span className={statusBadge(report.uploadStatus)}>
                          {report.uploadStatus || 'UPLOADED'}
                        </span>
                        {selectedReportId === report.id && (
                          <button
                            type="button"
                            className="btn btn-secondary btn-sm"
                            onClick={(e) => {
                              e.stopPropagation();
                              handleExtract();
                            }}
                          >
                            {extracting ? 'Extracting...' : 'Auto-Extract'}
                          </button>
                        )}
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={(e) => {
                            e.stopPropagation();
                            handleExplain(report.id);
                          }}
                        >
                          Explain
                        </button>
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
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      onClick={handleExtract}
                      disabled={extracting}
                      style={{ marginBottom: '0.75rem' }}
                    >
                      {extracting ? 'Extracting...' : 'Auto-Extract from PDF'}
                    </button>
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
                                No measurements yet. Add one above or auto-extract from PDF.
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
                                  <span className="status-pill status-admin" style={{ marginRight: '0.35rem' }}>
                                    {m.riskStatus || 'UNKNOWN'}
                                  </span>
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

          {showExtractModal && (
            <div
              style={{
                position: 'fixed',
                inset: 0,
                background: 'rgba(15, 23, 42, 0.5)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                zIndex: 1000,
                padding: '1rem',
              }}
            >
              <div
                className="card"
                style={{
                  width: '100%',
                  maxWidth: '720px',
                  maxHeight: '80vh',
                  overflow: 'auto',
                  padding: '1.5rem',
                }}
              >
                <h2 className="card-title" style={{ marginBottom: '0.5rem' }}>
                  Extracted Measurements Preview
                </h2>
                <p className="muted" style={{ marginBottom: '1rem', fontSize: '0.875rem' }}>
                  Review and edit the extracted measurements. Uncheck any you don't want to save.
                </p>

                {extracted.length === 0 ? (
                  <div className="empty-state">
                    <p>No measurements could be extracted from this PDF. You can still add them manually.</p>
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                    {extracted.map((m, idx) => (
                      <div
                        key={m._key}
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          gap: '0.5rem',
                          flexWrap: 'wrap',
                          padding: '0.75rem',
                          border: '1px solid var(--border)',
                          borderRadius: 'var(--radius-sm)',
                          background: m._checked ? 'var(--surface)' : 'var(--bg-alt)',
                          opacity: m._checked ? 1 : 0.6,
                        }}
                      >
                        <input
                          type="checkbox"
                          checked={m._checked}
                          onChange={() => toggleExtracted(idx)}
                          style={{ width: 'auto' }}
                        />
                        <input
                          type="text"
                          value={m.testName || ''}
                          onChange={(e) => updateExtracted(idx, 'testName', e.target.value)}
                          placeholder="Test name"
                          className="form-input"
                          style={{ flex: '1 1 120px', minWidth: '100px' }}
                        />
                        <input
                          type="text"
                          value={m.value || ''}
                          onChange={(e) => updateExtracted(idx, 'value', e.target.value)}
                          placeholder="Value"
                          className="form-input"
                          style={{ flex: '0 1 80px', minWidth: '60px' }}
                        />
                        <input
                          type="text"
                          value={m.unit || ''}
                          onChange={(e) => updateExtracted(idx, 'unit', e.target.value)}
                          placeholder="Unit"
                          className="form-input"
                          style={{ flex: '0 1 70px', minWidth: '50px' }}
                        />
                        <input
                          type="text"
                          value={m.referenceMin || ''}
                          onChange={(e) => updateExtracted(idx, 'referenceMin', e.target.value)}
                          placeholder="Min"
                          className="form-input"
                          style={{ flex: '0 1 60px', minWidth: '50px' }}
                        />
                        <input
                          type="text"
                          value={m.referenceMax || ''}
                          onChange={(e) => updateExtracted(idx, 'referenceMax', e.target.value)}
                          placeholder="Max"
                          className="form-input"
                          style={{ flex: '0 1 60px', minWidth: '50px' }}
                        />
                        <input
                          type="date"
                          value={m.testDate || ''}
                          onChange={(e) => updateExtracted(idx, 'testDate', e.target.value)}
                          className="form-input"
                          style={{ flex: '0 1 130px', minWidth: '120px' }}
                        />
                      </div>
                    ))}
                  </div>
                )}

                <div style={{ display: 'flex', gap: '0.75rem', marginTop: '1.25rem', justifyContent: 'flex-end' }}>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => {
                      setShowExtractModal(false);
                      setExtracted([]);
                    }}
                  >
                    Cancel
                  </button>
                  {extracted.length > 0 && (
                    <button
                      type="button"
                      className="btn btn-primary"
                      onClick={handleSaveExtracted}
                      disabled={savingExtracted}
                    >
                      {savingExtracted ? 'Saving...' : 'Save Selected'}
                    </button>
                  )}
                </div>
              </div>
            </div>
          )}

          {showExplainModal && (
            <div
              style={{
                position: 'fixed',
                inset: 0,
                background: 'rgba(15, 23, 42, 0.5)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                zIndex: 1000,
                padding: '1rem',
              }}
            >
              <div
                className="card"
                style={{
                  width: '100%',
                  maxWidth: '820px',
                  maxHeight: '85vh',
                  overflow: 'auto',
                  padding: '1.5rem',
                }}
              >
                <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: '1rem', marginBottom: '0.75rem' }}>
                  <div>
                    <h2 className="card-title" style={{ marginBottom: '0.25rem' }}>Explanation in Simple English</h2>
                    <p className="muted" style={{ fontSize: '0.875rem', margin: 0 }}>
                      Plain-language context for each lab result. For informational purposes only—not a medical diagnosis.
                    </p>
                  </div>
                  <button type="button" className="btn btn-ghost btn-sm" onClick={() => { setShowExplainModal(false); setExplanations([]); }}>
                    Close
                  </button>
                </div>

                {explainLoading ? (
                  <p className="muted">Loading explanations...</p>
                ) : explainError ? (
                  <div className="alert alert-error">{explainError}</div>
                ) : explanations.length === 0 ? (
                  <div className="empty-state">
                    <div className="empty-state-icon" aria-hidden="true">🧪</div>
                    <p>No measurements available for explanation in this report.</p>
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                    {explanations.map((item, idx) => (
                      <div key={`${item.testName}-${idx}`} className="card card-flat" style={{ padding: '1rem' }}>
                        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '0.75rem', flexWrap: 'wrap', marginBottom: '0.5rem' }}>
                          <h3 style={{ fontSize: '1rem', fontWeight: 700, margin: 0 }}>{item.displayName}</h3>
                          <span className={`status-pill ${item.riskStatus === 'NORMAL' ? 'status-active' : item.riskStatus === 'LOW' ? 'status-due' : 'status-overdue'}`}>
                            {item.riskStatus || 'UNKNOWN'}
                          </span>
                        </div>
                        <p style={{ margin: '0.25rem 0', fontSize: '1.05rem', fontWeight: 600 }}>
                          {item.value} {item.unit || ''}
                          <span className="muted" style={{ fontSize: '0.85rem', fontWeight: 400 }}>
                            {' '}(range: {item.referenceMin || '—'} – {item.referenceMax || '—'})
                          </span>
                        </p>
                        <p className="muted" style={{ fontSize: '0.875rem', margin: '0.35rem 0' }}>
                          <strong>What it measures:</strong> {item.whatItMeasures}
                        </p>
                        <p style={{ fontSize: '0.9rem', margin: '0.35rem 0' }}>
                          {item.plainEnglishInterpretation}
                        </p>
                        <p className="muted" style={{ fontSize: '0.8rem', margin: '0.25rem 0' }}>
                          {item.normalRangeHint}
                        </p>
                        <p style={{ fontSize: '0.85rem', margin: '0.35rem 0 0', fontWeight: 600 }}>
                          Next step: {item.nextStep}
                        </p>
                      </div>
                    ))}
                  </div>
                )}

                <p className="muted" style={{ fontSize: '0.75rem', marginTop: '1rem', borderTop: '1px solid var(--border)', paddingTop: '0.75rem' }}>
                  Disclaimer: This information is for educational purposes only and is not a medical diagnosis. Always consult a qualified healthcare professional about your results.
                </p>
              </div>
            </div>
          )}

        </div>
      </main>
    </div>
  );
}
