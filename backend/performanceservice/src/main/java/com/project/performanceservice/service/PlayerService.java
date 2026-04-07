package com.project.performanceservice.service;

import com.project.performanceservice.dto.IplDataDTO;
import com.project.performanceservice.model.Player;
import com.project.performanceservice.repository.PlayerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

@Service
public class PlayerService {

    @Autowired private RestTemplate restTemplate;
    @Autowired private PlayerRepository playerRepo;

    private static final String IPL_API_URL =
    	    System.getenv().getOrDefault("IPL_API_URL",
    	    "http://ipl-data-api:80/ipldata");

    public Map<String, Object> syncAll() {
        List<IplDataDTO> all = fetchFromApi();
        if (all == null)
            return Map.of("status", "failed",
                          "reason", "Cannot reach ipldata API or empty response");

        all.stream().filter(d -> d.getId() != null).forEach(this::saveDto);

        Map<String, List<Player>> grouped = playerRepo.findAll().stream()
                .filter(p -> p.getPlayer() != null)
                .collect(Collectors.groupingBy(p -> p.getPlayer().trim()));

        grouped.forEach((name, records) -> {
            String uuid = records.stream()
                    .map(Player::getPlayerUuid)
                    .filter(u -> u != null && !u.isBlank())
                    .findFirst()
                    .orElse(UUID.randomUUID().toString());
            writeAggregates(records, uuid);
        });

        return Map.of(
                "status",             "success",
                "totalRawRecords",    all.size(),
                "totalUniquePlayers", grouped.size(),
                "syncedAt",           LocalDateTime.now().toString());
    }

    public Optional<Player> getByPlayerId(String playerId) {
        return playerRepo.findById(playerId);
    }

    public Map<String, Object> getGroupedByPlayerUuid(String playerUuid) {
        List<Player> records = playerRepo.findByPlayerUuid(playerUuid);
        return records.isEmpty() ? null : buildGroupedResponse(records);
    }

    public Map<String, Object> getGroupedByPlayerName(String name) {
        List<Player> records = playerRepo.findByPlayerIgnoreCase(name.trim());
        return records.isEmpty() ? null : buildGroupedResponse(records);
    }

    public List<Player> getAllPlayers() {
        return playerRepo.findAll();
    }

    public List<Player> filter(String property, String value) {
        return switch (property.toLowerCase()) {
            case "player"     -> playerRepo.findByPlayerIgnoreCase(value);
            case "team"       -> playerRepo.findByTeamIgnoreCase(value);
            case "tournament" -> playerRepo.findByTournamentIgnoreCase(value);
            default           -> Collections.emptyList();
        };
    }

    public List<Player> search(String query) {
        if (query == null || query.isBlank()) return Collections.emptyList();
        return playerRepo.findByPlayerContainingIgnoreCase(query.trim());
    }


    private Map<String, Object> buildGroupedResponse(List<Player> records) {
        AggregateStats agg = computeAggregates(records);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("playerUuid",     records.get(0).getPlayerUuid());
        result.put("playerName",     records.get(0).getPlayer());
        result.put("totalRecords",   records.size());
        result.put("allTeams",       agg.allTeams);
        result.put("allTournaments", agg.allTournaments);
        result.put("seasons",        buildSeasonList(records));
        result.put("careerStats",    buildCareerStatsMap(agg));
        return result;
    }

    private List<Map<String, Object>> buildSeasonList(List<Player> records) {
        return records.stream().map(p -> {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("playerId",       p.getPlayerId());
            s.put("team",           p.getTeam());
            s.put("tournament",     p.getTournament());
            s.put("matches",        p.getMatches());
            s.put("runs",           p.getRuns());
            s.put("fours",          p.getFours());
            s.put("sixes",          p.getSix());
            s.put("ballsFaced",     p.getBallsFaced());
            s.put("battingInnings", p.getBattingInnings());
            s.put("notOut",         p.getNotOut());
            s.put("highestScore",   p.getHighestScore());
            s.put("strikeRate",     p.getStrikeRate());
            s.put("battingAverage", p.getBattingAverage());
            s.put("wicketsTaken",   p.getWicketsTaken());
            s.put("oversBowled",    p.getOversBowled());
            s.put("runsConceded",   p.getRunsConceded());
            s.put("economyRate",    p.getBowlingEconomyRate());
            s.put("catchesTaken",   p.getCatchesTaken());
            s.put("stumpingsMade",  p.getStumpingsMade());
            return s;
        }).collect(Collectors.toList());
    }

