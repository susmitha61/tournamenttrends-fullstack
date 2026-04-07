import React, { useState, useEffect } from 'react';
import { userApi } from '../api';
import { useAuth } from '../context/AuthContext';
import type { User } from '../types';
import './ProfilePage.css';

export default function ProfilePage() {
  const { username, role, userId } = useAuth();
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [editForm, setEditForm] = useState({
    address: '', phone: '', country: '', age: 0,
  });
  const [pwForm, setPwForm] = useState({ password: '' });
  const [saving, setSaving] = useState(false);
  const [saveMsg, setSaveMsg] = useState('');
  const [saveError, setSaveError] = useState('');

  useEffect(() => {
    userApi.viewProfile(username!)
      .then(res => {
        const u = res.data.data;
        setUser(u);
        setEditForm({ address: u.address || '', phone: u.phone || '', country: u.country || '', age: u.age || 0 });
      })
      .catch(() => setError('Failed to load profile.'))
      .finally(() => setLoading(false));
  }, [username]);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true); setSaveMsg(''); setSaveError('');
    try {
      const payload: any = { ...editForm, age: Number(editForm.age) };
      if (pwForm.password) payload.password = pwForm.password;
      await userApi.updateProfile(username!, payload);
      setSaveMsg('Profile updated successfully!');
      setPwForm({ password: '' });
    } catch (e: any) {
      setSaveError(e?.response?.data?.error || 'Update failed.');
    } finally { setSaving(false); }
  };

  const set = (k: keyof typeof editForm, v: any) => setEditForm(f => ({ ...f, [k]: v }));

  const roleColor = (r: string | null) => {
    if (r === 'ADMIN') return 'badge-red';
    if (r === 'MANAGER') return 'badge-blue';
    return 'badge-green';
  };

  if (loading) return <div className="loading-wrapper" style={{ minHeight: '100vh' }}><div className="spinner" /><span>Loading profile...</span></div>;
  if (error) return <div className="page-body"><div className="alert alert-error">{error}</div></div>;

  return (
    <div className="profile-page">
      <div className="page-header">
        <h1 className="page-title font-display">MY PROFILE</h1>
        <p className="page-subtitle">View and update your personal details</p>
      </div>

      <div className="page-body profile-layout">
        
        <div className="profile-card card">
          <div className="profile-avatar-lg">{username?.slice(0,2).toUpperCase()}</div>
          <div className="profile-name">{user?.firstname} {user?.lastname}</div>
          <div className="profile-username">@{username}</div>
          <div className="profile-email">{user?.email}</div>
          <span className={`badge ${roleColor(role)} profile-role-badge`}>{role}</span>

          <div className="divider" />

          <div className="profile-info-list">
            <div className="pi-row"><span className="pi-key">Phone</span><span className="pi-val">{user?.phone || '—'}</span></div>
            <div className="pi-row"><span className="pi-key">Country</span><span className="pi-val">{user?.country || '—'}</span></div>
            <div className="pi-row"><span className="pi-key">Age</span><span className="pi-val">{user?.age || '—'}</span></div>
            <div className="pi-row"><span className="pi-key">Joined</span><span className="pi-val">{user ? new Date(user.createdDate).toLocaleDateString() : '—'}</span></div>
          </div>
        </div>

        
        <div className="profile-form-section card">
          <h3 className="font-display" style={{ fontSize: '1.2rem', letterSpacing: 2, marginBottom: 20 }}>
            UPDATE DETAILS
          </h3>

          {saveMsg   && <div className="alert alert-success">{saveMsg}</div>}
          {saveError && <div className="alert alert-error">{saveError}</div>}

          <form onSubmit={handleSave}>
            <div className="grid-2" style={{ gap: 14, marginBottom: 14 }}>
              <div className="form-group">
                <label>PHONE</label>
                <input value={editForm.phone} onChange={e => set('phone', e.target.value)} placeholder="Phone number" />
              </div>
              <div className="form-group">
                <label>AGE</label>
                <input type="number" value={editForm.age || ''} onChange={e => set('age', e.target.value)} min={1} />
              </div>
              <div className="form-group">
                <label>COUNTRY</label>
                <input value={editForm.country} onChange={e => set('country', e.target.value)} placeholder="Country" />
              </div>
              <div className="form-group" style={{ gridColumn: 'span 2' }}>
                <label>ADDRESS</label>
                <input value={editForm.address} onChange={e => set('address', e.target.value)} placeholder="Street address" />
              </div>
            </div>

            <div className="divider" />

            <h4 className="font-display" style={{ fontSize: '1rem', letterSpacing: 1, marginBottom: 12, color: 'var(--label)' }}>
              RESET PASSWORD
            </h4>
            <div className="form-group" style={{ marginBottom: 20 }}>
              <label>NEW PASSWORD</label>
              <input
                type="password"
                value={pwForm.password}
                onChange={e => setPwForm({ password: e.target.value })}
                placeholder="Leave blank to keep current password"
              />
            </div>

            <button type="submit" className="btn btn-primary btn-full" disabled={saving}>
              {saving ? 'Saving...' : 'SAVE CHANGES →'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
