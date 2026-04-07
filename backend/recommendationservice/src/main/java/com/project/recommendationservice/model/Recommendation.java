package com.project.recommendationservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommendations")
public class Recommendation {

    @Id
    @Column(name = "recommendation_id", nullable = false, unique = true)
    private String recommendationId = UUID.randomUUID().toString();
    private String userId;
    private String username;
    private String playerUuid;
    private String playerName;
    private String teams;
    private String tournaments;
    private Integer totalMatches;
    private Integer totalRuns;
    private Integer totalFours;
    private Integer totalSixes;
    private Integer totalFifties;
    private Integer totalCenturies;
    private String  highestScore;
    private Double  battingAverage;
    private Double  aggregatedStrikeRate;
    private Integer totalWickets;
    private Double  totalOversBowled;
    private Integer totalRunsConceded;
    private Double  economyRate;
    private Double  bowlingAverage;
    private Double  bowlingStrikeRate;
    private Integer totalCatches;
    private Integer totalStumpings;
    private Double  performanceScore;
    private Double  rating;
    private Double  recommendationScore;
    private String  comments;
    private LocalDateTime addedDate = LocalDateTime.now();

    public String getRecommendationId() { return recommendationId; }
    public void setRecommendationId(String recommendationId) { this.recommendationId = recommendationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(String playerUuid) { this.playerUuid = playerUuid; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public String getTeams() { return teams; }
    public void setTeams(String teams) { this.teams = teams; }

    public String getTournaments() { return tournaments; }
    public void setTournaments(String tournaments) { this.tournaments = tournaments; }

    public Integer getTotalMatches() { return totalMatches; }
    public void setTotalMatches(Integer totalMatches) { this.totalMatches = totalMatches; }

    public Integer getTotalRuns() { return totalRuns; }
    public void setTotalRuns(Integer totalRuns) { this.totalRuns = totalRuns; }

    public Integer getTotalFours() { return totalFours; }
    public void setTotalFours(Integer totalFours) { this.totalFours = totalFours; }

    public Integer getTotalSixes() { return totalSixes; }
    public void setTotalSixes(Integer totalSixes) { this.totalSixes = totalSixes; }

    public Integer getTotalFifties() { return totalFifties; }
    public void setTotalFifties(Integer totalFifties) { this.totalFifties = totalFifties; }

    public Integer getTotalCenturies() { return totalCenturies; }
    public void setTotalCenturies(Integer totalCenturies) { this.totalCenturies = totalCenturies; }

    public String getHighestScore() { return highestScore; }
    public void setHighestScore(String highestScore) { this.highestScore = highestScore; }

    public Double getBattingAverage() { return battingAverage; }
    public void setBattingAverage(Double battingAverage) { this.battingAverage = battingAverage; }

    public Double getAggregatedStrikeRate() { return aggregatedStrikeRate; }
    public void setAggregatedStrikeRate(Double aggregatedStrikeRate) { this.aggregatedStrikeRate = aggregatedStrikeRate; }

    public Integer getTotalWickets() { return totalWickets; }
    public void setTotalWickets(Integer totalWickets) { this.totalWickets = totalWickets; }

    public Double getTotalOversBowled() { return totalOversBowled; }
    public void setTotalOversBowled(Double totalOversBowled) { this.totalOversBowled = totalOversBowled; }

    public Integer getTotalRunsConceded() { return totalRunsConceded; }
    public void setTotalRunsConceded(Integer totalRunsConceded) { this.totalRunsConceded = totalRunsConceded; }

    public Double getEconomyRate() { return economyRate; }
    public void setEconomyRate(Double economyRate) { this.economyRate = economyRate; }

    public Double getBowlingAverage() { return bowlingAverage; }
    public void setBowlingAverage(Double bowlingAverage) { this.bowlingAverage = bowlingAverage; }

    public Double getBowlingStrikeRate() { return bowlingStrikeRate; }
    public void setBowlingStrikeRate(Double bowlingStrikeRate) { this.bowlingStrikeRate = bowlingStrikeRate; }

    public Integer getTotalCatches() { return totalCatches; }
    public void setTotalCatches(Integer totalCatches) { this.totalCatches = totalCatches; }

    public Integer getTotalStumpings() { return totalStumpings; }
    public void setTotalStumpings(Integer totalStumpings) { this.totalStumpings = totalStumpings; }

    public Double getPerformanceScore() { return performanceScore; }
    public void setPerformanceScore(Double performanceScore) { this.performanceScore = performanceScore; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Double getRecommendationScore() { return recommendationScore; }
    public void setRecommendationScore(Double recommendationScore) { this.recommendationScore = recommendationScore; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public LocalDateTime getAddedDate() { return addedDate; }
    public void setAddedDate(LocalDateTime addedDate) { this.addedDate = addedDate; }
}