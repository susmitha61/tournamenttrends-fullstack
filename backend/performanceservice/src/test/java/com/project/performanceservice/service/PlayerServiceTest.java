package com.project.performanceservice.service;

import com.project.performanceservice.model.Player;
import com.project.performanceservice.repository.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock private PlayerRepository playerRepo;
    @Mock private RestTemplate restTemplate;

    @InjectMocks
    private PlayerService playerService;

    private Player playerA1;   
    private Player playerA2;  
    private Player playerB;   

    @BeforeEach
    void setUp() {
        playerA1 = buildPlayer("001", "Virat Kohli", "RCB", "IPL 2019",
                14, 464, 40, 8, 350, 14, 0, 3, 2, "113", 110.0, 34.5, 0.0, 0.0, 0);
        playerA1.setPlayerUuid("uuid-virat");

        playerA2 = buildPlayer("002", "Virat Kohli", "RCB", "IPL 2020",
                13, 466, 44, 6, 360, 13, 0, 3, 1, "90*", 109.0, 40.0, 0.0, 0.0, 0);
        playerA2.setPlayerUuid("uuid-virat");

        playerB = buildPlayer("003", "Jasprit Bumrah", "MI", "IPL 2019",
                16, 5, 0, 0, 10, 1, 0, 0, 0, "3", 50.0, 5.0, 6.2, 7.5, 27);
        playerB.setPlayerUuid("uuid-bumrah");
        playerB.setOversBowled(60.0);
        playerB.setRunsConceded(372);
    }

    @Test
    @DisplayName("getByPlayerId: returns player when found")
    void getByPlayerId_found() {
        when(playerRepo.findById("001")).thenReturn(Optional.of(playerA1));

        Optional<Player> result = playerService.getByPlayerId("001");

        assertTrue(result.isPresent());
        assertEquals("Virat Kohli", result.get().getPlayer());
    }

    @Test
    @DisplayName("getByPlayerId: returns empty when not found")
    void getByPlayerId_notFound() {
        when(playerRepo.findById("999")).thenReturn(Optional.empty());

        assertTrue(playerService.getByPlayerId("999").isEmpty());
    }


    @Test
    @DisplayName("getGroupedByPlayerUuid: returns grouped map with seasons and careerStats")
    void getGroupedByPlayerUuid_found() {
        when(playerRepo.findByPlayerUuid("uuid-virat"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-virat");

        assertNotNull(result);
        assertEquals("uuid-virat",  result.get("playerUuid"));
        assertEquals("Virat Kohli", result.get("playerName"));
        assertEquals(2,             result.get("totalRecords"));
        assertTrue(result.containsKey("seasons"));
        assertTrue(result.containsKey("careerStats"));

        @SuppressWarnings("unchecked")
        List<?> seasons = (List<?>) result.get("seasons");
        assertEquals(2, seasons.size());
    }

    @Test
    @DisplayName("getGroupedByPlayerUuid: returns null when not found")
    void getGroupedByPlayerUuid_notFound() {
        when(playerRepo.findByPlayerUuid("unknown")).thenReturn(Collections.emptyList());

        assertNull(playerService.getGroupedByPlayerUuid("unknown"));
    }

    @Test
    @DisplayName("getGroupedByPlayerUuid: careerStats aggregates ALL records (not just first)")
    void getGroupedByPlayerUuid_aggregatesAllRecords() {
        when(playerRepo.findByPlayerUuid("uuid-virat"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-virat");

        @SuppressWarnings("unchecked")
        Map<String, Object> cs = (Map<String, Object>) result.get("careerStats");

        assertEquals(930, cs.get("totalRuns"));
        assertEquals(27,  cs.get("totalMatches"));
        assertEquals("113", cs.get("overallHighestScore"));
    }

    @Test
    @DisplayName("getGroupedByPlayerUuid: careerStats contains all expected keys")
    void getGroupedByPlayerUuid_careerStatsKeys() {
        when(playerRepo.findByPlayerUuid("uuid-virat")).thenReturn(List.of(playerA1));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-virat");

        @SuppressWarnings("unchecked")
        Map<String, Object> cs = (Map<String, Object>) result.get("careerStats");

        assertAll("careerStats keys present",
                () -> assertTrue(cs.containsKey("totalMatches")),
                () -> assertTrue(cs.containsKey("totalRuns")),
                () -> assertTrue(cs.containsKey("totalFours")),
                () -> assertTrue(cs.containsKey("totalSixes")),
                () -> assertTrue(cs.containsKey("totalWickets")),
                () -> assertTrue(cs.containsKey("aggregatedBattingAverage")),
                () -> assertTrue(cs.containsKey("aggregatedStrikeRate")),
                () -> assertTrue(cs.containsKey("aggregatedEconomyRate")),
                () -> assertTrue(cs.containsKey("overallHighestScore")),
                () -> assertTrue(cs.containsKey("performanceScore")),
                () -> assertTrue(cs.containsKey("rating"))
        );
    }

    @Test
    @DisplayName("getGroupedByPlayerUuid: seasons contain expected fields")
    void getGroupedByPlayerUuid_seasonsFields() {
        when(playerRepo.findByPlayerUuid("uuid-virat"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-virat");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> seasons = (List<Map<String, Object>>) result.get("seasons");

        for (Map<String, Object> s : seasons) {
            assertNotNull(s.get("team"));
            assertNotNull(s.get("tournament"));
            assertNotNull(s.get("matches"));
            assertNotNull(s.get("runs"));
        }
    }


    @Test
    @DisplayName("getGroupedByPlayerName: returns grouped map with playerUuid")
    void getGroupedByPlayerName_found() {
        when(playerRepo.findByPlayerIgnoreCase("Virat Kohli"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        Map<String, Object> result = playerService.getGroupedByPlayerName("Virat Kohli");

        assertNotNull(result);
        assertEquals("uuid-virat",  result.get("playerUuid"));
        assertEquals("Virat Kohli", result.get("playerName"));
        assertNotNull(result.get("careerStats"));
    }

    @Test
    @DisplayName("getGroupedByPlayerName: aggregates match getGroupedByPlayerUuid for same records")
    void getGroupedByPlayerName_sameAggregatesAsUuid() {
        List<Player> records = Arrays.asList(playerA1, playerA2);
        when(playerRepo.findByPlayerIgnoreCase("Virat Kohli")).thenReturn(records);
        when(playerRepo.findByPlayerUuid("uuid-virat")).thenReturn(records);

        @SuppressWarnings("unchecked")
        Map<String, Object> byName = (Map<String, Object>)
                ((Map<String, Object>) playerService.getGroupedByPlayerName("Virat Kohli")).get("careerStats");
        @SuppressWarnings("unchecked")
        Map<String, Object> byUuid = (Map<String, Object>)
                ((Map<String, Object>) playerService.getGroupedByPlayerUuid("uuid-virat")).get("careerStats");

        assertEquals(byName.get("totalRuns"),    byUuid.get("totalRuns"));
        assertEquals(byName.get("totalWickets"), byUuid.get("totalWickets"));
        assertEquals(byName.get("rating"),       byUuid.get("rating"));
    }

    @Test
    @DisplayName("getGroupedByPlayerName: returns null for unknown player")
    void getGroupedByPlayerName_notFound() {
        when(playerRepo.findByPlayerIgnoreCase("Nobody")).thenReturn(Collections.emptyList());

        assertNull(playerService.getGroupedByPlayerName("Nobody"));
    }

    @Test
    @DisplayName("getGroupedByPlayerName: trims whitespace before querying repo")
    void getGroupedByPlayerName_trimsInput() {
        when(playerRepo.findByPlayerIgnoreCase("Virat Kohli")).thenReturn(List.of(playerA1));

        assertNotNull(playerService.getGroupedByPlayerName("  Virat Kohli  "));

        verify(playerRepo).findByPlayerIgnoreCase("Virat Kohli");
    }

    @Test
    @DisplayName("getAllPlayers: returns all records")
    void getAllPlayers_returnsList() {
        when(playerRepo.findAll()).thenReturn(Arrays.asList(playerA1, playerA2, playerB));

        assertEquals(3, playerService.getAllPlayers().size());
    }

    @Test
    @DisplayName("getAllPlayers: returns empty list when no data")
    void getAllPlayers_empty() {
        when(playerRepo.findAll()).thenReturn(Collections.emptyList());

        assertTrue(playerService.getAllPlayers().isEmpty());
    }

    @Test
    @DisplayName("filter by team: returns matching records")
    void filter_byTeam() {
        when(playerRepo.findByTeamIgnoreCase("MI")).thenReturn(List.of(playerB));

        List<Player> result = playerService.filter("team", "MI");

        assertEquals(1, result.size());
        assertEquals("Jasprit Bumrah", result.get(0).getPlayer());
    }

    @Test
    @DisplayName("filter by player: returns matching records")
    void filter_byPlayer() {
        when(playerRepo.findByPlayerIgnoreCase("Virat Kohli"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        assertEquals(2, playerService.filter("player", "Virat Kohli").size());
    }

    @Test
    @DisplayName("filter by tournament: returns matching records")
    void filter_byTournament() {
        when(playerRepo.findByTournamentIgnoreCase("IPL 2019"))
                .thenReturn(Arrays.asList(playerA1, playerB));

        assertEquals(2, playerService.filter("tournament", "IPL 2019").size());
    }

    @Test
    @DisplayName("filter: returns empty list for unknown property — no repo call")
    void filter_unknownProperty() {
        assertTrue(playerService.filter("unknown", "val").isEmpty());
        verifyNoInteractions(playerRepo);
    }

    @Test
    @DisplayName("search: returns matches on partial name")
    void search_found() {
        when(playerRepo.findByPlayerContainingIgnoreCase("kohli"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        assertEquals(2, playerService.search("kohli").size());
    }

    @Test
    @DisplayName("search: returns empty and skips repo for blank query")
    void search_blankQuery() {
        assertTrue(playerService.search("   ").isEmpty());
        verifyNoInteractions(playerRepo);
    }

    @Test
    @DisplayName("search: returns empty and skips repo for null query")
    void search_nullQuery() {
        assertTrue(playerService.search(null).isEmpty());
        verifyNoInteractions(playerRepo);
    }

    @Test
    @DisplayName("syncAll: returns failed status when API returns null")
    void syncAll_apiReturnsNull() {
        when(restTemplate.getForObject(anyString(), any(Class.class))).thenReturn(null);

        Map<String, Object> result = playerService.syncAll();

        assertEquals("failed", result.get("status"));
        assertTrue(result.get("reason").toString().contains("Cannot reach"));
        verify(playerRepo, never()).findAll();
    }

    @Test
    @DisplayName("syncAll: returns failed status when API throws exception")
    void syncAll_apiThrows() {
        when(restTemplate.getForObject(anyString(), any(Class.class)))
                .thenThrow(new RuntimeException("connection refused"));

        Map<String, Object> result = playerService.syncAll();

        assertEquals("failed", result.get("status"));
    }

    @Test
    @DisplayName("syncAll: success — saves records and calls findAll once for grouping")
    void syncAll_success() {
        com.project.performanceservice.dto.IplDataDTO dto =
                new com.project.performanceservice.dto.IplDataDTO();
        dto.setId("001");
        dto.setPlayer("Virat Kohli");
        dto.setTeam("RCB");
        dto.setTournament("IPL 2019");
        dto.setMatches(14);
        dto.setRuns(464);

        when(restTemplate.getForObject(anyString(), any(Class.class)))
                .thenReturn(new com.project.performanceservice.dto.IplDataDTO[]{dto});

        when(playerRepo.findById("001")).thenReturn(Optional.of(playerA1));
        when(playerRepo.findAll()).thenReturn(List.of(playerA1));
        when(playerRepo.save(any(Player.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Object> result = playerService.syncAll();

        assertEquals("success", result.get("status"));
        assertEquals(1, result.get("totalRawRecords"));
        assertEquals(1, result.get("totalUniquePlayers"));
        verify(playerRepo, atLeastOnce()).save(any(Player.class));
    }

    @Test
    @DisplayName("careerStats: strikeRate computed from total runs / total balls (not averaged)")
    void careerStats_strikeRateFromTotals() {
        when(playerRepo.findByPlayerUuid("uuid-virat"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-virat");

        @SuppressWarnings("unchecked")
        Map<String, Object> cs = (Map<String, Object>) result.get("careerStats");

        double expectedSR = Math.round((930.0 / 710.0 * 100) * 100.0) / 100.0;
        assertEquals(expectedSR, (Double) cs.get("aggregatedStrikeRate"), 0.01);
    }

    @Test
    @DisplayName("careerStats: battingAvg = totalRuns / (innings - notOuts)")
    void careerStats_battingAvgFromDismissals() {
        when(playerRepo.findByPlayerUuid("uuid-virat"))
                .thenReturn(Arrays.asList(playerA1, playerA2));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-virat");

        @SuppressWarnings("unchecked")
        Map<String, Object> cs = (Map<String, Object>) result.get("careerStats");

        double expectedAvg = Math.round((930.0 / 27.0) * 100.0) / 100.0;
        assertEquals(expectedAvg, (Double) cs.get("aggregatedBattingAverage"), 0.01);
    }

    @Test
    @DisplayName("careerStats: economy = totalRunsConceded / totalOvers")
    void careerStats_economyFromTotals() {
        when(playerRepo.findByPlayerUuid("uuid-bumrah")).thenReturn(List.of(playerB));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-bumrah");

        @SuppressWarnings("unchecked")
        Map<String, Object> cs = (Map<String, Object>) result.get("careerStats");

        double expectedEco = Math.round((372.0 / 60.0) * 100.0) / 100.0;
        assertEquals(expectedEco, (Double) cs.get("aggregatedEconomyRate"), 0.01);
    }

    @Test
    @DisplayName("careerStats: allTeams is comma-joined distinct teams across seasons")
    void careerStats_allTeamsJoined() {
        Player extra = buildPlayer("004", "Virat Kohli", "DC", "IPL 2021",
                10, 300, 20, 5, 240, 10, 0, 2, 1, "75", 125.0, 33.0, 0.0, 0.0, 0);
        extra.setPlayerUuid("uuid-virat");

        when(playerRepo.findByPlayerUuid("uuid-virat"))
                .thenReturn(Arrays.asList(playerA1, extra));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-virat");

        String allTeams = (String) result.get("allTeams");
        assertTrue(allTeams.contains("RCB"));
        assertTrue(allTeams.contains("DC"));
    }

    @Test
    @DisplayName("careerStats: rating capped at 5.0")
    void careerStats_ratingCappedAt5() {
        Player legend = buildPlayer("999", "Legend", "MI", "IPL 2023",
                50, 5000, 500, 200, 3000, 50, 5, 40, 20, "200*", 166.0, 120.0, 0.0, 0.0, 0);
        legend.setPlayerUuid("uuid-legend");

        when(playerRepo.findByPlayerUuid("uuid-legend")).thenReturn(List.of(legend));

        Map<String, Object> result = playerService.getGroupedByPlayerUuid("uuid-legend");

        @SuppressWarnings("unchecked")
        Map<String, Object> cs = (Map<String, Object>) result.get("careerStats");

        assertTrue((Double) cs.get("rating") <= 5.0);
    }


    private Player buildPlayer(String id, String name, String team, String tournament,
                               int matches, int runs, int fours, int sixes,
                               int balls, int innings, int notOut, int fifties, int centuries,
                               String hs, double sr, double avg,
                               double economy, double bowlAvg, int wickets) {
        Player p = new Player();
        p.setPlayerId(id);
        p.setPlayer(name);
        p.setTeam(team);
        p.setTournament(tournament);
        p.setMatches(matches);
        p.setRuns(runs);
        p.setFours(fours);
        p.setSix(sixes);
        p.setBallsFaced(balls);
        p.setBattingInnings(innings);
        p.setNotOut(notOut);
        p.setFifties(fifties);
        p.setCentury(centuries);
        p.setHighestScore(hs);
        p.setStrikeRate(sr);
        p.setBattingAverage(avg);
        p.setBowlingEconomyRate(economy);
        p.setBowlingAverage(bowlAvg);
        p.setWicketsTaken(wickets);
        p.setCatchesTaken(2);
        p.setStumpingsMade(0);
        return p;
    }
}