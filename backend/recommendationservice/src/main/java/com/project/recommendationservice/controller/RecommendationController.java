package com.project.recommendationservice.controller;

import com.project.recommendationservice.model.Recommendation;
import com.project.recommendationservice.service.RecommendationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/recommend")
public class RecommendationController {

    @Autowired
    private RecommendationService service;

    @PostMapping("/add")
    public ResponseEntity<?> addRecommendation(
            @RequestBody Recommendation recommendation,
            @RequestHeader("X-User-Name") String username,
            @RequestHeader("X-User-Id")   String userId) {
        try {
            Recommendation saved = service.addRecommendation(
                    recommendation, username, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "Recommendation created successfully",
                    "data", saved,
                    "timestamp", Instant.now().toString()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", 400,
                    "error", e.getMessage(),
                    "timestamp", Instant.now().toString()
            ));
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateRecommendation(
            @PathVariable String id,
            @RequestBody Recommendation recommendation,
            @RequestHeader("X-User-Name") String username,
            @RequestHeader("X-User-Id")   String userId) {
        try {
            Recommendation updated = service.updateRecommendation(
                    id, recommendation, username, userId);
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Recommendation updated successfully",
                    "data", updated,
                    "timestamp", Instant.now().toString()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", e.getMessage(),
                    "timestamp", Instant.now().toString()
            ));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllRecommendations() {
        List<Recommendation> list = service.getAll();
        if (list.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Map.of(
                    "status", 204,
                    "message", "No recommendations found",
                    "timestamp", Instant.now().toString()
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", "Recommendations fetched successfully",
                "count", list.size(),
                "data", list,
                "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getByUserId(@PathVariable String userId) {
        List<Recommendation> list = service.getByUserId(userId);
        if (list.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "No recommendations found for user: " + userId,
                    "timestamp", Instant.now().toString()
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", "User recommendations fetched successfully",
                "count", list.size(),
                "data", list,
                "timestamp", Instant.now().toString()
        ));
    }

    // ✅ endpoint path kept the same for URL compatibility,
    //    but now delegates to getByPlayerUuid internally
    @GetMapping("/player/{playerUuid}")
    public ResponseEntity<?> getByPlayerUuid(@PathVariable String playerUuid) {
        List<Recommendation> list = service.getByPlayerUuid(playerUuid);
        if (list.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "No recommendations found for player uuid: " + playerUuid,
                    "timestamp", Instant.now().toString()
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", "Recommendations fetched successfully",
                "count", list.size(),
                "data", list,
                "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/recommendedid/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        Optional<Recommendation> rec = service.getById(id);
        if (rec.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "Recommendation not found with id: " + id,
                    "timestamp", Instant.now().toString()
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", "Recommendation fetched successfully",
                "data", rec.get(),
                "timestamp", Instant.now().toString()
        ));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteRecommendation(@PathVariable String id) {
        try {
            service.delete(id);
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Recommendation deleted successfully",
                    "timestamp", Instant.now().toString()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", e.getMessage(),
                    "timestamp", Instant.now().toString()
            ));
        }
    }
}