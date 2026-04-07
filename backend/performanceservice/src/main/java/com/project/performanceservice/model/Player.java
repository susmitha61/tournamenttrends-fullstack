package com.project.performanceservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Player")
public class Player {

    @Id
    @Column(name = "player_id")
    private String playerId;
    @Column(name = "player_uuid")
    private String playerUuid; 
    private String player;
    private String team;
    private String tournament;
    private Integer zeros;
    private Integer fifties;
    private Integer century;
    private Integer matches;
    private Integer battingInnings;
    private Integer notOut;
    private Integer runs;
    private String  highestScore;
    private Double  battingAverage;
    private Integer ballsFaced;
    private Double  strikeRate;
    private Integer fours;
    private Integer six;
    private Integer bowlingInnings;
    private Double  oversBowled;
    private Integer maidensBowled;
    private Integer runsConceded;
    private Integer wicketsTaken;
    private String  bestBowlingFigures;
    private Double  bowlingAverage;
    private Double  bowlingEconomyRate;
    private Double  bowlingStrikeRate;
    private Integer fourPlusWickets;
    private Integer fivePlusWickets;
    private Integer catchesTaken;
    private Integer stumpingsMade;
    @Column(length = 500)
    private String allTeams;           
    @Column(length = 500)
    private String allTournaments;
    private Integer totalRecords;    
    private Integer totalMatches;
    private Integer totalRuns;
    private Integer totalFours;
    private Integer totalSixes;
    private Integer totalBallsFaced;
    private Integer totalBattingInnings;
    private Integer totalNotOut;
    private Integer totalFifties;
    private Integer totalCenturies;
    private String overallHighestScore;  
    private Double  aggregatedBattingAverage;
    private Double  aggregatedStrikeRate;
    private Integer totalWickets;
    private Double  totalOversBowled;
    private Integer totalRunsConceded;
    private Double  aggregatedEconomyRate;
    private Double  aggregatedBowlingAverage;
    private Double  aggregatedBowlingStrikeRate;
    private Integer totalCatches;
    private Integer totalStumpings;
    private Double  performanceScore;
    private Double  rating;
    private LocalDateTime lastSyncedAt;
    
    public String getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(String playerUuid) { this.playerUuid = playerUuid; }
    
    public String getPlayerId() { return playerId; }
    public void setPlayerId(String playerId) { this.playerId = playerId; }

