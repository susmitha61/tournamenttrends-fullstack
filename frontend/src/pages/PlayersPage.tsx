import React, { useState, useEffect, useCallback } from 'react';
import { performanceApi } from '../api';
import { useAuth } from '../context/AuthContext';
import type { Player, PlayerByNameResponse } from '../types';
import PlayerDetailModal from '../components/PlayerDetailModal';
import AddRecommendationModal from '../components/AddRecommendationModal';
import './PlayersPage.css';

export default function PlayersPage() {
  const { role } = useAuth();

  const [allPlayers, setAllPlayers] = useState<Player[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const [searchQuery, setSearchQuery] = useState('');
  const [filterMode, setFilterMode] = useState<'all' | 'search' | 'filter'>('all');

  const [filterProp, setFilterProp] = useState<'player' | 'team' | 'tournament'>('team');
  const [filterValue, setFilterValue] = useState('');

  const [shownRows, setShownRows] = useState<Player[]>([]);

  const [showDetailModal, setShowDetailModal] = useState(false);
  const [detailPlayerName, setDetailPlayerName] = useState('');
  const [detailPlayerId, setDetailPlayerId] = useState('');
  const [playerDetail, setPlayerDetail] = useState<PlayerByNameResponse | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);

  const [showAddRecModal, setShowAddRecModal] = useState(false);
  const [addRecPlayerUuid, setAddRecPlayerUuid] = useState('');  
  const [addRecPlayerName, setAddRecPlayerName] = useState('');

  const [syncing, setSyncing] = useState(false);
  const [syncMsg, setSyncMsg] = useState('');

  useEffect(() => { fetchAllPlayers(); }, []);

  const fetchAllPlayers = async () => {
    setLoading(true); setError('');
    setFilterMode('all');
    setSearchQuery(''); setFilterValue('');
    try {
      const res = await performanceApi.getPlayers();
      const data: Player[] = res.data.data || [];
      setAllPlayers(data);
      setShownRows(data); 
    } catch (e: any) {
      setError(e?.response?.data?.message || 'Failed to load players. Try syncing first.');
    } finally { setLoading(false); }
  };

  const handleSearch = useCallback(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) { setShownRows(allPlayers); setFilterMode('all'); return; }
    const results = allPlayers.filter(p =>
      p.player?.toLowerCase().includes(q) ||
      p.team?.toLowerCase().includes(q) ||
      p.tournament?.toLowerCase().includes(q)
    );
    setShownRows(results);
    setFilterMode('search');
  }, [searchQuery, allPlayers]);

  const handleFilter = useCallback(() => {
    const v = filterValue.trim().toLowerCase();
    if (!v) return;
    const results = allPlayers.filter(p => {
      switch (filterProp) {
        case 'player':     return p.player?.toLowerCase().includes(v);
        case 'team':       return p.team?.toLowerCase().includes(v);
        case 'tournament': return p.tournament?.toLowerCase().includes(v);
        default:           return false;
      }
    });
    setShownRows(results);
    setFilterMode('filter');
    setError(results.length === 0 ? 'No records match that filter.' : '');
  }, [filterValue, filterProp, allPlayers]);

  const handleViewPlayer = async (playerName: string, playerId: string) => {
    setDetailPlayerName(playerName);
    setDetailPlayerId(playerId);
    setPlayerDetail(null);
    setDetailLoading(true);
    setShowDetailModal(true);
    try {
      const res = await performanceApi.getPlayerByName(playerName);
      setPlayerDetail(res.data.data);
    } catch {
      if (playerId) {
        try {
          const r = await performanceApi.getPlayerById(playerId);
          const d = r.data.data;
          setPlayerDetail({
            playerName: d.player,
            totalRecords: d.totalRecords,
            allTeams: d.allTeams,
            allTournaments: d.allTournaments,
            seasons: [],
            careerStats: {
              totalMatches: d.totalMatches, totalRuns: d.totalRuns,
              totalFours: d.totalFours, totalSixes: d.totalSixes,
              totalBallsFaced: d.totalBallsFaced, totalBattingInnings: d.totalBattingInnings,
              totalNotOut: d.totalNotOut, totalFifties: d.totalFifties,
              totalCenturies: d.totalCenturies, overallHighestScore: d.overallHighestScore,
              aggregatedStrikeRate: d.aggregatedStrikeRate,
              aggregatedBattingAverage: d.aggregatedBattingAverage,
              totalWickets: d.totalWickets, totalOversBowled: d.totalOversBowled,
              totalRunsConceded: d.totalRunsConceded,
              aggregatedEconomyRate: d.aggregatedEconomyRate,
              aggregatedBowlingAverage: d.aggregatedBowlingAverage,
              aggregatedBowlingStrikeRate: d.aggregatedBowlingStrikeRate,
              totalCatches: d.totalCatches, totalStumpings: d.totalStumpings,
              performanceScore: d.performanceScore, rating: d.rating,
            }
          });
        } catch {  }
      }
    } finally { setDetailLoading(false); }
  };

  const openAddRec = (playerUuid: string | undefined | null, playerName: string) => {
    const uuid = playerUuid?.toString().trim();
    if (!uuid || uuid === 'undefined' || uuid === 'null') {
      setError(`Cannot add pick: missing UUID for "${playerName}". Run sync first.`);
      return;
    }
    setError('');
    setAddRecPlayerUuid(uuid);
    setAddRecPlayerName(playerName);
    setShowAddRecModal(true);
  };

  const handleSync = async () => {
    if (role !== 'ADMIN' && role !== 'MANAGER') return;
    setSyncing(true); setSyncMsg('');
    try {
      const res = await performanceApi.sync();
      const r = res.data.result || res.data;
      setSyncMsg(`✓ Synced: ${r.totalRawRecords ?? '?'} records, ${r.totalUniquePlayers ?? '?'} players`);
      fetchAllPlayers();
    } catch { setSyncMsg('Sync failed.'); }
    finally { setSyncing(false); }
  };

  const renderStars = (rating: number | null) => {
    if (!rating) return <span className="muted-text">—</span>;
    const full = Math.min(Math.round(rating), 5);
    return (
      <span>
        <span className="stars">{'★'.repeat(full)}{'☆'.repeat(5 - full)}</span>
        <span className="mono-text" style={{ color: 'var(--gold)', marginLeft: 4, fontSize: '0.75rem' }}>
          {rating.toFixed(1)}
        </span>
      </span>
    );
  };

  const renderTable = () => (
    <div className="table-wrap">
      <table className="data-table">
        <thead>
          <tr>
            <th>PLAYER</th>
            <th>TEAM</th>
            <th>TOURNAMENT</th>
            <th>MATCHES</th>
            <th>RUNS</th>
            <th>BAT AVG</th>
            <th>STRIKE RATE</th>
            <th>WICKETS</th>
            <th>PERF SCORE</th>
            <th>RATING</th>
            <th>ACTIONS</th>
          </tr>
        </thead>
        <tbody>
          {shownRows.length === 0 ? (
            <tr>
              <td colSpan={11}>
                <div className="empty-state">
                  <div className="empty-icon">🏏</div>
                  <h3>NO PLAYER DATA</h3>
                  <p>{role === 'USER' ? 'Ask an admin to sync data' : 'Click "Sync Data" to load players'}</p>
                </div>
              </td>
            </tr>
          ) : shownRows.map((p, idx) => {
            const rowKey = p.playerId ? `${p.playerId}-${idx}` : `row-${idx}`;
            return (
              <tr key={rowKey}>
                <td>
                  <button className="player-name-btn"
                    onClick={() => handleViewPlayer(p.player, p.playerId)}>
                    <div className="player-avatar-sm">{p.player?.slice(0, 2).toUpperCase()}</div>
                    <span className="player-name-text">{p.player}</span>
                  </button>
                </td>
                <td><span className="badge badge-muted">{p.team || '—'}</span></td>
                <td><span className="muted-text small-text">{p.tournament || '—'}</span></td>
                <td><span className="mono-text">{p.matches ?? '—'}</span></td>
                <td><span className="mono-text bold-text">{p.runs ?? '—'}</span></td>
                <td><span className="mono-text">{p.battingAverage?.toFixed(2) ?? '—'}</span></td>
                <td><span className="mono-text">{p.strikeRate?.toFixed(2) ?? '—'}</span></td>
                <td><span className="mono-text">{p.wicketsTaken ?? '—'}</span></td>
                <td>
                  {p.performanceScore
                    ? <span className="badge badge-orange mono-text">{p.performanceScore.toFixed(1)}</span>
                    : <span className="muted-text">—</span>}
                </td>
                <td>{renderStars(p.rating ?? null)}</td>
                <td>
                  <div className="action-btns">
                    <button className="btn btn-ghost btn-sm"
                      onClick={() => handleViewPlayer(p.player, p.playerId)}>
                      View
                    </button>
                    <button className="btn btn-green btn-sm"
                      onClick={() => openAddRec(p.playerUuid, p.player)}>
                      + Pick
                    </button>
                  </div>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );

  return (
    <div className="players-page">
      <div className="page-header">
        <div className="page-header-row">
          <div>
            <h1 className="page-title font-display">PLAYERS</h1>
            <p className="page-subtitle">Search, filter, and explore IPL player data</p>
          </div>
          <div className="header-actions">
            {(role === 'ADMIN' || role === 'MANAGER') && (
              <button className="btn btn-secondary btn-sm" onClick={handleSync} disabled={syncing}>
                {syncing ? '⟳ Syncing...' : '⟳ Sync Data'}
              </button>
            )}
          </div>
        </div>
        {syncMsg && <div className="alert alert-success" style={{ marginTop: 10 }}>{syncMsg}</div>}
      </div>

      <div className="page-body">
        <div className="search-section card">
          <div className="search-row">
            <div className="search-input-wrap">
              <input
                className="search-input"
                placeholder="🔍  Search by player, team or tournament..."
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && handleSearch()}
              />
              <button className="btn btn-primary btn-sm" onClick={handleSearch}>Search</button>
              <button className="btn btn-ghost btn-sm" onClick={fetchAllPlayers}>Show All</button>
            </div>
          </div>

          {(role === 'ADMIN' || role === 'MANAGER') && (
            <div className="filter-row-ui">
              <span className="filter-label">FILTER BY:</span>
              <select className="filter-select" value={filterProp}
                onChange={e => setFilterProp(e.target.value as any)}>
                <option value="player">Player</option>
                <option value="team">Team</option>
                <option value="tournament">Tournament</option>
              </select>
              <input
                className="filter-input"
                placeholder={
                  filterProp === 'team' ? 'e.g. Mumbai Indians' :
                  filterProp === 'tournament' ? 'e.g. IPL 2019' : 'e.g. AD Russell'
                }
                value={filterValue}
                onChange={e => setFilterValue(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && handleFilter()}
              />
              <button className="btn btn-secondary btn-sm" onClick={handleFilter}>Apply</button>
            </div>
          )}
        </div>

        {error && <div className="alert alert-error" style={{ marginTop: 12 }}>{error}</div>}

        <div className="card table-card" style={{ marginTop: 16 }}>
          <div className="table-header-row">
            <h3 className="table-section-title font-display">
              {filterMode === 'all' ? 'ALL RECORDS' :
               filterMode === 'search' ? 'SEARCH RESULTS' : 'FILTER RESULTS'}
            </h3>
            <span className="muted-text">{shownRows.length} records</span>
          </div>

          {loading ? (
            <div className="loading-wrapper"><div className="spinner" /><span>Loading...</span></div>
          ) : renderTable()}
        </div>
      </div>

      {showDetailModal && (
        <PlayerDetailModal
          playerName={detailPlayerName}
          playerId={detailPlayerId}
          data={playerDetail}
          loading={detailLoading}
          onClose={() => { setShowDetailModal(false); setPlayerDetail(null); }}
          onAddPick={(id, name) => { setShowDetailModal(false); openAddRec(id, name); }}
        />
      )}

      {showAddRecModal && (
        <AddRecommendationModal
          playerUuid={addRecPlayerUuid}
          playerName={addRecPlayerName}
          onClose={() => setShowAddRecModal(false)}
        />
      )}
    </div>
  );
}