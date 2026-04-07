package com.project.recommendationservice.repository;

import com.project.recommendationservice.model.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, String> {
    List<Recommendation> findByUserId(String userId);
    List<Recommendation> findByPlayerUuid(String playerUuid);
    boolean existsByUserIdAndPlayerUuid(String userId, String playerUuid);
    List<Recommendation> findByUserIdAndPlayerUuid(String userId, String playerUuid);
}