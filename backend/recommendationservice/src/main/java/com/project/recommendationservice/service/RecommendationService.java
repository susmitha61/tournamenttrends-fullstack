package com.project.recommendationservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.recommendationservice.dto.PlayerResponse;
import com.project.recommendationservice.model.Recommendation;
import com.project.recommendationservice.repository.RecommendationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class RecommendationService {

    @Autowired private RecommendationRepository repository;
    @Autowired private RestTemplate restTemplate;

    private static final String USER_SERVICE_URL =
    	    System.getenv().getOrDefault("USER_SERVICE_URL",
    	    "http://localhost:8082/api/users/viewProfile/");

    	private static final String PERFORMANCE_SERVICE_URL =
    	    System.getenv().getOrDefault("PERFORMANCE_SERVICE_URL",
    	    "http://localhost:8085/api/performance/getPlayerByUuid/");

    public Recommendation addRecommendation(Recommendation req, String username, String userId) {
        verifyUserExists(username);

        if (repository.existsByUserIdAndPlayerUuid(userId, req.getPlayerUuid()))
            throw new RuntimeException("Player already in recommendations for this user");

        PlayerResponse player = fetchPlayer(req.getPlayerUuid());

        Recommendation rec = new Recommendation();
        rec.setRecommendationId(UUID.randomUUID().toString());
        rec.setUserId(userId);
        rec.setUsername(username);
        rec.setComments(req.getComments());
        rec.setAddedDate(LocalDateTime.now());
        mapPlayerToRecommendation(rec, player);

        return repository.save(rec);
    }

    public Recommendation updateRecommendation(String id, Recommendation updates,
                                               String username, String userId) {
        Recommendation rec = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recommendation not found with id: " + id));

        if (username != null && !username.isBlank()) rec.setUsername(username);
        if (userId   != null && !userId.isBlank())   rec.setUserId(userId);
        if (updates.getComments() != null)            rec.setComments(updates.getComments());
        if (updates.getPlayerUuid() != null && !updates.getPlayerUuid().equals(rec.getPlayerUuid()))
            mapPlayerToRecommendation(rec, fetchPlayer(updates.getPlayerUuid()));

        return repository.save(rec);
    }

    public List<Recommendation> getAll() {
        return sortedByScore(repository.findAll());
    }

    public List<Recommendation> getByUserId(String userId) {
        return sortedByScore(repository.findByUserId(userId));
    }

    public List<Recommendation> getByPlayerUuid(String playerUuid) {
        return sortedByScore(repository.findByPlayerUuid(playerUuid));
    }

    public Optional<Recommendation> getById(String id) {
        return repository.findById(id);
    }

    public void delete(String id) {
        if (!repository.existsById(id))
            throw new RuntimeException("Recommendation not found with id: " + id);
        repository.deleteById(id);
    }
    private List<Recommendation> sortedByScore(List<Recommendation> list) {
        return list.stream()
                .sorted(Comparator.comparing(
                        Recommendation::getRecommendationScore,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private void verifyUserExists(String username) {
        try {
            ResponseEntity<Object> resp = restTemplate.getForEntity(
                    USER_SERVICE_URL + username, Object.class);
            if (!resp.getStatusCode().is2xxSuccessful())
                throw new RuntimeException("User not found");
        } catch (Exception e) {
            throw new RuntimeException("User not found: " + e.getMessage());
        }
    }

    private PlayerResponse fetchPlayer(String playerUuid) {
        try {
            ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                    PERFORMANCE_SERVICE_URL + playerUuid,
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<>() {});

            if (resp.getBody() == null) return null;

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) resp.getBody().get("data");
            if (data == null) return null;
            
            Map<String, Object> flat = new LinkedHashMap<>(data);
            @SuppressWarnings("unchecked")
            Map<String, Object> careerStats = (Map<String, Object>) data.get("careerStats");
            if (careerStats != null) flat.putAll(careerStats);
            flat.remove("seasons");
            flat.remove("careerStats");

            PlayerResponse player = new ObjectMapper().convertValue(flat, PlayerResponse.class);
            if (player == null)
                throw new RuntimeException("Player not found with uuid: " + playerUuid);
            return player;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch player from Performance Service: "
                    + e.getMessage());
        }
    }

    private void mapPlayerToRecommendation(Recommendation rec, PlayerResponse p) {
        rec.setPlayerUuid(p.getPlayerUuid());
        rec.setPlayerName(p.getPlayerName());
        rec.setTeams(p.getAllTeams());
        rec.setTournaments(p.getAllTournaments());
        rec.setTotalMatches(p.getTotalMatches());
        rec.setTotalRuns(p.getTotalRuns());
        rec.setTotalFours(p.getTotalFours());
        rec.setTotalSixes(p.getTotalSixes());
        rec.setTotalFifties(p.getTotalFifties());
        rec.setTotalCenturies(p.getTotalCenturies());
        rec.setHighestScore(p.getOverallHighestScore());
        rec.setBattingAverage(p.getAggregatedBattingAverage());
        rec.setAggregatedStrikeRate(p.getAggregatedStrikeRate());
        rec.setTotalWickets(p.getTotalWickets());
        rec.setTotalOversBowled(p.getTotalOversBowled());
        rec.setTotalRunsConceded(p.getTotalRunsConceded());
        rec.setEconomyRate(p.getAggregatedEconomyRate());
        rec.setBowlingAverage(p.getAggregatedBowlingAverage());
        rec.setBowlingStrikeRate(p.getAggregatedBowlingStrikeRate());
        rec.setTotalCatches(p.getTotalCatches());
        rec.setTotalStumpings(p.getTotalStumpings());
        rec.setPerformanceScore(p.getPerformanceScore());
        rec.setRating(p.getRating());
        rec.setRecommendationScore(p.getPerformanceScore() != null ? p.getPerformanceScore() : 0.0);
    }
}