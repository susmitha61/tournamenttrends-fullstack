package com.project.userprofileservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.userprofileservice.model.User;
import com.project.userprofileservice.service.UserService;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService service;

    @PostMapping("/adduser")
    public ResponseEntity<?> addUser(@RequestBody User user) {
        try {
            User saved = service.addUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "User created successfully",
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

    @GetMapping("/viewProfile/{username}")
    public ResponseEntity<?> viewProfile(@PathVariable String username) {
        try {
            User user = service.viewProfile(username);
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "User profile fetched successfully",
                    "data", user,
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

    @PutMapping("/updateProfile/{username}")
    public ResponseEntity<?> updateProfile(
            @PathVariable String username,
            @RequestBody User user) {
        try {
            User updated = service.updateProfile(username, user);
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "User profile updated successfully",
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

    @DeleteMapping("/deleteProfile/{username}")
    public ResponseEntity<?> deleteProfile(@PathVariable String username) {
        try {
            service.deleteProfile(username);
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "User deleted successfully",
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

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAll")
    public ResponseEntity<?> getAllUsers() {
        try {
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Users fetched successfully",
                    "data", service.getAllUsers(),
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