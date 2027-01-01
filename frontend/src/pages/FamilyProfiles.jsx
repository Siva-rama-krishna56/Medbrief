import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import Sidebar from '../components/Sidebar';

export default function FamilyProfiles() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [families, setFamilies] = useState([]);
  const [members, setMembers] = useState([]);
  const [selectedFamilyId, setSelectedFamilyId] = useState(null);
  const [newFamilyName, setNewFamilyName] = useState('');
  const [newMemberName, setNewMemberName] = useState('');
  const [newMemberRelation, setNewMemberRelation] = useState('');
  const [error, setError] = useState('');
  const [loading] = useState(false);

  const [errors, setErrors] = useState({});

  useEffect(() => {
    loadFamilies();
  }, []);

  const loadFamilies = async () => {
    try {
      const res = await api.get('/families');
      setFamilies(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load families');
    }
  };

  const loadMembers = async (familyId) => {
    try {
      const res = await api.get(`/families/${familyId}/members`);
      setMembers(res.data);
      setSelectedFamilyId(familyId);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load members');
    }
  };

  const handleCreateFamily = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const res = await api.post('/families', { name: newFamilyName });
      setFamilies([...families, res.data]);
      setNewFamilyName('');
      loadMembers(res.data.id);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create family');
    }
  };

  const handleAddMember = async (e) => {
    e.preventDefault();
    const newErrors = {};
    if (!newMemberName.trim()) newErrors.name = 'Member full name is required';
    if (!newMemberRelation) newErrors.relation = 'Relation is required';
    setErrors(newErrors);
    if (Object.keys(newErrors).length > 0) return;
    if (!selectedFamilyId) return;
    setError('');
    try {
      const res = await api.post(`/families/${selectedFamilyId}/members`, {
        fullName: newMemberName,
        relation: newMemberRelation,
      });
      setMembers([...members, res.data]);
      setNewMemberName('');
      setNewMemberRelation('');
      setErrors({});
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add member');
    }
  };

  const handleDeleteFamily = async (familyId) => {
    if (!window.confirm('Delete this family? All members will be removed.')) return;
    setError('');
    try {
      await api.delete(`/families/${familyId}`);
      setFamilies(families.filter((f) => f.id !== familyId));
      if (selectedFamilyId === familyId) {
        setSelectedFamilyId(null);
        setMembers([]);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete family');
    }
  };

  const handleDeleteMember = async (memberUserId) => {
    if (!window.confirm('Remove this member from the family?')) return;
    if (!selectedFamilyId) return;
    setError('');
    try {
      await api.delete(`/families/${selectedFamilyId}/members/${memberUserId}`);
      setMembers(members.filter((m) => m.userId !== memberUserId));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to remove member');
    }
  };

  return (
    <div className="app-shell">
      <Sidebar />
      <main className="main-content">
        <div className="page-wrapper fade-in">
          <header className="page-header">
            <div className="page-header-text">
              <h1 className="page-title">Family Health Profiles</h1>
              <p className="page-subtitle">
                Manage your family members' health records. You can add family members without
                requiring them to have separate login accounts.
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
                  <h2 className="card-title">Create Family</h2>
                  <p className="card-subtitle">Give your family a shared name to get started.</p>
                </div>
              </div>
              <div className="card-body">
                <form onSubmit={handleCreateFamily} className="form">
                  <div className="form-group">
                    <label className="form-label" htmlFor="new-family-name">
                      Family name
                    </label>
                    <input
                      id="new-family-name"
                      type="text"
                      placeholder="e.g., Smith Family"
                      value={newFamilyName}
                      onChange={(e) => setNewFamilyName(e.target.value)}
                      className="form-input"
                    />
                  </div>
                  <button type="submit" className="btn btn-primary">
                    Create Family
                  </button>
                </form>
              </div>
            </section>

            <section className="card card-hover">
              <div className="card-header">
                <div>
                  <h2 className="card-title">Your Families</h2>
                  <p className="card-subtitle">Select a family to view its members.</p>
                </div>
                <span className="badge badge-teal">{families.length} total</span>
              </div>
              <div className="card-body">
                {families.length === 0 ? (
                  <div className="empty-state">
                    <div className="empty-state-icon" aria-hidden="true">
                      🏠
                    </div>
                    <p>No families yet. Create one above to get started.</p>
                  </div>
                ) : (
                  <div className="family-list">
                    {families.map((family) => (
                      <div
                        key={family.id}
                        className={`family-card ${selectedFamilyId === family.id ? 'selected' : ''}`}
                        onClick={() => loadMembers(family.id)}
                        role="button"
                        tabIndex={0}
                        onKeyDown={(e) => {
                          if (e.key === 'Enter' || e.key === ' ') {
                            e.preventDefault();
                            loadMembers(family.id);
                          }
                        }}
                      >
                        <div className="family-card-info">
                          <p className="family-card-name">{family.name}</p>
                          <p className="family-card-meta">Family ID: {family.id}</p>
                        </div>
                        <div style={{ display: 'flex', gap: '0.5rem' }}>
                          <button
                            type="button"
                            className="btn btn-primary btn-sm"
                            onClick={(e) => {
                              e.stopPropagation();
                              loadMembers(family.id);
                            }}
                          >
                            View Members
                          </button>
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={(e) => {
                              e.stopPropagation();
                              handleDeleteFamily(family.id);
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
          </div>

          {selectedFamilyId && (
            <section className="card mt-4 fade-in">
              <div className="card-header">
                <div>
                  <h2 className="card-title">Family Members</h2>
                  <p className="card-subtitle">Add members and review their details.</p>
                </div>
                <button type="button" className="btn btn-secondary btn-sm" onClick={() => setSelectedFamilyId(null)}>
                  Back to Families
                </button>
              </div>
              <div className="card-body">
                <div className="grid grid-2 mb-3">
                  <form onSubmit={handleAddMember} className="form">
                    <div className="form-group">
                      <label className="form-label" htmlFor="new-member-name">
                        Member full name <span style={{ color: 'var(--danger)' }}>*</span>
                      </label>
                      <input
                        id="new-member-name"
                        type="text"
                        placeholder="Member full name"
                        value={newMemberName}
                        onChange={(e) => setNewMemberName(e.target.value)}
                        className="form-input"
                      />
                      {errors.name && (
                        <span className="field-error">{errors.name}</span>
                      )}
                    </div>
                    <div className="form-group">
                      <label className="form-label" htmlFor="new-member-relation">
                        Relation <span style={{ color: 'var(--danger)' }}>*</span>
                      </label>
                      <select
                        id="new-member-relation"
                        value={newMemberRelation}
                        onChange={(e) => setNewMemberRelation(e.target.value)}
                        className="form-input"
                      >
                        <option value="">Select relation</option>
                        <option value="Self">Self</option>
                        <option value="Spouse">Spouse</option>
                        <option value="Child">Child</option>
                        <option value="Parent">Parent</option>
                        <option value="Other">Other</option>
                      </select>
                      {errors.relation && (
                        <span className="field-error">{errors.relation}</span>
                      )}
                    </div>
                    <button type="submit" className="btn btn-primary">
                      Add Member
                    </button>
                  </form>

                  <div className="card card-flat" style={{ padding: '1.25rem' }}>
                    <h3 className="card-title mb-2">Member details</h3>
                    {members.length === 0 ? (
                      <div className="empty-state" style={{ padding: '1.5rem' }}>
                        <div className="empty-state-icon" aria-hidden="true">👥</div>
                        <p className="empty-state-text mb-0">No members yet. Add your first family member above.</p>
                      </div>
                    ) : (
                      <p className="muted mb-0">
                        {members.length} {members.length === 1 ? 'member' : 'members'} in this family.
                      </p>
                    )}
                  </div>
                </div>

                <div className="member-grid">
                  {members.length === 0 ? (
                    <div className="empty-state" style={{ gridColumn: '1 / -1' }}>
                      <div className="empty-state-icon" aria-hidden="true">👥</div>
                      <div className="empty-state-title">No members yet</div>
                      <p className="empty-state-text">Add your first family member to start managing health records together.</p>
                    </div>
                  ) : (
                    members.map((member) => {
                      const initials = (member.fullName || '?')
                        .split(' ')
                        .map((p) => p.charAt(0))
                        .slice(0, 2)
                        .join('')
                        .toUpperCase();
                      const roleClass =
                        member.roleInFamily === 'HEAD' ? 'bg-slate'
                        : member.roleInFamily === 'CHILD' ? 'bg-blue'
                        : member.roleInFamily === 'SPOUSE' ? 'bg-amber'
                        : 'bg-slate';
                      return (
                        <div key={member.id} className="member-grid-item">
                          <div className={`member-avatar ${roleClass}`} aria-hidden="true">
                            {initials}
                          </div>
                          <div className="min-width-0 flex-1">
                            <p className="member-name mb-0">{member.fullName}</p>
                            <p className="member-meta mb-0">
                              {member.relation || '—'} · {member.roleInFamily || '—'}
                            </p>
                            {member.email && <p className="member-meta mb-0">{member.email}</p>}
                          </div>
                          <div className="flex-col items-center">
                            <span className="badge badge-blue">{member.roleInFamily || '—'}</span>
                            {member.roleInFamily !== 'HEAD' ? (
                              <button
                                type="button"
                                className="btn btn-danger btn-sm"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  handleDeleteMember(member.userId);
                                }}
                              >
                                Delete
                              </button>
                            ) : (
                              <span className="text-muted" style={{ fontSize: '0.75rem' }}>Head</span>
                            )}
                          </div>
                        </div>
                      );
                    })
                  )}
                </div>
              </div>
            </section>
          )}
        </div>
      </main>
    </div>
  );
}