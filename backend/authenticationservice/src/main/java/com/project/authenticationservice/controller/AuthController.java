package com.project.authenticationservice.controller;

import com.project.authenticationservice.model.UserDTO;
import com.project.authenticationservice.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService service;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserDTO dto) {
        try {
            String token = service.login(dto);

            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Login successful",
                    "token", token,
                    "timestamp", Instant.now().toString()
            ));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", 401,
                    "error", "Invalid username or password",
                    "timestamp", Instant.now().toString()
            ));
        }
    }

    @PostMapping("/logout/{username}")
    public ResponseEntity<?> logout(@PathVariable String username) {

        try {

            String result = service.logout(username);

            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", result,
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


    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(
            @RequestHeader("Authorization") String authHeader) {

        try {

            String token = authHeader.substring(7);

            boolean valid = service.validateToken(token);

            if (valid) {
                return ResponseEntity.ok(Map.of(
                        "status", 200,
                        "message", "Token valid",
                        "timestamp", Instant.now().toString()
                ));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "status", 401,
                        "error", "Token expired or session ended",
                        "timestamp", Instant.now().toString()
                ));
            }

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", 401,
                    "error", "Invalid token",
                    "timestamp", Instant.now().toString()
            ));
        }
    }
}