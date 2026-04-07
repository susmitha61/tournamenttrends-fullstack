package com.project.performanceservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

public class IplDataDTO {

    private Integer zeros;
    private Integer fifties;
    private Integer century;
    private String team;
    private String player;

    @JsonProperty("Tournament")
    private String tournament;

    @JsonProperty("Matches")
    private Integer matches;

    @JsonProperty("Batting_Innings")
    private Integer battingInnings;

    @JsonProperty("Not_Out")
    private Integer notOut;

    @JsonProperty("Runs")
    private Integer runs;

    @JsonProperty("Highest_Score")
    private String highestScore;

    @JsonProperty("Batting_Average")
    private Double battingAverage;

    @JsonProperty("Balls_Faced")
    private Integer ballsFaced;

    @JsonProperty("Strike_Rate")
    private Double strikeRate;

    private Integer fours;
    private Integer six;

    @JsonProperty("bowling_Innings")
    @JsonDeserialize(using = DashToNullIntDeserializer.class)
    private Integer bowlingInnings;

    @JsonProperty("Overs_Bowled")
    private Double oversBowled;

    @JsonProperty("Maidens Bowled")
    private Integer maidensBowled;

    @JsonProperty("Runs Conceded")
    private Integer runsConceded;

    @JsonProperty("Wickets_Taken")
    private Integer wicketsTaken;

    @JsonProperty("Best_bowling_Figures")
    private String bestBowlingFigures;

    @JsonProperty("bowling Average")
    private Double bowlingAverage;

    @JsonProperty("bowling Economy Rate")
    private Double bowlingEconomyRate;

    @JsonProperty("bowling Strike Rate")
    private Double bowlingStrikeRate;

    @JsonProperty("4+ Innings Wickets")
    private Integer fourPlusWickets;

    @JsonProperty("5+ Innings Wickets")
    private Integer fivePlusWickets;

    @JsonProperty("Catches Taken")
    private Integer catchesTaken;

    @JsonProperty("Stumpings Made")
    private Integer stumpingsMade;
    
    @JsonProperty("id")
    private String playerId;  
    
    private Double performanceScore;
    private Double rating;


    public Integer getZeros() { return zeros; }
    public void setZeros(Integer zeros) { this.zeros = zeros; }

    public Integer getFifties() { return fifties; }
    public void setFifties(Integer fifties) { this.fifties = fifties; }

    public Integer getCentury() { return century; }
    public void setCentury(Integer century) { this.century = century; }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }

    public String getPlayer() { return player; }
    public void setPlayer(String player) { this.player = player; }

    public String getTournament() { return tournament; }
    public void setTournament(String tournament) { this.tournament = tournament; }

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

    public String getId() { return playerId; }
    public void setId(String playerId) { this.playerId = playerId; }
    
    public Double getPerformanceScore() {
        return performanceScore;
    }

    public void setPerformanceScore(Double performanceScore) {
        this.performanceScore = performanceScore;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }
}