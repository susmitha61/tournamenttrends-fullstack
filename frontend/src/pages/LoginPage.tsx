import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authApi, userApi } from '../api';
import { useAuth } from '../context/AuthContext';
import './AuthPages.css';

function parseJwt(token: string) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(window.atob(base64));
  } catch { return null; }
}

interface Props { onGoRegister: () => void; }

export default function LoginPage({ onGoRegister }: Props) {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: '', password: '' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.username.trim() || !form.password.trim()) { setError('Please fill all fields'); return; }
    setLoading(true); setError('');
    try {
      const res = await authApi.login({ username: form.username.trim(), password: form.password.trim() });
      const token: string = res.data.token;
      const payload = parseJwt(token);
      if (!payload) throw new Error('Invalid token');

      localStorage.setItem('tt_token', token);

      const profileRes = await userApi.viewProfile(payload.sub);
      const user = profileRes.data.data;

      login(token, payload.sub, payload.role, user.userid);
      navigate('/players', { replace: true });
    } catch (err: any) {
      localStorage.removeItem('tt_token');
      setError(err?.response?.data?.error || err?.message || 'Login failed.');
    } finally { setLoading(false); }
  };

  return (
    <div className="auth-page">
      <div className="auth-left">
        <div className="auth-glow" />
        <div className="auth-left-content">
          <div className="auth-logo">
            <span className="logo-main">TOURNAMENT</span>
            <span className="logo-accent">TRENDS</span>
          </div>
          <h1 className="auth-headline">IPL ANALYTICS<br/>PLATFORM</h1>
          <p className="auth-desc">Track player performance, compare seasons, and build your personal recommendation list.</p>
          <div className="auth-chips">
            <div className="stat-chip"><span className="chip-val">500+</span><span className="chip-lbl">Players</span></div>
            <div className="stat-chip"><span className="chip-val">16</span><span className="chip-lbl">Seasons</span></div>
            <div className="stat-chip"><span className="chip-val">∞</span><span className="chip-lbl">Stats</span></div>
          </div>
        </div>
      </div>
      <div className="auth-right">
        <div className="auth-form-card animate-in">
          <div className="auth-form-title">WELCOME BACK</div>
          <p className="auth-form-sub">Sign in to your account</p>
          {error && <div className="alert alert-error">{error}</div>}
          <form onSubmit={handleSubmit} className="auth-form">
            <div className="form-group">
              <label>USERNAME</label>
              <input type="text" placeholder="Enter username" value={form.username}
                onChange={e => setForm({ ...form, username: e.target.value })} autoComplete="username" />
            </div>
            <div className="form-group">
              <label>PASSWORD</label>
              <input type="password" placeholder="Enter password" value={form.password}
                onChange={e => setForm({ ...form, password: e.target.value })} autoComplete="current-password" />
            </div>
            <button className="btn btn-primary btn-full" type="submit" disabled={loading}>
              {loading ? 'Signing in...' : 'SIGN IN →'}
            </button>
          </form>
          <div className="auth-switch">
            Don't have an account?{' '}
            <button onClick={onGoRegister} className="link-btn">Register here</button>
          </div>
        </div>
      </div>
    </div>
  );
}