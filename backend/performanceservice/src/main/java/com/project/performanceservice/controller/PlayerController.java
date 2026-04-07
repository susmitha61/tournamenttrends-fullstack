package com.project.performanceservice.controller;

import com.project.performanceservice.model.Player;
import com.project.performanceservice.service.PlayerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/performance")
public class PlayerController {

    @Autowired
    private PlayerService service;

    @PostMapping("/sync")
    public ResponseEntity<?> syncAll() {
        Map<String, Object> result = service.syncAll();
        int status = "success".equals(result.get("status")) ? 200 : 500;
        return ResponseEntity.status(status).body(Map.of(
                "status", status, "result", result,
                "timestamp", Instant.now().toString()));
    }

    @GetMapping("/getPlayerById/{playerId}")
    public ResponseEntity<?> getPlayerById(@PathVariable String playerId) {
        Optional<Player> player = service.getByPlayerId(playerId);
        if (player.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "No record found for id: " + playerId,
                    "timestamp", Instant.now().toString()));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "data", player.get(),
                "timestamp", Instant.now().toString()));
    }

    @GetMapping("/getPlayerByUuid/{playerUuid}")
    public ResponseEntity<?> getPlayerByUuid(@PathVariable String playerUuid) {
        Map<String, Object> grouped = service.getGroupedByPlayerUuid(playerUuid);
        if (grouped == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "No player found for uuid: " + playerUuid,
                    "timestamp", Instant.now().toString()));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "data", grouped,
                "timestamp", Instant.now().toString()));
    }

    @GetMapping("/getPlayerByName")
    public ResponseEntity<?> getPlayerByName(@RequestParam String name) {
        Map<String, Object> grouped = service.getGroupedByPlayerName(name);
        if (grouped == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "No player found: " + name + ". Run POST /sync first.",
                    "timestamp", Instant.now().toString()));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "data", grouped,
                "timestamp", Instant.now().toString()));
    }

    @GetMapping("/getPlayers")
    public ResponseEntity<?> getAllPlayers() {
        List<Player> players = service.getAllPlayers();
        if (players.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Map.of(
                    "status", 204,
                    "message", "No data in DB — run POST /sync first",
                    "timestamp", Instant.now().toString()));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "count", players.size(),
                "data", players,
                "timestamp", Instant.now().toString()));
    }

    @GetMapping("/player/filter")
    public ResponseEntity<?> filter(
            @RequestParam String property,
            @RequestParam String value) {
        List<Player> players = service.filter(property, value);
        if (players.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "No records for " + property + " = " + value,
                    "timestamp", Instant.now().toString()));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "count", players.size(),
                "data", players,
                "timestamp", Instant.now().toString()));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String query) {
        List<Player> players = service.search(query);
        if (players.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "error", "No players matching: " + query,
                    "timestamp", Instant.now().toString()));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "count", players.size(),
                "data", players,
                "timestamp", Instant.now().toString()));
    }
}