    public String getPlayer() { return player; }
    public void setPlayer(String player) { this.player = player; }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }

    public String getTournament() { return tournament; }
    public void setTournament(String tournament) { this.tournament = tournament; }

    public Integer getZeros() { return zeros; }
    public void setZeros(Integer zeros) { this.zeros = zeros; }

    public Integer getFifties() { return fifties; }
    public void setFifties(Integer fifties) { this.fifties = fifties; }

    public Integer getCentury() { return century; }
    public void setCentury(Integer century) { this.century = century; }

    public Integer getMatches() { return matches; }
    public void setMatches(Integer matches) { this.matches = matches; }

    public Integer getBattingInnings() { return battingInnings; }
    public void setBattingInnings(Integer battingInnings) { this.battingInnings = battingInnings; }

    public Integer getNotOut() { return notOut; }
    public void setNotOut(Integer notOut) { this.notOut = notOut; }

    public Integer getRuns() { return runs; }
    public void setRuns(Integer runs) { this.runs = runs; }

    public String getHighestScore() { return highestScore; }
    public void setHighestScore(String highestScore) { this.highestScore = highestScore; }

    public Double getBattingAverage() { return battingAverage; }
    public void setBattingAverage(Double battingAverage) { this.battingAverage = battingAverage; }

    public Integer getBallsFaced() { return ballsFaced; }
    public void setBallsFaced(Integer ballsFaced) { this.ballsFaced = ballsFaced; }

    public Double getStrikeRate() { return strikeRate; }
    public void setStrikeRate(Double strikeRate) { this.strikeRate = strikeRate; }

    public Integer getFours() { return fours; }
    public void setFours(Integer fours) { this.fours = fours; }

    public Integer getSix() { return six; }
    public void setSix(Integer six) { this.six = six; }

    public Integer getBowlingInnings() { return bowlingInnings; }
    public void setBowlingInnings(Integer bowlingInnings) { this.bowlingInnings = bowlingInnings; }

    public Double getOversBowled() { return oversBowled; }
    public void setOversBowled(Double oversBowled) { this.oversBowled = oversBowled; }

    public Integer getMaidensBowled() { return maidensBowled; }
    public void setMaidensBowled(Integer maidensBowled) { this.maidensBowled = maidensBowled; }

    public Integer getRunsConceded() { return runsConceded; }
    public void setRunsConceded(Integer runsConceded) { this.runsConceded = runsConceded; }

    public Integer getWicketsTaken() { return wicketsTaken; }
    public void setWicketsTaken(Integer wicketsTaken) { this.wicketsTaken = wicketsTaken; }

    public String getBestBowlingFigures() { return bestBowlingFigures; }
    public void setBestBowlingFigures(String bestBowlingFigures) { this.bestBowlingFigures = bestBowlingFigures; }

    public Double getBowlingAverage() { return bowlingAverage; }
    public void setBowlingAverage(Double bowlingAverage) { this.bowlingAverage = bowlingAverage; }

    public Double getBowlingEconomyRate() { return bowlingEconomyRate; }
    public void setBowlingEconomyRate(Double bowlingEconomyRate) { this.bowlingEconomyRate = bowlingEconomyRate; }

    public Double getBowlingStrikeRate() { return bowlingStrikeRate; }
    public void setBowlingStrikeRate(Double bowlingStrikeRate) { this.bowlingStrikeRate = bowlingStrikeRate; }

    public Integer getFourPlusWickets() { return fourPlusWickets; }
    public void setFourPlusWickets(Integer fourPlusWickets) { this.fourPlusWickets = fourPlusWickets; }

    public Integer getFivePlusWickets() { return fivePlusWickets; }
    public void setFivePlusWickets(Integer fivePlusWickets) { this.fivePlusWickets = fivePlusWickets; }

    public Integer getCatchesTaken() { return catchesTaken; }
    public void setCatchesTaken(Integer catchesTaken) { this.catchesTaken = catchesTaken; }

    public Integer getStumpingsMade() { return stumpingsMade; }
    public void setStumpingsMade(Integer stumpingsMade) { this.stumpingsMade = stumpingsMade; }

    public String getAllTeams() { return allTeams; }
    public void setAllTeams(String allTeams) { this.allTeams = allTeams; }

    public String getAllTournaments() { return allTournaments; }
    public void setAllTournaments(String allTournaments) { this.allTournaments = allTournaments; }

    public Integer getTotalRecords() { return totalRecords; }
    public void setTotalRecords(Integer totalRecords) { this.totalRecords = totalRecords; }

    public Integer getTotalMatches() { return totalMatches; }
    public void setTotalMatches(Integer totalMatches) { this.totalMatches = totalMatches; }

    public Integer getTotalRuns() { return totalRuns; }
    public void setTotalRuns(Integer totalRuns) { this.totalRuns = totalRuns; }

    public Integer getTotalFours() { return totalFours; }
    public void setTotalFours(Integer totalFours) { this.totalFours = totalFours; }

    public Integer getTotalSixes() { return totalSixes; }
    public void setTotalSixes(Integer totalSixes) { this.totalSixes = totalSixes; }

    public Integer getTotalBallsFaced() { return totalBallsFaced; }
    public void setTotalBallsFaced(Integer totalBallsFaced) { this.totalBallsFaced = totalBallsFaced; }

    public Integer getTotalBattingInnings() { return totalBattingInnings; }
    public void setTotalBattingInnings(Integer totalBattingInnings) { this.totalBattingInnings = totalBattingInnings; }

    public Integer getTotalNotOut() { return totalNotOut; }
    public void setTotalNotOut(Integer totalNotOut) { this.totalNotOut = totalNotOut; }

    public Integer getTotalFifties() { return totalFifties; }
    public void setTotalFifties(Integer totalFifties) { this.totalFifties = totalFifties; }

    public Integer getTotalCenturies() { return totalCenturies; }
    public void setTotalCenturies(Integer totalCenturies) { this.totalCenturies = totalCenturies; }
    
    public String getOverallHighestScore() { return overallHighestScore; }
    public void setOverallHighestScore(String overallHighestScore) { this.overallHighestScore = overallHighestScore; }

    public Double getAggregatedBattingAverage() { return aggregatedBattingAverage; }
    public void setAggregatedBattingAverage(Double aggregatedBattingAverage) { this.aggregatedBattingAverage = aggregatedBattingAverage; }

    public Double getAggregatedStrikeRate() { return aggregatedStrikeRate; }
    public void setAggregatedStrikeRate(Double aggregatedStrikeRate) { this.aggregatedStrikeRate = aggregatedStrikeRate; }

    public Integer getTotalWickets() { return totalWickets; }
    public void setTotalWickets(Integer totalWickets) { this.totalWickets = totalWickets; }

    public Double getTotalOversBowled() { return totalOversBowled; }
    public void setTotalOversBowled(Double totalOversBowled) { this.totalOversBowled = totalOversBowled; }

    public Integer getTotalRunsConceded() { return totalRunsConceded; }
    public void setTotalRunsConceded(Integer totalRunsConceded) { this.totalRunsConceded = totalRunsConceded; }

    public Double getAggregatedEconomyRate() { return aggregatedEconomyRate; }
    public void setAggregatedEconomyRate(Double aggregatedEconomyRate) { this.aggregatedEconomyRate = aggregatedEconomyRate; }

    public Double getAggregatedBowlingAverage() { return aggregatedBowlingAverage; }
    public void setAggregatedBowlingAverage(Double aggregatedBowlingAverage) { this.aggregatedBowlingAverage = aggregatedBowlingAverage; }

    public Double getAggregatedBowlingStrikeRate() { return aggregatedBowlingStrikeRate; }
    public void setAggregatedBowlingStrikeRate(Double aggregatedBowlingStrikeRate) { this.aggregatedBowlingStrikeRate = aggregatedBowlingStrikeRate; }

    public Integer getTotalCatches() { return totalCatches; }
    public void setTotalCatches(Integer totalCatches) { this.totalCatches = totalCatches; }

    public Integer getTotalStumpings() { return totalStumpings; }
    public void setTotalStumpings(Integer totalStumpings) { this.totalStumpings = totalStumpings; }

    public Double getPerformanceScore() { return performanceScore; }
    public void setPerformanceScore(Double performanceScore) { this.performanceScore = performanceScore; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public LocalDateTime getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(LocalDateTime lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
}