import React from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import { Boxes, ClipboardList, LayoutDashboard, LogOut } from 'lucide-react';
import { useAuth } from './state/AuthContext.jsx';

export default function App() {
  const { user, logout } = useAuth();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">EL</div>
          <div>
            <strong>Equipment Lending</strong>
            <span>{user.role.toLowerCase()} workspace</span>
          </div>
        </div>
        <nav>
          <NavLink to="/" end><LayoutDashboard size={18} /> Dashboard</NavLink>
          <NavLink to="/equipment"><Boxes size={18} /> Equipment</NavLink>
          <NavLink to="/requests"><ClipboardList size={18} /> Requests</NavLink>
        </nav>
        <button className="ghost full" onClick={logout}><LogOut size={18} /> Sign out</button>
      </aside>
      <main>
        <header className="topbar">
          <div>
            <p className="eyebrow">School operations</p>
            <h1>Equipment Lending Portal</h1>
          </div>
          <div className="profile">
            <strong>{user.name}</strong>
            <span>{user.email}</span>
          </div>
        </header>
        <Outlet />
      </main>
    </div>
  );
}
