import React, { useState } from 'react';
import { recommendApi } from '../api';
import { useAuth } from '../context/AuthContext';

interface Props {
  playerUuid: string; 
  playerName: string;
  onClose: () => void;
}

export default function AddRecommendationModal({ playerUuid, playerName, onClose }: Props) {
  const { username, userId } = useAuth();
  const [comment, setComment] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!comment.trim()) { setError('Please add a comment'); return; }
    setLoading(true); setError('');
    try {
      await recommendApi.add(
        { playerUuid, comments: comment }, 
        username!,
        userId!
      );
      setSuccess('Player added to your picks!');
      setTimeout(() => onClose(), 1200);
    } catch (err: any) {
      setError(err?.response?.data?.error || 'Failed to add. Player may already be in your picks.');
    } finally { setLoading(false); }
  };

  return (
    <div className="modal-overlay" onClick={e => { if (e.target === e.currentTarget) onClose(); }}>
      <div className="modal">
        <div className="modal-header">
          <h3 className="modal-title font-display">ADD TO MY PICKS</h3>
          <button className="modal-close" onClick={onClose}>✕</button>
        </div>

        <div style={{ marginBottom: 16 }}>
          <span className="badge badge-orange">{playerName}</span>
        </div>

        {error   && <div className="alert alert-error">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group" style={{ marginBottom: 20 }}>
            <label>YOUR COMMENT / ANALYSIS *</label>
            <textarea
              value={comment}
              onChange={e => setComment(e.target.value)}
              placeholder="e.g. Great all-rounder, consistent in death overs..."
              rows={4}
            />
          </div>
          <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Adding...' : '⭐ Add Pick'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}