import { useState } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth.jsx';
import Icon from './Icon.jsx';

const NAV = [
  { to: '/', label: 'Home', icon: 'home', end: true },
  { to: '/books', label: 'Books', icon: 'books' },
  { to: '/copies', label: 'Copies', icon: 'copies' },
  { to: '/borrows', label: 'Borrow requests', icon: 'borrow' },
  { to: '/members', label: 'Members', icon: 'members' },
  { to: '/libraries', label: 'Libraries', icon: 'libraries' },
];

function initials(name = '') {
  return name.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('') || '?';
}

export default function Layout() {
  const { user, logout } = useAuth();
  const [open, setOpen] = useState(false);

  return (
    <div className="shell">
      <aside className={`sidebar ${open ? 'open' : ''}`}>
        <div className="brand">
          <Icon name="logo" size={26} className="brand-icon" />
          Libra
          <button className="icon-btn menu-btn" aria-label="Toggle menu" onClick={() => setOpen(!open)}>
            <Icon name="menu" />
          </button>
        </div>
        <nav className="nav">
          {NAV.map((n) => (
            <NavLink key={n.to} to={n.to} end={n.end} onClick={() => setOpen(false)}
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Icon name={n.icon} />
              {n.label}
            </NavLink>
          ))}
        </nav>
        <div className="me">
          <div className="avatar">{initials(user.name)}</div>
          <div className="me-text">
            <span className="me-name">{user.name}</span>
            <span className="mono me-role">{user.role}</span>
          </div>
          <button className="icon-btn" aria-label="Sign out" title="Sign out" onClick={logout}>
            <Icon name="logout" />
          </button>
        </div>
      </aside>
      <main className="content">
        <Outlet />
      </main>
    </div>
  );
}
