import React, { useState, useEffect } from 'react';
import { recommendApi, performanceApi } from '../api';
import { useAuth } from '../context/AuthContext';
import type { Recommendation, PlayerByNameResponse } from '../types';
import './RecommendationsPage.css';

interface RecDetailModalProps {
  rec: Recommendation;
  onClose: () => void;
}

function RecPlayerDetailModal({ rec, onClose }: RecDetailModalProps) {
  const [playerDetail, setPlayerDetail] = useState<PlayerByNameResponse | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDetail = async () => {
      setLoading(true);
      try {
        const res = await performanceApi.getPlayerByName(rec.playerName);
        setPlayerDetail(res.data.data);
      } catch {
        try {
          const r = await performanceApi.getPlayerByUuid(rec.playerUuid);
          setPlayerDetail(r.data.data);
        } catch { }
      } finally { setLoading(false); }
    };
    fetchDetail();
  }, [rec.playerName, rec.playerUuid]); 

  const cs = playerDetail?.careerStats;

  const renderStars = (rating: number | null | undefined) => {
    if (!rating) return <span className="muted-text">—</span>;
    const full = Math.min(Math.round(rating), 5);
    return (
      <span>
        <span className="stars">{'★'.repeat(full)}{'☆'.repeat(5 - full)}</span>
        <span style={{ color: 'var(--gold)', marginLeft: 4, fontSize: '0.75rem' }}>
          {rating.toFixed(1)}
        </span>
      </span>
    );
  };

  return (
    <div className="modal-overlay" onClick={e => { if (e.target === e.currentTarget) onClose(); }}>
      <div className="modal modal-wide">

        <div className="modal-header">
          <div>
            <h3 className="modal-title font-display">{rec.playerName}</h3>
            <div className="muted-text" style={{ fontSize: '0.8rem', marginTop: 2 }}>
              {playerDetail?.allTeams || rec.teams || '—'}
            </div>
          </div>
          <button className="modal-close" onClick={onClose}>✕</button>
        </div>

        {loading ? (
          <div className="loading-wrapper" style={{ padding: '40px 0' }}>
            <div className="spinner" /><span>Loading player data...</span>
          </div>
        ) : (
          <div className="rec-detail-body">

            <div className="rec-info-banner">
              <div className="rec-info-item">
                <span className="rec-info-label">PICKED BY</span>
                <span className="rec-info-value">{rec.username}</span>
              </div>
              <div className="rec-info-item">
                <span className="rec-info-label">REC SCORE</span>
                <span className="rec-info-value" style={{ color: 'var(--accent)' }}>
                  {rec.recommendationScore?.toFixed(1) ?? '—'}
                </span>
              </div>
              <div className="rec-info-item">
                <span className="rec-info-label">PERF SCORE</span>
                <span className="rec-info-value">{rec.performanceScore?.toFixed(0) ?? '—'}</span>
              </div>
              <div className="rec-info-item">
                <span className="rec-info-label">RATING</span>
                <span className="rec-info-value">{renderStars(rec.rating)}</span>
              </div>
              {rec.addedDate && (
                <div className="rec-info-item">
                  <span className="rec-info-label">ADDED ON</span>
                  <span className="rec-info-value">
                    {new Date(rec.addedDate).toLocaleDateString('en-IN', {
                      day: '2-digit', month: 'short', year: 'numeric'
                    })}
                  </span>
                </div>
              )}
            </div>

            {rec.comments && (
              <div className="rec-comment-block">
                <span className="rec-info-label">COMMENT</span>
                <p className="rec-comment-text">"{rec.comments}"</p>
              </div>
            )}

            {cs ? (
              <>
                <div className="detail-section-title">CAREER STATS</div>

                <div className="detail-section-label">BATTING</div>
                <div className="detail-stats-grid">
                  {[
                    { label: 'Matches',     value: cs.totalMatches },
                    { label: 'Runs',        value: cs.totalRuns },
                    { label: 'Avg',         value: cs.aggregatedBattingAverage?.toFixed(2) },
                    { label: 'Strike Rate', value: cs.aggregatedStrikeRate?.toFixed(2) },
                    { label: 'Highest',     value: cs.overallHighestScore },
                    { label: 'Fours',       value: cs.totalFours },
                    { label: 'Sixes',       value: cs.totalSixes },
                    { label: 'Fifties',     value: cs.totalFifties },
                    { label: 'Centuries',   value: cs.totalCenturies },
                    { label: 'Not Out',     value: cs.totalNotOut },
                  ].map(s => (
                    <div className="detail-stat" key={s.label}>
                      <span className="ds-val">{s.value ?? '—'}</span>
                      <span className="ds-lbl">{s.label}</span>
                    </div>
                  ))}
                </div>

                <div className="detail-section-label">BOWLING</div>
                <div className="detail-stats-grid">
                  {[
                    { label: 'Wickets',    value: cs.totalWickets },
                    { label: 'Overs',      value: cs.totalOversBowled },
                    { label: 'Runs Given', value: cs.totalRunsConceded },
                    { label: 'Economy',    value: cs.aggregatedEconomyRate?.toFixed(2) },
                    { label: 'Bowl Avg',   value: cs.aggregatedBowlingAverage?.toFixed(2) },
                    { label: 'Bowl SR',    value: cs.aggregatedBowlingStrikeRate?.toFixed(2) },
                  ].map(s => (
                    <div className="detail-stat" key={s.label}>
                      <span className="ds-val">{s.value ?? '—'}</span>
                      <span className="ds-lbl">{s.label}</span>
                    </div>
                  ))}
                </div>

                <div className="detail-section-label">FIELDING</div>
                <div className="detail-stats-grid">
                  {[
                    { label: 'Catches',   value: cs.totalCatches },
                    { label: 'Stumpings', value: cs.totalStumpings },
                  ].map(s => (
                    <div className="detail-stat" key={s.label}>
                      <span className="ds-val">{s.value ?? '—'}</span>
                      <span className="ds-lbl">{s.label}</span>
                    </div>
                  ))}
                </div>

                {playerDetail?.seasons && playerDetail.seasons.length > 0 && (
                  <>
                    <div className="detail-section-label">SEASON BREAKDOWN</div>
                    <div className="seasons-table-wrap">
                      <table className="data-table seasons-table">
                        <thead>
                          <tr>
                            <th>TOURNAMENT</th><th>TEAM</th><th>M</th>
                            <th>RUNS</th><th>AVG</th><th>SR</th>
                            <th>HS</th><th>W</th><th>ECO</th>
                          </tr>
                        </thead>
                        <tbody>
                          {playerDetail.seasons.map((s, i) => (
                            <tr key={i}>
                              <td><span className="muted-text small-text">{s.tournament}</span></td>
                              <td><span className="badge badge-muted">{s.team}</span></td>
                              <td><span className="mono-text">{s.matches}</span></td>
                              <td><span className="mono-text bold-text">{s.runs}</span></td>
                              <td><span className="mono-text">{s.battingAverage?.toFixed(1)}</span></td>
                              <td><span className="mono-text">{s.strikeRate?.toFixed(1)}</span></td>
                              <td><span className="mono-text">{s.highestScore}</span></td>
                              <td><span className="mono-text">{s.wicketsTaken ?? '—'}</span></td>
                              <td><span className="mono-text">{s.economyRate?.toFixed(2) ?? '—'}</span></td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </>
                )}
              </>
            ) : (
              <div className="empty-state" style={{ padding: '30px 0' }}>
                <p>No detailed stats available for this player.</p>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

export default function RecommendationsPage() {
  const { userId, username, role } = useAuth();
  const [recs, setRecs] = useState<Recommendation[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [viewMode, setViewMode] = useState<'mine' | 'all'>('mine');

  const [detailRec, setDetailRec] = useState<Recommendation | null>(null);
  const [editRec, setEditRec] = useState<Recommendation | null>(null);
  const [editComment, setEditComment] = useState('');
  const [editLoading, setEditLoading] = useState(false);
  const [editError, setEditError] = useState('');
  const [deleteConfirm, setDeleteConfirm] = useState<string | null>(null);

  useEffect(() => { fetchRecs(); }, [viewMode]);

  const fetchRecs = async () => {
    setLoading(true); setError('');
    try {
      const res = viewMode === 'mine'
        ? await recommendApi.getByUserId(userId!)
        : await recommendApi.getAll();
      setRecs(res.data.data || []);
    } catch (e: any) {
      if (e?.response?.status === 404) setRecs([]);
      else setError('Failed to load recommendations.');
    } finally { setLoading(false); }
  };

  const handleDelete = async (id: string) => {
    try {
      await recommendApi.delete(id);
      setRecs(r => r.filter(x => x.recommendationId !== id));
      setDeleteConfirm(null);
    } catch { setError('Delete failed.'); }
  };

  const openEdit = (rec: Recommendation) => {
    setEditRec(rec);
    setEditComment(rec.comments || '');
    setEditError('');
  };

  const handleUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editRec) return;
    setEditLoading(true); setEditError('');
    try {
      await recommendApi.update(editRec.recommendationId, { comments: editComment }, username!, userId!);
      setRecs(r => r.map(x => x.recommendationId === editRec.recommendationId
        ? { ...x, comments: editComment } : x));
      setEditRec(null);
    } catch (e: any) {
      setEditError(e?.response?.data?.error || 'Update failed.');
    } finally { setEditLoading(false); }
  };

  const renderStars = (rating: number) => {
    const full = Math.round(rating || 0);
    return <span className="stars">{'★'.repeat(Math.min(full, 5))}{'☆'.repeat(Math.max(0, 5 - full))}</span>;
  };

  const canViewAll = role === 'ADMIN' || role === 'MANAGER';

  return (
    <div className="recs-page">
      <div className="page-header">
        <div className="page-header-row">
          <div>
            <h1 className="page-title font-display">MY PICKS</h1>
            <p className="page-subtitle">Your bookmarked player recommendations</p>
          </div>
          <div className="header-actions">
            {canViewAll && (
              <div className="view-toggle">
                <button className={`toggle-btn ${viewMode === 'mine' ? 'active' : ''}`}
                  onClick={() => setViewMode('mine')}>My Picks</button>
                <button className={`toggle-btn ${viewMode === 'all' ? 'active' : ''}`}
                  onClick={() => setViewMode('all')}>All Picks</button>
              </div>
            )}
          </div>
        </div>
      </div>

      <div className="page-body">
        {error && <div className="alert alert-error">{error}</div>}

        {loading ? (
          <div className="loading-wrapper"><div className="spinner" /><span>Loading picks...</span></div>
        ) : recs.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">⭐</div>
            <h3>NO PICKS YET</h3>
            <p>Go to Players dashboard and add players to your picks</p>
          </div>
        ) : (
          <div className="recs-grid">
            {recs.map(rec => (
              <div key={rec.recommendationId} className="rec-card animate-in">
                <div className="rec-top-bar" />
                <div className="rec-header">
                  <div>
                    <button className="rec-player-name-btn" onClick={() => setDetailRec(rec)}>
                      {rec.playerName}
                    </button>
                    <div className="rec-meta">{rec.teams || '—'}</div>
                    <div className="rec-meta small">{rec.tournaments || '—'}</div>
                  </div>
                  <div className="rec-score-block">
                    <span className="rec-score">{rec.recommendationScore?.toFixed(1)}</span>
                    <span className="rec-score-lbl">Rec Score</span>
                    <div style={{ marginTop: 4 }}>{renderStars(rec.rating)}</div>
                  </div>
                </div>

                <div className="rec-stats">
                  <div className="rec-stat">
                    <span className="rs-val">{rec.totalRuns ?? '—'}</span>
                    <span className="rs-lbl">Runs</span>
                  </div>
                  <div className="rec-stat">
                    <span className="rs-val">{rec.battingAverage?.toFixed(1) ?? '—'}</span>
                    <span className="rs-lbl">Avg</span>
                  </div>
                  <div className="rec-stat">
                    <span className="rs-val">{rec.totalWickets ?? '—'}</span>
                    <span className="rs-lbl">Wickets</span>
                  </div>
                  <div className="rec-stat">
                    <span className="rs-val">{rec.economyRate?.toFixed(2) ?? '—'}</span>
                    <span className="rs-lbl">Economy</span>
                  </div>
                  <div className="rec-stat">
                    <span className="rs-val">{rec.totalMatches ?? '—'}</span>
                    <span className="rs-lbl">Matches</span>
                  </div>
                  <div className="rec-stat">
                    <span className="rs-val">{rec.performanceScore?.toFixed(0) ?? '—'}</span>
                    <span className="rs-lbl">Perf.</span>
                  </div>
                </div>

                {rec.comments && <div className="rec-comment">"{rec.comments}"</div>}

                <div className="rec-footer">
                  {viewMode === 'all' && <span className="rec-user-tag">by {rec.username}</span>}
                  {(rec.userId === userId || role === 'ADMIN') && (
                    <div className="rec-actions">
                      <button className="btn btn-ghost btn-sm" onClick={() => openEdit(rec)}>✏ Edit</button>
                      {deleteConfirm === rec.recommendationId ? (
                        <span className="delete-confirm">
                          <button className="btn btn-danger btn-sm" onClick={() => handleDelete(rec.recommendationId)}>Confirm</button>
                          <button className="btn btn-ghost btn-sm" onClick={() => setDeleteConfirm(null)}>Cancel</button>
                        </span>
                      ) : (
                        <button className="btn btn-danger btn-sm" onClick={() => setDeleteConfirm(rec.recommendationId)}>🗑 Remove</button>
                      )}
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {detailRec && (
        <RecPlayerDetailModal rec={detailRec} onClose={() => setDetailRec(null)} />
      )}

      {editRec && (
        <div className="modal-overlay" onClick={e => { if (e.target === e.currentTarget) setEditRec(null); }}>
          <div className="modal">
            <div className="modal-header">
              <h3 className="modal-title font-display">EDIT COMMENT</h3>
              <button className="modal-close" onClick={() => setEditRec(null)}>✕</button>
            </div>
            <div style={{ marginBottom: 12 }}>
              <span className="badge badge-orange">{editRec.playerName}</span>
            </div>
            {editError && <div className="alert alert-error">{editError}</div>}
            <form onSubmit={handleUpdate}>
              <div className="form-group" style={{ marginBottom: 20 }}>
                <label>COMMENT</label>
                <textarea value={editComment} onChange={e => setEditComment(e.target.value)}
                  rows={4} placeholder="Update your analysis..." />
              </div>
              <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-ghost" onClick={() => setEditRec(null)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={editLoading}>
                  {editLoading ? 'Saving...' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}