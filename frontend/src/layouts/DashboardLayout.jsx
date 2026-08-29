import { NavLink } from 'react-router-dom';
import Logo from '../components/Logo.jsx';
import CoreSample from '../components/CoreSample.jsx';
import NotificationBell from '../components/NotificationBell.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { ROLE_LABELS } from '../constants/roles.js';
import './DashboardLayout.css';

/**
 * Shared shell for all three department dashboards (spec section 5).
 * navItems: [{ label, to }]. Notification bell shown only for roles that
 * receive department-to-department notifications per spec section 5/29
 * (Accounts and Technical - BD is the origin of most events, not a recipient).
 */
export default function DashboardLayout({ pageTitle, navItems, showNotifications, children }) {
  const { employee, logout } = useAuth();

  return (
    <div className="dash">
      <aside className="dash__sidebar">
        <div className="dash__sidebar-top">
          <Logo variant="dark" />
        </div>

        <div className="dash__employee">
          <div className="dash__avatar">
            {employee?.fullName
              ?.split(' ')
              .map((p) => p[0])
              .slice(0, 2)
              .join('')}
          </div>
          <div>
            <div className="dash__employee-name">{employee?.fullName}</div>
            <div className="dash__employee-meta">
              {employee?.employeeCode} · {ROLE_LABELS[employee?.role]}
            </div>
          </div>
        </div>

        <nav className="dash__nav">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `dash__nav-item${isActive ? ' dash__nav-item--active' : ''}`}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="dash__sidebar-footer">
          <CoreSample height={20} />
          <button className="dash__logout" onClick={logout}>
            Log out
          </button>
        </div>
      </aside>

      <div className="dash__body">
        <header className="dash__topbar">
          <h1 className="dash__page-title">{pageTitle}</h1>
          {showNotifications && <NotificationBell />}
        </header>
        <main className="dash__main">{children}</main>
      </div>
    </div>
  );
}
