package com.project.recommendationservice.service;

import com.project.recommendationservice.model.Recommendation;
import com.project.recommendationservice.repository.RecommendationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RecommendationServiceTest {

    @Mock private RecommendationRepository repository;
    @Mock private RestTemplate restTemplate;

    @InjectMocks
    private RecommendationService service;

    private Recommendation savedRec;
    private Map<String, Object> perfApiResponse;

    private static final String USER_URL = "http://userprofile-service:8082/api/users/viewProfile/";
    private static final String PERF_URL = "http://performance-service:8085/api/performance/getPlayerByUuid/";

    @BeforeEach
    void setUp() {
        savedRec = new Recommendation();
        savedRec.setRecommendationId("rec-1");
        savedRec.setUserId("u1");
        savedRec.setUsername("alice");
        savedRec.setPlayerUuid("uuid-virat");
        savedRec.setPlayerName("Virat Kohli");
        savedRec.setTeams("RCB");
        savedRec.setTournaments("IPL 2019");
        savedRec.setTotalMatches(14);
        savedRec.setTotalRuns(464);
        savedRec.setPerformanceScore(700.0);
        savedRec.setRating(4.0);
        savedRec.setRecommendationScore(700.0);
        savedRec.setComments("Great batter");
        savedRec.setAddedDate(LocalDateTime.now());

        Map<String, Object> careerStats = new LinkedHashMap<>();
        careerStats.put("totalMatches",                14);
        careerStats.put("totalRuns",                   464);
        careerStats.put("totalFours",                  40);
        careerStats.put("totalSixes",                  8);
        careerStats.put("totalBallsFaced",             350);
        careerStats.put("totalBattingInnings",         14);
        careerStats.put("totalNotOut",                 0);
        careerStats.put("totalFifties",                3);
        careerStats.put("totalCenturies",              2);
        careerStats.put("overallHighestScore",         "113");
        careerStats.put("aggregatedStrikeRate",        110.0);
        careerStats.put("aggregatedBattingAverage",    34.5);
        careerStats.put("totalWickets",                0);
        careerStats.put("totalOversBowled",            0.0);
        careerStats.put("totalRunsConceded",           0);
        careerStats.put("aggregatedEconomyRate",       0.0);
        careerStats.put("aggregatedBowlingAverage",    0.0);
        careerStats.put("aggregatedBowlingStrikeRate", 0.0);
        careerStats.put("totalCatches",                2);
        careerStats.put("totalStumpings",              0);
        careerStats.put("performanceScore",            700.0);
        careerStats.put("rating",                      4.0);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("playerUuid",     "uuid-virat");
        data.put("playerName",     "Virat Kohli");
        data.put("allTeams",       "RCB");
        data.put("allTournaments", "IPL 2019");
        data.put("totalRecords",   1);
        data.put("seasons",        List.of());
        data.put("careerStats",    careerStats);

        perfApiResponse = new LinkedHashMap<>();
        perfApiResponse.put("status", 200);
        perfApiResponse.put("data",   data);
    }

    @Test
    @DisplayName("addRecommendation: success — saves with player data from Performance Service")
    void addRecommendation_success() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");
        input.setComments("Great batter");

        stubUserExists("alice");
        when(repository.existsByUserIdAndPlayerUuid("u1", "uuid-virat")).thenReturn(false);
        stubPerfApi("uuid-virat", perfApiResponse);
        when(repository.save(any(Recommendation.class))).thenReturn(savedRec);

        Recommendation result = service.addRecommendation(input, "alice", "u1");

        assertNotNull(result);
        assertEquals("rec-1", result.getRecommendationId());
        verify(repository).save(any(Recommendation.class));
    }

    @Test
    @DisplayName("addRecommendation: saved rec has correct userId, username and comment")
    void addRecommendation_userContextAndComment() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");
        input.setComments("Consistent performer");

        stubUserExists("alice");
        when(repository.existsByUserIdAndPlayerUuid("u1", "uuid-virat")).thenReturn(false);
        stubPerfApi("uuid-virat", perfApiResponse);
        when(repository.save(any(Recommendation.class))).thenAnswer(inv -> inv.getArgument(0));

        Recommendation result = service.addRecommendation(input, "alice", "u1");

        assertEquals("alice", result.getUsername());
        assertEquals("u1",    result.getUserId());
        assertEquals("Consistent performer", result.getComments());
    }

    @Test
    @DisplayName("addRecommendation: recommendationScore is set from performanceScore")
    void addRecommendation_recScoreFromPerfScore() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");
        input.setComments("x");

        stubUserExists("alice");
        when(repository.existsByUserIdAndPlayerUuid("u1", "uuid-virat")).thenReturn(false);
        stubPerfApi("uuid-virat", perfApiResponse);
        when(repository.save(any(Recommendation.class))).thenAnswer(inv -> inv.getArgument(0));

        Recommendation result = service.addRecommendation(input, "alice", "u1");

        assertEquals(700.0, result.getRecommendationScore());
        assertEquals(700.0, result.getPerformanceScore());
    }

    @Test
    @DisplayName("addRecommendation: player stats mapped correctly from Performance Service")
    void addRecommendation_playerStatsMapped() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");
        input.setComments("x");

        stubUserExists("alice");
        when(repository.existsByUserIdAndPlayerUuid("u1", "uuid-virat")).thenReturn(false);
        stubPerfApi("uuid-virat", perfApiResponse);
        when(repository.save(any(Recommendation.class))).thenAnswer(inv -> inv.getArgument(0));

        Recommendation result = service.addRecommendation(input, "alice", "u1");

        assertEquals("Virat Kohli", result.getPlayerName());
        assertEquals("uuid-virat",  result.getPlayerUuid());
        assertEquals("RCB",         result.getTeams());
        assertEquals(464,           result.getTotalRuns());
        assertEquals(4.0,           result.getRating());
    }

    @Test
    @DisplayName("addRecommendation: throws when user service throws")
    void addRecommendation_userNotFound() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");

        when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                .thenThrow(new RuntimeException("404 Not Found"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.addRecommendation(input, "ghost", "u99"));

        assertTrue(ex.getMessage().startsWith("User not found"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("addRecommendation: throws when user service returns non-2xx")
    void addRecommendation_userServiceNon2xx() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");

        when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                .thenReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.addRecommendation(input, "alice", "u1"));

        assertTrue(ex.getMessage().contains("User not found"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("addRecommendation: throws when player already in picks")
    void addRecommendation_duplicate() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");

        stubUserExists("alice");
        when(repository.existsByUserIdAndPlayerUuid("u1", "uuid-virat")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.addRecommendation(input, "alice", "u1"));

        assertTrue(ex.getMessage().contains("already in recommendations")
                || ex.getMessage().contains("Player already"),
                "Expected duplicate message but got: " + ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("addRecommendation: throws when Performance Service returns null data body")
    void addRecommendation_playerNotFound_nullData() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-unknown");

        stubUserExists("alice");
        when(repository.existsByUserIdAndPlayerUuid("u1", "uuid-unknown")).thenReturn(false);

        Map<String, Object> noDataResponse = Map.of("status", 404);
        stubPerfApi("uuid-unknown", noDataResponse);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.addRecommendation(input, "alice", "u1"));

        assertNotNull(ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("addRecommendation: throws when Performance Service throws exception")
    void addRecommendation_perfServiceThrows() {
        Recommendation input = new Recommendation();
        input.setPlayerUuid("uuid-virat");

        stubUserExists("alice");
        when(repository.existsByUserIdAndPlayerUuid("u1", "uuid-virat")).thenReturn(false);

        // Throw on any exchange call — URL-agnostic
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET),
                isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("connection refused"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.addRecommendation(input, "alice", "u1"));

        // Service wraps it: "Failed to fetch player from Performance Service: connection refused"
        assertTrue(ex.getMessage().contains("connection refused")
                || ex.getMessage().contains("Failed to fetch"),
                "Expected fetch error but got: " + ex.getMessage());
    }

    @Test
    @DisplayName("updateRecommendation: updates comment — no Performance Service call")
    void updateRecommendation_commentOnly() {
        Recommendation updates = new Recommendation();
        updates.setComments("Updated comment");

        when(repository.findById("rec-1")).thenReturn(Optional.of(savedRec));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Recommendation result = service.updateRecommendation("rec-1", updates, "alice", "u1");

        assertEquals("Updated comment", result.getComments());
        verify(restTemplate, never()).exchange(anyString(), any(), any(),
                any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("updateRecommendation: updates username and userId when provided")
    void updateRecommendation_updatesUserContext() {
        Recommendation updates = new Recommendation();
        updates.setComments("new comment");

        when(repository.findById("rec-1")).thenReturn(Optional.of(savedRec));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Recommendation result = service.updateRecommendation("rec-1", updates, "bob", "u2");

        assertEquals("bob", result.getUsername());
        assertEquals("u2",  result.getUserId());
    }

    @Test
    @DisplayName("updateRecommendation: re-fetches player stats when playerUuid changes")
    void updateRecommendation_playerUuidChange_refetchesStats() {
        Recommendation updates = new Recommendation();
        updates.setPlayerUuid("uuid-bumrah");

        when(repository.findById("rec-1")).thenReturn(Optional.of(savedRec));
        stubPerfApi("uuid-bumrah", perfApiResponse);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateRecommendation("rec-1", updates, "alice", "u1");
        verify(restTemplate).exchange(
                contains("uuid-bumrah"),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("updateRecommendation: does NOT re-fetch if playerUuid is same")
    void updateRecommendation_sameUuid_noRefetch() {
        Recommendation updates = new Recommendation();
        updates.setPlayerUuid("uuid-virat"); // same as savedRec
        updates.setComments("minor update");

        when(repository.findById("rec-1")).thenReturn(Optional.of(savedRec));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateRecommendation("rec-1", updates, "alice", "u1");

        verify(restTemplate, never()).exchange(anyString(), any(), any(),
                any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("updateRecommendation: throws when recommendation id not found")
    void updateRecommendation_notFound() {
        when(repository.findById("bad-id")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.updateRecommendation("bad-id", new Recommendation(), "alice", "u1"));

        assertTrue(ex.getMessage().contains("Recommendation not found"));
        verify(repository, never()).save(any());
    }


    @Test
    @DisplayName("getAll: sorted descending by recommendationScore")
    void getAll_sortedDescending() {
        when(repository.findAll()).thenReturn(Arrays.asList(
                recWithScore(500.0), recWithScore(900.0), recWithScore(700.0)));

        List<Recommendation> result = service.getAll();

        assertEquals(900.0, result.get(0).getRecommendationScore());
        assertEquals(700.0, result.get(1).getRecommendationScore());
        assertEquals(500.0, result.get(2).getRecommendationScore());
    }

    @Test
    @DisplayName("getAll: null scores go to end (nullsLast)")
    void getAll_nullScoreLast() {
        when(repository.findAll()).thenReturn(Arrays.asList(
                recWithScore(null), recWithScore(600.0)));

        List<Recommendation> result = service.getAll();

        assertEquals(600.0, result.get(0).getRecommendationScore());
        assertNull(result.get(1).getRecommendationScore());
    }

    @Test
    @DisplayName("getAll: returns empty list when none exist")
    void getAll_empty() {
        when(repository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(service.getAll().isEmpty());
    }

    @Test
    @DisplayName("getByUserId: returns sorted picks for user")
    void getByUserId_found() {
        when(repository.findByUserId("u1")).thenReturn(List.of(savedRec));

        List<Recommendation> result = service.getByUserId("u1");

        assertEquals(1, result.size());
        assertEquals("rec-1", result.get(0).getRecommendationId());
    }

    @Test
    @DisplayName("getByUserId: sorted descending")
    void getByUserId_sorted() {
        when(repository.findByUserId("u1")).thenReturn(Arrays.asList(
                recWithScore(300.0), recWithScore(800.0)));

        List<Recommendation> result = service.getByUserId("u1");

        assertEquals(800.0, result.get(0).getRecommendationScore());
        assertEquals(300.0, result.get(1).getRecommendationScore());
    }

    @Test
    @DisplayName("getByUserId: returns empty list when user has no picks")
    void getByUserId_empty() {
        when(repository.findByUserId("u99")).thenReturn(Collections.emptyList());
        assertTrue(service.getByUserId("u99").isEmpty());
    }

    @Test
    @DisplayName("getByPlayerUuid: returns sorted picks for player")
    void getByPlayerUuid_found() {
        when(repository.findByPlayerUuid("uuid-virat")).thenReturn(List.of(savedRec));
        assertEquals(1, service.getByPlayerUuid("uuid-virat").size());
    }

    @Test
    @DisplayName("getByPlayerUuid: returns empty list when no picks for player")
    void getByPlayerUuid_empty() {
        when(repository.findByPlayerUuid("uuid-nobody")).thenReturn(Collections.emptyList());
        assertTrue(service.getByPlayerUuid("uuid-nobody").isEmpty());
    }


    @Test
    @DisplayName("getById: returns recommendation when found")
    void getById_found() {
        when(repository.findById("rec-1")).thenReturn(Optional.of(savedRec));

        Optional<Recommendation> result = service.getById("rec-1");

        assertTrue(result.isPresent());
        assertEquals("rec-1", result.get().getRecommendationId());
    }

    @Test
    @DisplayName("getById: returns empty when not found")
    void getById_notFound() {
        when(repository.findById("bad")).thenReturn(Optional.empty());
        assertTrue(service.getById("bad").isEmpty());
    }

    @Test
    @DisplayName("delete: removes when recommendation exists")
    void delete_success() {
        when(repository.existsById("rec-1")).thenReturn(true);
        service.delete("rec-1");
        verify(repository).deleteById("rec-1");
    }

    @Test
    @DisplayName("delete: throws and skips deleteById when not found")
    void delete_notFound() {
        when(repository.existsById("bad")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.delete("bad"));

        assertTrue(ex.getMessage().contains("Recommendation not found"));
        verify(repository, never()).deleteById(any());
    }

    private void stubUserExists(String username) {
        when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                .thenReturn(ResponseEntity.ok("user-data"));
    }

    @SuppressWarnings("unchecked")
    private void stubPerfApi(String uuid, Map<String, Object> body) {
        when(restTemplate.exchange(
                contains(uuid),          // ← contains() not eq() — URL-agnostic
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(body, HttpStatus.OK));
    }

    private Recommendation recWithScore(Double score) {
        Recommendation r = new Recommendation();
        r.setRecommendationScore(score);
        return r;
    }
}