    private Map<String, Object> buildCareerStatsMap(AggregateStats s) {
        Map<String, Object> cs = new LinkedHashMap<>();
        cs.put("totalMatches",                s.totalMatches);
        cs.put("totalRuns",                   s.totalRuns);
        cs.put("totalFours",                  s.totalFours);
        cs.put("totalSixes",                  s.totalSixes);
        cs.put("totalBallsFaced",             s.totalBalls);
        cs.put("totalBattingInnings",         s.totalInnings);
        cs.put("totalNotOut",                 s.totalNotOut);
        cs.put("totalFifties",                s.totalFifties);
        cs.put("totalCenturies",              s.totalHundreds);
        cs.put("overallHighestScore",         s.overallHighestScore);
        cs.put("aggregatedStrikeRate",        s.strikeRate);
        cs.put("aggregatedBattingAverage",    s.battingAvg);
        cs.put("totalWickets",                s.totalWickets);
        cs.put("totalOversBowled",            round(s.totalOvers));
        cs.put("totalRunsConceded",           s.totalRunsConc);
        cs.put("aggregatedEconomyRate",       s.economy);
        cs.put("aggregatedBowlingAverage",    s.bowlAvg);
        cs.put("aggregatedBowlingStrikeRate", s.bowlSR);
        cs.put("totalCatches",                s.totalCatches);
        cs.put("totalStumpings",              s.totalStumpings);
        cs.put("performanceScore",            s.perfScore);
        cs.put("rating",                      s.rating);
        return cs;
    }

    private AggregateStats computeAggregates(List<Player> records) {
        AggregateStats s = new AggregateStats();

        s.allTeams = records.stream()
                .map(Player::getTeam).filter(Objects::nonNull)
                .distinct().collect(Collectors.joining(", "));

        s.allTournaments = records.stream()
                .map(Player::getTournament).filter(Objects::nonNull)
                .distinct().collect(Collectors.joining(", "));

        s.totalMatches   = sumInt(records, p -> nullSafe(p.getMatches()));
        s.totalRuns      = sumInt(records, p -> nullSafe(p.getRuns()));
        s.totalFours     = sumInt(records, p -> nullSafe(p.getFours()));
        s.totalSixes     = sumInt(records, p -> nullSafe(p.getSix()));
        s.totalBalls     = sumInt(records, p -> nullSafe(p.getBallsFaced()));
        s.totalInnings   = sumInt(records, p -> nullSafe(p.getBattingInnings()));
        s.totalNotOut    = sumInt(records, p -> nullSafe(p.getNotOut()));
        s.totalFifties   = sumInt(records, p -> nullSafe(p.getFifties()));
        s.totalHundreds  = sumInt(records, p -> nullSafe(p.getCentury()));
        s.totalWickets   = sumInt(records, p -> nullSafe(p.getWicketsTaken()));
        s.totalRunsConc  = sumInt(records, p -> nullSafe(p.getRunsConceded()));
        s.totalCatches   = sumInt(records, p -> nullSafe(p.getCatchesTaken()));
        s.totalStumpings = sumInt(records, p -> nullSafe(p.getStumpingsMade()));
        s.totalOvers     = records.stream()
                .mapToDouble(p -> p.getOversBowled() != null ? p.getOversBowled() : 0.0).sum();

        s.overallHighestScore = records.stream()
                .map(Player::getHighestScore)
                .filter(hs -> hs != null && !hs.equals("-"))
                .max(Comparator.comparingInt(this::parseScore))
                .orElse("0");
        s.strikeRate = s.totalBalls > 0
                ? round(s.totalRuns * 100.0 / s.totalBalls) : 0.0;
        int dismissals = s.totalInnings - s.totalNotOut;
        s.battingAvg = dismissals > 0
                ? round((double) s.totalRuns / dismissals) : s.totalRuns;
        s.economy    = s.totalOvers > 0
                ? round(s.totalRunsConc / s.totalOvers) : 0.0;
        s.bowlAvg    = s.totalWickets > 0
                ? round((double) s.totalRunsConc / s.totalWickets) : 0.0;
        s.bowlSR     = s.totalWickets > 0
                ? round(s.totalOvers * 6.0 / s.totalWickets) : 0.0;

        s.perfScore = calculatePerformanceScore(s);
        s.rating    = round(Math.min(5.0, s.perfScore / 1000.0 * 5.0));
        return s;
    }

