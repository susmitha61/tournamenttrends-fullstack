import React, { useState } from 'react';
import { userApi } from '../api';
import type { RegisterRequest } from '../types';
import './AuthPages.css';

interface Props { onGoLogin: () => void; }

const INITIAL: RegisterRequest = {
  username: '', firstname: '', lastname: '',
  email: '', password: '', address: '',
  phone: '', country: '', age: 0, role: 'USER',
};

export default function RegisterPage({ onGoLogin }: Props) {
  const [form, setForm] = useState<RegisterRequest>(INITIAL);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const set = (k: keyof RegisterRequest, v: any) => setForm(f => ({ ...f, [k]: v }));

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.username || !form.password || !form.email || !form.firstname) {
      setError('Please fill all required fields'); return;
    }
    setLoading(true); setError(''); setSuccess('');
    try {
      await userApi.register({ ...form, age: Number(form.age) });
      setSuccess('Account created! You can now log in.');
      setTimeout(() => onGoLogin(), 1800);
    } catch (err: any) {
      setError(err?.response?.data?.error || 'Registration failed. Username may already exist.');
    } finally { setLoading(false); }
  };

  return (
    <div className="auth-page register-layout">
      <div className="auth-right" style={{ flex: 1 }}>
        <div className="auth-form-card register-card animate-in">
          <div className="register-header">
            <div className="auth-logo" style={{ justifyContent: 'center', marginBottom: 4 }}>
              <span className="logo-main">TOURNAMENT</span>
              <span className="logo-accent">TRENDS</span>
            </div>
            <div className="auth-form-title">CREATE ACCOUNT</div>
            <p className="auth-form-sub">Join to track IPL player analytics</p>
          </div>

          {error   && <div className="alert alert-error">{error}</div>}
          {success && <div className="alert alert-success">{success}</div>}

          <form onSubmit={handleSubmit}>
            <div className="reg-grid">
              <div className="form-group">
                <label>FIRST NAME *</label>
                <input value={form.firstname} onChange={e => set('firstname', e.target.value)} placeholder="First name" />
              </div>
              <div className="form-group">
                <label>LAST NAME</label>
                <input value={form.lastname} onChange={e => set('lastname', e.target.value)} placeholder="Last name" />
              </div>
              <div className="form-group">
                <label>USERNAME *</label>
                <input value={form.username} onChange={e => set('username', e.target.value)} placeholder="Choose a username" />
              </div>
              <div className="form-group">
                <label>EMAIL *</label>
                <input type="email" value={form.email} onChange={e => set('email', e.target.value)} placeholder="your@email.com" />
              </div>
              <div className="form-group">
                <label>PASSWORD *</label>
                <input type="password" value={form.password} onChange={e => set('password', e.target.value)} placeholder="Choose a password" />
              </div>
              <div className="form-group">
                <label>PHONE</label>
                <input value={form.phone} onChange={e => set('phone', e.target.value)} placeholder="Phone number" />
              </div>
              <div className="form-group">
                <label>AGE</label>
                <input type="number" value={form.age || ''} onChange={e => set('age', e.target.value)} placeholder="Your age" min={1} />
              </div>
              <div className="form-group">
                <label>COUNTRY</label>
                <input value={form.country} onChange={e => set('country', e.target.value)} placeholder="Country" />
              </div>
              <div className="form-group reg-full">
                <label>ADDRESS</label>
                <input value={form.address} onChange={e => set('address', e.target.value)} placeholder="Street address" />
              </div>
              <div className="form-group">
                <label>ROLE</label>
                <select value={form.role} onChange={e => set('role', e.target.value as any)}>
                  <option value="USER">USER</option>
                  <option value="MANAGER">MANAGER</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>
              <div className="form-group reg-full" style={{ marginTop: 4 }}>
                <button className="btn btn-primary btn-full" type="submit" disabled={loading}>
                  {loading ? 'Creating account...' : 'CREATE ACCOUNT →'}
                </button>
              </div>
            </div>
          </form>

          <div className="auth-switch">
            Already have an account?{' '}
            <button onClick={onGoLogin} className="link-btn">Sign in here</button>
          </div>
        </div>
      </div>
    </div>
  );
}
