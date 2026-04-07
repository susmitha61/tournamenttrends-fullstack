import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { authApi } from '../api';
import './Layout.css';

interface LayoutProps {
  children: React.ReactNode;
  activePage: string;
  onNavigate: (page: string) => void;
}

export default function Layout({ children, activePage, onNavigate }: LayoutProps) {
  const { username, role, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(true);

  const handleLogout = async () => {
    try { await authApi.logout(username!); } catch {}
    logout();
    navigate('/login');
  };

  const initials = username ? username.slice(0, 2).toUpperCase() : 'TT';

  const navItems = [
    { id: 'players',         label: 'Players',    icon: '🏏', roles: ['ADMIN', 'MANAGER', 'USER'] },
    { id: 'recommendations', label: 'My Picks',   icon: '⭐', roles: ['ADMIN', 'MANAGER', 'USER'] },
    { id: 'users',           label: 'Users',      icon: '👥', roles: ['ADMIN'] },
    { id: 'profile',         label: 'My Profile', icon: '👤', roles: ['ADMIN', 'MANAGER', 'USER'] },
  ];

  const visibleNav = navItems.filter(item => role && item.roles.includes(role));

  return (
    <div className="app-layout">
      <aside className={`sidebar ${sidebarOpen ? 'open' : 'collapsed'}`}>
        <div className="sidebar-top">
          <button className="sidebar-toggle" onClick={() => setSidebarOpen(!sidebarOpen)}>
            {sidebarOpen ? '←' : '→'}
          </button>
          {sidebarOpen && (
            <div className="sidebar-brand">
              <span className="brand-text">TOURNAMENT</span>
              <span className="brand-accent">TRENDS</span>
            </div>
          )}
        </div>

        <nav className="sidebar-nav">
          {visibleNav.map(item => (
            <button
              key={item.id}
              className={`nav-item ${activePage === item.id ? 'active' : ''}`}
              onClick={() => navigate(`/${item.id}`)}
            >
              <span className="nav-icon">{item.icon}</span>
              {sidebarOpen && <span className="nav-label">{item.label}</span>}
            </button>
          ))}
        </nav>

        <div className="sidebar-footer">
          {sidebarOpen && (
            <div className="user-info">
              <div className="user-avatar">{initials}</div>
              <div className="user-details">
                <div className="user-name">{username}</div>
                <div className={`role-chip role-${role?.toLowerCase()}`}>{role}</div>
              </div>
            </div>
          )}
          {!sidebarOpen && <div className="user-avatar-sm">{initials}</div>}
          <button className="logout-btn" onClick={handleLogout} title="Logout">
            <span>⏻</span>
            {sidebarOpen && <span>Logout</span>}
          </button>
        </div>
      </aside>

      <main className="main-content">
        {children}
      </main>
    </div>
  );
}