    private double calculatePerformanceScore(AggregateStats s) {
        double batting = (s.totalRuns     * 0.5)
                       + (s.totalFours    * 2.0)
                       + (s.totalSixes    * 3.0)
                       + (s.totalFifties  * 10.0)
                       + (s.totalHundreds * 25.0)
                       + (s.strikeRate    * 0.3);

        double bowling = (s.totalWickets  * 20.0)
                       + (s.totalOvers > 0 && s.economy > 0
                             ? Math.max(0, (12.0 - s.economy) * s.totalOvers * 0.5) : 0.0);

        double fielding     = (s.totalCatches   * 5.0) + (s.totalStumpings * 8.0);

        double consistency  = s.totalMatches > 0
                ? (s.totalRuns    / (double) s.totalMatches * 0.2)
                + (s.totalWickets / (double) s.totalMatches * 5.0) : 0.0;

        int    hsVal   = parseScore(s.overallHighestScore);
        double hsBonus = hsVal >= 100 ? 50.0 : hsVal >= 50 ? 25.0 : hsVal >= 30 ? 10.0 : 0.0;

        return round(batting + bowling + fielding + consistency + hsBonus);
    }
    private void writeAggregates(List<Player> records, String playerUuid) {
        if (records.isEmpty()) return;
        AggregateStats s = computeAggregates(records);
        for (Player p : records) {
            p.setPlayerUuid(playerUuid);
            p.setAllTeams(s.allTeams);
            p.setAllTournaments(s.allTournaments);
            p.setTotalRecords(records.size());
            p.setTotalMatches(s.totalMatches);
            p.setTotalRuns(s.totalRuns);
            p.setTotalFours(s.totalFours);
            p.setTotalSixes(s.totalSixes);
            p.setTotalBallsFaced(s.totalBalls);
            p.setTotalBattingInnings(s.totalInnings);
            p.setTotalNotOut(s.totalNotOut);
            p.setTotalFifties(s.totalFifties);
            p.setTotalCenturies(s.totalHundreds);
            p.setOverallHighestScore(s.overallHighestScore);
            p.setAggregatedStrikeRate(s.strikeRate);
            p.setAggregatedBattingAverage(s.battingAvg);
            p.setTotalWickets(s.totalWickets);
            p.setTotalOversBowled(round(s.totalOvers));
            p.setTotalRunsConceded(s.totalRunsConc);
            p.setAggregatedEconomyRate(s.economy);
            p.setAggregatedBowlingAverage(s.bowlAvg);
            p.setAggregatedBowlingStrikeRate(s.bowlSR);
            p.setTotalCatches(s.totalCatches);
            p.setTotalStumpings(s.totalStumpings);
            p.setPerformanceScore(s.perfScore);
            p.setRating(s.rating);
            p.setLastSyncedAt(LocalDateTime.now());
            playerRepo.save(p);
        }
    }

    private List<IplDataDTO> fetchFromApi() {
        try {
            IplDataDTO[] res = restTemplate.getForObject(
                    IPL_API_URL + "?_limit=10000", IplDataDTO[].class);
            return (res == null || res.length == 0) ? null : Arrays.asList(res);
        } catch (Exception e) { return null; }
    }

    private void saveDto(IplDataDTO dto) {
        Player p = playerRepo.findById(dto.getId()).orElse(new Player());
        mapDtoToPlayer(dto, p);
        playerRepo.save(p);
    }

    private void mapDtoToPlayer(IplDataDTO dto, Player p) {
        p.setPlayerId(dto.getId());          
        p.setPlayer(dto.getPlayer());
        p.setTeam(dto.getTeam());            
        p.setTournament(dto.getTournament());
        p.setZeros(dto.getZeros());          
        p.setFifties(dto.getFifties());
        p.setCentury(dto.getCentury());      
        p.setMatches(dto.getMatches());
        p.setBattingInnings(dto.getBattingInnings());
        p.setNotOut(dto.getNotOut());        
        p.setRuns(dto.getRuns());
        p.setHighestScore(dto.getHighestScore());
        p.setBattingAverage(dto.getBattingAverage());
        p.setBallsFaced(dto.getBallsFaced()); 
        p.setStrikeRate(dto.getStrikeRate());
        p.setFours(dto.getFours());           
        p.setSix(dto.getSix());
        p.setBowlingInnings(dto.getBowlingInnings());
        p.setOversBowled(dto.getOversBowled());
        p.setMaidensBowled(dto.getMaidensBowled());
        p.setRunsConceded(dto.getRunsConceded());
        p.setWicketsTaken(dto.getWicketsTaken());
        p.setBestBowlingFigures(dto.getBestBowlingFigures());
        p.setBowlingAverage(dto.getBowlingAverage());
        p.setBowlingEconomyRate(dto.getBowlingEconomyRate());
        p.setBowlingStrikeRate(dto.getBowlingStrikeRate());
        p.setFourPlusWickets(dto.getFourPlusWickets());
        p.setFivePlusWickets(dto.getFivePlusWickets());
        p.setCatchesTaken(dto.getCatchesTaken());
        p.setStumpingsMade(dto.getStumpingsMade());
        p.setLastSyncedAt(LocalDateTime.now());
    }


    private int    nullSafe(Integer v)                            
    { 
    	return v != null ? v : 0; 
    }
    private int    sumInt(List<Player> r, ToIntFunction<Player> f) 
    { 
    	return r.stream().mapToInt(f).sum(); 
    }
    private double round(double v)                                
    {
      return Math.round(v * 100.0) / 100.0; 
     }

    private int parseScore(String hs) {
        if (hs == null || hs.equals("-")) return 0;
        try   
        { 
        	return Integer.parseInt(hs.replace("*", "").trim()); 
        }
        catch (NumberFormatException e) 
        { return 0; }
    }

    private static class AggregateStats {
        String allTeams, allTournaments, overallHighestScore;
        int    totalMatches, totalRuns, totalFours, totalSixes, totalBalls;
        int    totalInnings, totalNotOut, totalFifties, totalHundreds;
        int    totalWickets, totalRunsConc, totalCatches, totalStumpings;
        double totalOvers, strikeRate, battingAvg, economy, bowlAvg, bowlSR, perfScore, rating;
    }
}