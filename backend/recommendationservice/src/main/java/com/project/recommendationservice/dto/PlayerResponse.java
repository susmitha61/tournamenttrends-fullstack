package com.project.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayerResponse {

    private String playerUuid;
    private String playerName; 
    private String allTeams;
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
    private String  overallHighestScore;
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

    public String getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(String playerUuid) { this.playerUuid = playerUuid; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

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
}