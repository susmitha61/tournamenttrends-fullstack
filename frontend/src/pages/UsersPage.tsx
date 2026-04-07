import React, { useState, useEffect } from 'react';
import { userApi } from '../api';
import type { User, RegisterRequest, UpdateProfileRequest } from '../types';
import './UsersPage.css';

const INIT_ADD: RegisterRequest = {
  username: '', firstname: '', lastname: '', email: '',
  password: '', address: '', phone: '', country: '', age: 0, role: 'USER',
};

export default function UsersPage() {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const [showAdd, setShowAdd] = useState(false);
  const [addForm, setAddForm] = useState<RegisterRequest>(INIT_ADD);
  const [addLoading, setAddLoading] = useState(false);
  const [addError, setAddError] = useState('');
  const [addSuccess, setAddSuccess] = useState('');

  const [editUser, setEditUser] = useState<User | null>(null);
  const [editForm, setEditForm] = useState<UpdateProfileRequest & { role?: string }>({});
  const [editLoading, setEditLoading] = useState(false);
  const [editError, setEditError] = useState('');

  const [deleteConfirm, setDeleteConfirm] = useState<string | null>(null);
  const [viewUser, setViewUser] = useState<User | null>(null);

  useEffect(() => { fetchUsers(); }, []);

  const fetchUsers = async () => {
    setLoading(true); setError('');
    try {
      const res = await userApi.getAll();
      setUsers(res.data.data || []);
    } catch { setError('Failed to load users.'); }
    finally { setLoading(false); }
  };

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!addForm.username || !addForm.password || !addForm.email) { setAddError('Fill required fields'); return; }
    setAddLoading(true); setAddError(''); setAddSuccess('');
    try {
      await userApi.register({ ...addForm, age: Number(addForm.age) });
      setAddSuccess('User created!');
      setAddForm(INIT_ADD);
      fetchUsers();
      setTimeout(() => { setShowAdd(false); setAddSuccess(''); }, 1500);
    } catch (e: any) {
      setAddError(e?.response?.data?.error || 'Username may already exist.');
    } finally { setAddLoading(false); }
  };

  const openEdit = (u: User) => {
    setEditUser(u);
    setEditForm({ address: u.address, phone: u.phone, country: u.country, age: u.age, role: u.role });
    setEditError('');
  };

  const handleUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editUser) return;
    setEditLoading(true); setEditError('');
    try {
      await userApi.updateProfile(editUser.username, editForm);
      fetchUsers();
      setEditUser(null);
    } catch (e: any) {
      setEditError(e?.response?.data?.error || 'Update failed.');
    } finally { setEditLoading(false); }
  };

  const handleDelete = async (username: string) => {
    try {
      await userApi.deleteProfile(username);
      setUsers(u => u.filter(x => x.username !== username));
      setDeleteConfirm(null);
    } catch { setError('Delete failed.'); }
  };

  const roleColor = (r: string) => {
    if (r === 'ADMIN') return 'badge-red';
    if (r === 'MANAGER') return 'badge-blue';
    return 'badge-green';
  };

  const setAdd = (k: keyof RegisterRequest, v: any) => setAddForm(f => ({ ...f, [k]: v }));
  const setEdit = (k: keyof typeof editForm, v: any) => setEditForm(f => ({ ...f, [k]: v }));

  return (
    <div className="users-page">
      <div className="page-header">
        <div className="page-header-row">
          <div>
            <h1 className="page-title font-display">USER MANAGEMENT</h1>
            <p className="page-subtitle">Admin: view, add, update and delete users</p>
          </div>
          <button className="btn btn-primary" onClick={() => { setShowAdd(true); setAddError(''); setAddSuccess(''); }}>
            + Add User
          </button>
        </div>
      </div>

      <div className="page-body">
        {error && <div className="alert alert-error">{error}</div>}
        {loading ? (
          <div className="loading-wrapper"><div className="spinner" /><span>Loading users...</span></div>
        ) : (
          <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
            <div className="table-header-row" style={{ padding: '16px 20px' }}>
              <h3 className="font-display" style={{ letterSpacing: 2, fontSize: '1rem' }}>ALL USERS</h3>
              <span style={{ color: 'var(--muted)', fontSize: '0.82rem' }}>{users.length} users</span>
            </div>
            <div style={{ overflowX: 'auto' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>USERNAME</th><th>FULL NAME</th><th>EMAIL</th><th>PHONE</th>
                    <th>COUNTRY</th><th>AGE</th><th>ROLE</th><th>JOINED</th><th>ACTIONS</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map(u => (
                    <tr key={u.userid}>
                      <td>
                        <button className="player-name-btn" onClick={() => setViewUser(u)}>
                          <div className="user-avatar-table">{u.username.slice(0,2).toUpperCase()}</div>
                          <span style={{ fontWeight: 600, color: 'var(--text2)' }}>{u.username}</span>
                        </button>
                      </td>
                      <td>{u.firstname} {u.lastname}</td>
                      <td style={{ color: 'var(--muted)', fontSize: '0.82rem' }}>{u.email}</td>
                      <td style={{ color: 'var(--muted)', fontSize: '0.82rem' }}>{u.phone}</td>
                      <td>{u.country}</td>
                      <td><span className="mono-text">{u.age}</span></td>
                      <td><span className={`badge ${roleColor(u.role)}`}>{u.role}</span></td>
                      <td style={{ color: 'var(--muted)', fontSize: '0.78rem' }}>
                        {new Date(u.createdDate).toLocaleDateString()}
                      </td>
                      <td>
                        <div className="action-btns">
                          <button className="btn btn-ghost btn-sm" onClick={() => openEdit(u)}>✏ Edit</button>
                          {deleteConfirm === u.username ? (
                            <>
                              <button className="btn btn-danger btn-sm" onClick={() => handleDelete(u.username)}>Confirm</button>
                              <button className="btn btn-ghost btn-sm" onClick={() => setDeleteConfirm(null)}>Cancel</button>
                            </>
                          ) : (
                            <button className="btn btn-danger btn-sm" onClick={() => setDeleteConfirm(u.username)}>🗑</button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>

      {showAdd && (
        <div className="modal-overlay" onClick={e => { if (e.target === e.currentTarget) setShowAdd(false); }}>
          <div className="modal" style={{ width: '100%', maxWidth: 560 }}>
            <div className="modal-header">
              <h3 className="modal-title font-display">ADD NEW USER</h3>
              <button className="modal-close" onClick={() => setShowAdd(false)}>✕</button>
            </div>
            {addError   && <div className="alert alert-error">{addError}</div>}
            {addSuccess && <div className="alert alert-success">{addSuccess}</div>}
            <form onSubmit={handleAdd}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px 14px', marginBottom: 14 }}>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>FIRST NAME *</label>
                  <input value={addForm.firstname} onChange={e => setAdd('firstname', e.target.value)} placeholder="First name" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>LAST NAME</label>
                  <input value={addForm.lastname} onChange={e => setAdd('lastname', e.target.value)} placeholder="Last name" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>USERNAME *</label>
                  <input value={addForm.username} onChange={e => setAdd('username', e.target.value)} placeholder="Username" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>EMAIL *</label>
                  <input type="email" value={addForm.email} onChange={e => setAdd('email', e.target.value)} placeholder="Email" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>PASSWORD *</label>
                  <input type="password" value={addForm.password} onChange={e => setAdd('password', e.target.value)} placeholder="Password" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>PHONE</label>
                  <input value={addForm.phone} onChange={e => setAdd('phone', e.target.value)} placeholder="Phone" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>COUNTRY</label>
                  <input value={addForm.country} onChange={e => setAdd('country', e.target.value)} placeholder="Country" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>AGE</label>
                  <input type="number" value={addForm.age || ''} onChange={e => setAdd('age', e.target.value)} />
                </div>
                <div className="form-group" style={{ margin: 0, gridColumn: '1 / -1' }}>
                  <label>ADDRESS</label>
                  <input value={addForm.address} onChange={e => setAdd('address', e.target.value)} placeholder="Address" />
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>ROLE</label>
                  <select value={addForm.role} onChange={e => setAdd('role', e.target.value)}>
                    <option value="USER">USER</option>
                    <option value="MANAGER">MANAGER</option>
                    <option value="ADMIN">ADMIN</option>
                  </select>
                </div>
              </div>
              <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', marginTop: 8 }}>
                <button type="button" className="btn btn-ghost" onClick={() => setShowAdd(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={addLoading}>
                  {addLoading ? 'Creating...' : 'Create User'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {editUser && (
        <div className="modal-overlay" onClick={e => { if (e.target === e.currentTarget) setEditUser(null); }}>
         
          <div className="modal" style={{
            width: '100%',
            maxWidth: 480,
            boxSizing: 'border-box',
          }}>
            <div className="modal-header">
              <h3 className="modal-title font-display">EDIT USER</h3>
              <button className="modal-close" onClick={() => setEditUser(null)}>✕</button>
            </div>

            <div style={{ marginBottom: 14 }}>
              <span className="badge badge-orange">{editUser.username}</span>
            </div>

            {editError && <div className="alert alert-error">{editError}</div>}

            <form onSubmit={handleUpdate}>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginBottom: 16 }}>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px 14px' }}>
                  <div className="form-group" style={{ margin: 0 }}>
                    <label>ADDRESS</label>
                    <input
                      value={editForm.address || ''}
                      onChange={e => setEdit('address', e.target.value)}
                      placeholder="Address"
                      style={{ width: '100%', boxSizing: 'border-box' }}
                    />
                  </div>
                  <div className="form-group" style={{ margin: 0 }}>
                    <label>PHONE</label>
                    <input
                      value={editForm.phone || ''}
                      onChange={e => setEdit('phone', e.target.value)}
                      placeholder="Phone"
                      style={{ width: '100%', boxSizing: 'border-box' }}
                    />
                  </div>
                  <div className="form-group" style={{ margin: 0 }}>
                    <label>COUNTRY</label>
                    <input
                      value={editForm.country || ''}
                      onChange={e => setEdit('country', e.target.value)}
                      placeholder="Country"
                      style={{ width: '100%', boxSizing: 'border-box' }}
                    />
                  </div>
                  <div className="form-group" style={{ margin: 0 }}>
                    <label>AGE</label>
                    <input
                      type="number"
                      value={editForm.age || ''}
                      onChange={e => setEdit('age', Number(e.target.value))}
                      style={{ width: '100%', boxSizing: 'border-box' }}
                    />
                  </div>
                </div>
                <div className="form-group" style={{ margin: 0 }}>
                  <label>ROLE</label>
                  <select
                    value={editForm.role || 'USER'}
                    onChange={e => setEdit('role', e.target.value)}
                    style={{ width: '100%', boxSizing: 'border-box' }}
                  >
                    <option value="USER">USER</option>
                    <option value="MANAGER">MANAGER</option>
                    <option value="ADMIN">ADMIN</option>
                  </select>
                </div>
              </div>

              <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-ghost" onClick={() => setEditUser(null)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={editLoading}>
                  {editLoading ? 'Saving...' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {viewUser && (
        <div className="modal-overlay" onClick={e => { if (e.target === e.currentTarget) setViewUser(null); }}>
          <div className="modal" style={{ width: '100%', maxWidth: 420, boxSizing: 'border-box' }}>
            <div className="modal-header">
              <h3 className="modal-title font-display">USER PROFILE</h3>
              <button className="modal-close" onClick={() => setViewUser(null)}>✕</button>
            </div>
            <div className="profile-view">
              <div className="profile-view-avatar">{viewUser.username.slice(0,2).toUpperCase()}</div>
              <div className="profile-view-name">{viewUser.firstname} {viewUser.lastname}</div>
              <span className={`badge ${roleColor(viewUser.role)}`}>{viewUser.role}</span>
              <div className="profile-detail-grid" style={{ marginTop: 16, width: '100%' }}>
                {[
                  ['Username',  viewUser.username],
                  ['Email',     viewUser.email],
                  ['Phone',     viewUser.phone],
                  ['Address',   viewUser.address],
                  ['Country',   viewUser.country],
                  ['Age',       viewUser.age],
                  ['Joined',    new Date(viewUser.createdDate).toLocaleDateString()],
                  ['User ID',   viewUser.userid.slice(0,16) + '...'],
                ].map(([k, v]) => (
                  <div key={k as string} className="pd-row">
                    <span className="pd-key">{k}</span>
                    <span className="pd-val">{v || '—'}</span>
                  </div>
                ))}
              </div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 16 }}>
              <button className="btn btn-ghost" onClick={() => setViewUser(null)}>Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}