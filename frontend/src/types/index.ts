
export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthState {
  token: string | null;
  username: string | null;
  role: 'ADMIN' | 'MANAGER' | 'USER' | null;
  userId: string | null;
}

export interface User {
  userid: string;
  id: string;
  username: string;
  firstname: string;
  lastname: string;
  email: string;
  password?: string;
  address: string;
  phone: string;
  country: string;
  age: number;
  role: 'ADMIN' | 'MANAGER' | 'USER';
  createdDate: string;
}

export interface RegisterRequest {
  username: string;
  firstname: string;
  lastname: string;
  email: string;
  password: string;
  address: string;
  phone: string;
  country: string;
  age: number;
  role: 'ADMIN' | 'MANAGER' | 'USER';
}

export interface UpdateProfileRequest {
  address?: string;
  phone?: string;
  country?: string;
  age?: number;
  role?: string;
}

export interface Player {
  playerId: string;
  playerUuid?: string;       
  player: string;
  team: string;
  tournament: string;
  zeros?: number;
  fifties?: number;
  century?: number;
  matches?: number;
  battingInnings?: number;
  notOut?: number;
  runs?: number;
  highestScore?: string;
  battingAverage?: number;
  ballsFaced?: number;
  strikeRate?: number;
  fours?: number;
  six?: number;
  bowlingInnings?: number;
  oversBowled?: number;
  maidensBowled?: number;
  runsConceded?: number;
  wicketsTaken?: number;
  bestBowlingFigures?: string;
  bowlingAverage?: number;
  bowlingEconomyRate?: number;
  bowlingStrikeRate?: number;
  fourPlusWickets?: number;
  fivePlusWickets?: number;
  catchesTaken?: number;
  stumpingsMade?: number;
  allTeams?: string;
  allTournaments?: string;
  totalRecords?: number;
  totalMatches?: number;
  totalRuns?: number;
  totalFours?: number;
  totalSixes?: number;
  totalBallsFaced?: number;
  totalBattingInnings?: number;
  totalNotOut?: number;
  totalFifties?: number;
  totalCenturies?: number;
  overallHighestScore?: string;
  aggregatedBattingAverage?: number;
  aggregatedStrikeRate?: number;
  totalWickets?: number;
  totalOversBowled?: number;
  totalRunsConceded?: number;
  aggregatedEconomyRate?: number;
  aggregatedBowlingAverage?: number;
  aggregatedBowlingStrikeRate?: number;
  totalCatches?: number;
  totalStumpings?: number;
  performanceScore?: number;
  rating?: number;
  lastSyncedAt?: string;
}

export interface PlayerByNameResponse {
  playerUuid?: string;       
  playerName: string;
  totalRecords: number;
  allTeams: string;
  allTournaments: string;
  seasons: Season[];
  careerStats: CareerStats;
}

export interface Season {
  playerId: string;
  team: string;
  tournament: string;
  matches: number;
  runs: number;
  fours: number;
  sixes: number;
  ballsFaced: number;
  battingInnings: number;
  notOut: number;
  highestScore: string;
  strikeRate: number;
  battingAverage: number;
  wicketsTaken: number | null;
  oversBowled: number | null;
  runsConceded: number | null;
  economyRate: number | null;
  catchesTaken: number;
  stumpingsMade: number;
}

export interface CareerStats {
  totalMatches: number;
  totalRuns: number;
  totalFours: number;
  totalSixes: number;
  totalBallsFaced: number;
  totalBattingInnings: number;
  totalNotOut: number;
  totalFifties: number;
  totalCenturies: number;
  overallHighestScore: string;
  aggregatedStrikeRate: number;
  aggregatedBattingAverage: number;
  totalWickets: number;
  totalOversBowled: number;
  totalRunsConceded: number;
  aggregatedEconomyRate: number;
  aggregatedBowlingAverage: number;
  aggregatedBowlingStrikeRate: number;
  totalCatches: number;
  totalStumpings: number;
  performanceScore: number;
  rating: number;
}

export interface Recommendation {
  recommendationId: string;
  userId: string;
  username: string;
  playerUuid: string;        
  playerName: string;
  teams: string;
  tournaments: string;
  totalMatches: number;
  totalRuns: number;
  totalFours: number;
  totalSixes: number;
  totalFifties: number;
  totalCenturies: number;
  highestScore: string;
  battingAverage: number;
  aggregatedStrikeRate: number;
  totalWickets: number;
  totalOversBowled: number;
  totalRunsConceded: number;
  economyRate: number;
  bowlingAverage: number;
  bowlingStrikeRate: number;
  totalCatches: number;
  totalStumpings: number;
  performanceScore: number;
  rating: number;
  recommendationScore: number;
  comments: string;
  addedDate: string;
}

export interface AddRecommendationRequest {
  playerUuid: string;   
  comments: string;
}

export interface UpdateRecommendationRequest {
  playerUuid?: string;  
  comments?: string;
}

