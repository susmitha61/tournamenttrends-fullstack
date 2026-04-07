package com.project.authenticationservice.service;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.google.gson.Gson;
import com.project.authenticationservice.model.AuthUser;
import com.project.authenticationservice.model.UserDTO;
import com.project.authenticationservice.repository.AuthRepository;
import com.project.authenticationservice.security.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class AuthService {

    @Autowired
    private AuthRepository repository;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private Gson gson;

    private final String SECRET = "mysecretkeymysecretkeymysecretkey12345";

    @KafkaListener(topics = "user-auth-topic", groupId = "auth-group")
    public void receiveUser(String message) {

        UserDTO dto = gson.fromJson(message, UserDTO.class);

        if ("CREATE".equals(dto.getAction())) {

            String encodedPassword = encoder.encode(dto.getPassword());

            AuthUser user = new AuthUser(
                    dto.getUserid(),
                    dto.getUsername(),
                    dto.getEmail(),
                    encodedPassword,
                    dto.getRole()
            );

            repository.save(user);
            System.out.println("User saved in auth table: " + dto.getUsername());
        }

        else if ("UPDATE".equals(dto.getAction())) {

            Optional<AuthUser> optionalUser = repository.findByUsername(dto.getUsername());

            if (optionalUser.isPresent()) {
                AuthUser user = optionalUser.get();

                user.setEmail(dto.getEmail());
                user.setRole(dto.getRole());

                repository.save(user);
                System.out.println("User updated in auth table: " + dto.getUsername());
            }
        }

        else if ("DELETE".equals(dto.getAction())) {

            Optional<AuthUser> optionalUser = repository.findByUsername(dto.getUsername());

            optionalUser.ifPresent(user -> {
                repository.delete(user);
                System.out.println("User deleted from auth table: " + dto.getUsername());
            });
        }
    }

    public String login(UserDTO dto) {
        Optional<AuthUser> optionalUser = repository.findByUsername(dto.getUsername());
        if (optionalUser.isEmpty()) throw new RuntimeException("User not found");

        AuthUser user = optionalUser.get();

        if (!encoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }


        if (user.isActivityStatus()
                && user.getCurrentToken() != null
                && !jwtUtil.isTokenExpired(user.getCurrentToken())) {
            throw new RuntimeException("Session already active. Please logout first.");
        }

        String token = jwtUtil.generateToken(
                user.getUsername(), user.getRole(), user.getUserid());

        user.setActivityStatus(true);
        user.setCurrentToken(token);
        repository.save(user);

        return token;
    }

    public String logout(String username) {
        Optional<AuthUser> optionalUser = repository.findByUsername(username);
        if (optionalUser.isEmpty()) throw new RuntimeException("User not found");

        AuthUser user = optionalUser.get();
        user.setActivityStatus(false);
        user.setCurrentToken(null);
        repository.save(user);

        return "Session ended. Token expired for user: " + username;
    }

    public boolean validateToken(String token) {
        if (jwtUtil.isTokenExpired(token)) return false;

        try {
            String username = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(SECRET.getBytes()))
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();

            Optional<AuthUser> optionalUser = repository.findByUsername(username);
            if (optionalUser.isEmpty()) return false;

            AuthUser user = optionalUser.get();

            return user.isActivityStatus()
                    && token.equals(user.getCurrentToken())
                    && !jwtUtil.isTokenExpired(user.getCurrentToken());

        } catch (Exception e) {
            return false;
        }
    }
}