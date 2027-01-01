import { useState } from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Icons = {
  dashboard: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="7" height="7"></rect>
      <rect x="14" y="3" width="7" height="7"></rect>
      <rect x="14" y="14" width="7" height="7"></rect>
      <rect x="3" y="14" width="7" height="7"></rect>
    </svg>
  ),
  family: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
      <circle cx="12" cy="7" r="4"></circle>
    </svg>
  ),
  reports: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
      <polyline points="14 2 14 8 20 8"></polyline>
    </svg>
  ),
  medicines: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M12 22h4a2 2 0 0 0 2-2v-5a5 5 0 0 0-5-5h-4a5 5 0 0 0-5 5v5a2 2 0 0 0 2 2z"></path>
      <circle cx="12" cy="7" r="3"></circle>
    </svg>
  ),
  comparison: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <line x1="12" y1="2" x2="12" y2="22"></line>
      <path d="M20 13H4M14 20l-5-5 5-5"></path>
    </svg>
  ),
  monitoring: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M3 3v18h18"></path>
      <path d="M7 15l4-4 3 3 5-6"></path>
    </svg>
  ),
  doctor: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
      <polyline points="14 2 14 8 20 8"></polyline>
      <line x1="16" y1="13" x2="8" y2="13"></line>
      <line x1="16" y1="17" x2="8" y2="17"></line>
    </svg>
  ),
  followups: (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M12 2v20"></path>
      <path d="m5 9 7 7 7-7"></path>
      <line x1="12" y1="2" x2="12" y2="12"></line>
    </svg>
  ),
};

export default function Sidebar() {
  const { user, logout } = useAuth();
  const [collapsed, setCollapsed] = useState(false);

  const initials = (user?.fullName || user?.email || 'U')
    .split(' ')
    .map((part) => part.charAt(0))
    .slice(0, 2)
    .join('')
    .toUpperCase();

  return (
    <aside className={`sidebar ${collapsed ? 'collapsed' : ''}`}>
      <div className="sidebar-brand">
        <button
          type="button"
          className="sidebar-collapse"
          onClick={() => setCollapsed((c) => !c)}
          aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
          title={collapsed ? 'Expand' : 'Collapse'}
        >
          {collapsed ? '›' : '‹'}
        </button>
        <div className="sidebar-brand-mark" aria-hidden="true">
          ✚
        </div>
        <div className="sidebar-brand-text">
          <span className="sidebar-brand-name">MedBrief</span>
          <span className="sidebar-brand-sub">Family Health</span>
        </div>
      </div>

      <nav className="sidebar-nav" aria-label="Main navigation">
        <span className="sidebar-section-label">Workspace</span>
        <NavLink
          to="/"
          end
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.dashboard}
          </span>
          <span>Dashboard</span>
        </NavLink>
        <NavLink
          to="/family"
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.family}
          </span>
          <span>Family Profiles</span>
        </NavLink>
        <NavLink
          to="/reports"
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.reports}
          </span>
          <span>Reports</span>
        </NavLink>
        <NavLink
          to="/medicines"
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.medicines}
          </span>
          <span>Medicines</span>
        </NavLink>
        <NavLink
          to="/comparison"
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.comparison}
          </span>
          <span>Measurement Comparison</span>
        </NavLink>
        <NavLink
          to="/monitoring"
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.monitoring}
          </span>
          <span>Health Monitoring</span>
        </NavLink>
        <NavLink
          to="/doctor-summary"
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.doctor}
          </span>
          <span>Doctor Summary</span>
        </NavLink>
        <NavLink
          to="/followups"
          className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
        >
          <span className="nav-link-icon" aria-hidden="true">
            {Icons.followups}
          </span>
          <span>Follow-Ups</span>
        </NavLink>
      </nav>

      <div className="sidebar-footer">
        <div className="sidebar-user">
          <div className="sidebar-avatar" aria-hidden="true">
            {initials}
          </div>
          <div className="sidebar-user-info">
            <span className="sidebar-user-name">{user?.fullName || 'Account'}</span>
            <span className="sidebar-user-email">{user?.email || ''}</span>
          </div>
        </div>
        <button type="button" className="sidebar-signout" onClick={logout}>
          Sign out
        </button>
      </div>
    </aside>
  );
}