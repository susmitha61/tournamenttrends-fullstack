import React from 'react';
import type { PlayerByNameResponse } from '../types';
import './PlayerDetailModal.css';

interface Props {
  playerName: string;
  playerId: string;
  data: PlayerByNameResponse | null;
  loading: boolean;
  onClose: () => void;
  onAddPick: (playerUuid: string, playerName: string) => void; 
}

const Stat = ({ label, value }: { label: string; value: any }) => (
  <div className="stat-row">
    <span className="stat-key">{label}</span>
    <span className="stat-val">{value ?? '—'}</span>
  </div>
);

export default function PlayerDetailModal({ playerName, playerId, data, loading, onClose, onAddPick }: Props) {
  const c = data?.careerStats;

  const renderStars = (rating: number) => {
    const full = Math.round(rating);
    return (
      <span>
        <span className="stars">{'★'.repeat(Math.min(full,5))}{'☆'.repeat(Math.max(0,5-full))}</span>
        <span style={{ fontFamily:'JetBrains Mono,monospace', color:'var(--gold)', marginLeft:6, fontSize:'0.82rem' }}>
          {rating?.toFixed(1)}
        </span>
      </span>
    );
  };

  return (
    <div className="modal-overlay" onClick={e => { if (e.target === e.currentTarget) onClose(); }}>
      <div className="player-modal">
        {/* Header */}
        <div className="pm-header">
          <div className="pm-avatar">{playerName.slice(0,2).toUpperCase()}</div>
          <div className="pm-title-block">
            <h2 className="pm-name font-display">{data?.playerName || playerName}</h2>
            {data && (
              <p className="pm-meta">
                {data.allTeams} · {data.allTournaments}
              </p>
            )}
          </div>
          <div className="pm-header-right">
            {c && <div className="pm-rating">{renderStars(c.rating)}</div>}
            <button className="modal-close" onClick={onClose}>✕</button>
          </div>
        </div>

        {loading ? (
          <div className="loading-wrapper"><div className="spinner" /><span>Loading player data...</span></div>
        ) : !data ? (
          <div className="empty-state"><div className="empty-icon">😕</div><h3>NO DATA</h3><p>Could not load player details.</p></div>
        ) : (
          <div className="pm-body">
            {/* KPIs */}
            {c && (
              <div className="pm-kpi-row">
                <div className="pm-kpi">
                  <span className="kpi-v">{c.totalRuns}</span>
                  <span className="kpi-l">Career Runs</span>
                </div>
                <div className="pm-kpi">
                  <span className="kpi-v">{c.totalMatches}</span>
                  <span className="kpi-l">Matches</span>
                </div>
                <div className="pm-kpi">
                  <span className="kpi-v">{c.totalWickets}</span>
                  <span className="kpi-l">Wickets</span>
                </div>
                <div className="pm-kpi perf">
                  <span className="kpi-v">{c.performanceScore?.toFixed(1)}</span>
                  <span className="kpi-l">Perf. Score</span>
                </div>
              </div>
            )}

            {/* Stats grid */}
            {c && (
              <div className="pm-stats-grid">
                <div className="pm-stat-block">
                  <h4 className="stat-block-title">BATTING</h4>
                  <Stat label="Innings"        value={c.totalBattingInnings} />
                  <Stat label="Not Outs"       value={c.totalNotOut} />
                  <Stat label="Highest Score"  value={c.overallHighestScore} />
                  <Stat label="Average"        value={c.aggregatedBattingAverage?.toFixed(2)} />
                  <Stat label="Strike Rate"    value={c.aggregatedStrikeRate?.toFixed(2)} />
                  <Stat label="Fours"          value={c.totalFours} />
                  <Stat label="Sixes"          value={c.totalSixes} />
                  <Stat label="Fifties"        value={c.totalFifties} />
                  <Stat label="Centuries"      value={c.totalCenturies} />
                </div>
                <div className="pm-stat-block">
                  <h4 className="stat-block-title">BOWLING</h4>
                  <Stat label="Wickets"        value={c.totalWickets} />
                  <Stat label="Overs Bowled"   value={c.totalOversBowled?.toFixed(1)} />
                  <Stat label="Runs Conceded"  value={c.totalRunsConceded} />
                  <Stat label="Economy Rate"   value={c.aggregatedEconomyRate?.toFixed(2)} />
                  <Stat label="Bowl Average"   value={c.aggregatedBowlingAverage?.toFixed(2)} />
                  <Stat label="Bowl Strike Rt" value={c.aggregatedBowlingStrikeRate?.toFixed(2)} />
                </div>
                <div className="pm-stat-block">
                  <h4 className="stat-block-title">FIELDING</h4>
                  <Stat label="Catches"        value={c.totalCatches} />
                  <Stat label="Stumpings"      value={c.totalStumpings} />
                </div>
              </div>
            )}

            {/* Seasons */}
            {data.seasons && data.seasons.length > 0 && (
              <div className="pm-seasons">
                <h4 className="stat-block-title" style={{ marginBottom: 12 }}>SEASON BREAKDOWN</h4>
                <div className="seasons-table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>TOURNAMENT</th>
                        <th>TEAM</th>
                        <th>M</th>
                        <th>RUNS</th>
                        <th>HS</th>
                        <th>AVG</th>
                        <th>SR</th>
                        <th>WKTS</th>
                        <th>ECON</th>
                        <th>CATCHES</th>
                      </tr>
                    </thead>
                    <tbody>
                      {data.seasons.map((s, i) => (
                        <tr key={i}>
                          <td><span className="badge badge-muted">{s.tournament}</span></td>
                          <td>{s.team}</td>
                          <td className="mono-text">{s.matches}</td>
                          <td className="mono-text bold-stat">{s.runs}</td>
                          <td className="mono-text">{s.highestScore}</td>
                          <td className="mono-text">{s.battingAverage?.toFixed(2)}</td>
                          <td className="mono-text">{s.strikeRate?.toFixed(2)}</td>
                          <td className="mono-text">{s.wicketsTaken}</td>
                          <td className="mono-text">{s.economyRate?.toFixed(2)}</td>
                          <td className="mono-text">{s.catchesTaken}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            <div className="pm-footer">
              <button className="btn btn-primary" onClick={() => onAddPick(data.playerUuid!, playerName)}>
                ⭐ Add to My Picks
              </button>
              <button className="btn btn-ghost" onClick={onClose}>Close</button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}