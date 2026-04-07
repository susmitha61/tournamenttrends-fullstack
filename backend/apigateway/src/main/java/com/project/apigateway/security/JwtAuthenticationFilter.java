package com.project.apigateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Key;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthenticationFilter implements GatewayFilter {

    private final String SECRET = "mysecretkeymysecretkeymysecretkey12345";

    private Key getKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    @Autowired
    private AntPathMatcher pathMatcher;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("http://localhost:8083")
            .build();

    private final Map<String, List<String>> rolePathMap = Map.of(
            "ADMIN", List.of(
                    "/api/users/**",
                    "/api/auth/**",
                    "/api/performance/**",
                    "/api/recommend/**"
            ),
            "MANAGER", List.of(
                    "/api/users/viewProfile/**",
                    "/api/users/getAll/**",
                    "/api/auth/**",
                    "/api/users/updateProfile/**",
                    "/api/users/adduser/**",
                    "/api/performance/addPlayer/**",
                    "/api/performance/getPlayerById/**",
                    "/api/performance/getPlayers/**",
                    "/api/performance/getPlayerByName/**",
                    "/api/performance/player/filter/**",
                    "/api/recommend/**"
            ),
            "USER", List.of(
                    "/api/auth/login/**",
                    "/api/auth/logout/**",
                    "/api/users/viewProfile/**",
                    "/api/users/updateProfile/**",
                    "/api/users/adduser/**",
                    "/api/performance/getPlayerById/**",
                    "/api/performance/getPlayerByName/**",
                    "/api/performance/getPlayers/**",
                    "/api/performance/search/**",
                    "/api/recommend/**"
            )
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();


        if (path.contains("/api/auth/login")) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return writeError(exchange, HttpStatus.UNAUTHORIZED,
                    "Authorization header missing or invalid. Please login.");
        }

        String token = authHeader.substring(7);
        Claims claims;

        try {
            claims = Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return writeError(exchange, HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token. Please login again.");
        }

        String role = claims.get("role", String.class);

        boolean allowed = rolePathMap.getOrDefault(role, List.of())
                .stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));

        if (!allowed) {
            return writeError(exchange, HttpStatus.FORBIDDEN,
                    "Access denied. You do not have permission to access this resource.");
        }

        final String finalAuthHeader = authHeader;
        final ServerWebExchange[] exchangeRef = {exchange};

        return webClient.get()
                .uri("/api/auth/validate")
                .header("Authorization", finalAuthHeader)
                .retrieve()
                .toBodilessEntity()
                .flatMap(response -> {
                    ServerWebExchange mutated = exchangeRef[0].mutate()
                            .request(exchangeRef[0].getRequest().mutate()
                                    .header("Authorization", finalAuthHeader)
                                    .header("X-User-Role", role)
                                    .build())
                            .build();

                    return chain.filter(mutated);
                })
                .onErrorResume(e ->
                        writeError(exchangeRef[0], HttpStatus.UNAUTHORIZED,
                                "Session expired or user logged out. Please login again."));
    }

    private Mono<Void> writeError(ServerWebExchange exchange, HttpStatus status, String message) {

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = String.format("""
                {
                  "status": %d,
                  "error": "%s",
                  "path": "%s",
                  "timestamp": "%s"
                }
                """,
                status.value(),
                message,
                exchange.getRequest().getURI().getPath(),
                java.time.Instant.now().toString()
        );

        byte[] bytes = body.getBytes();
        var buffer = exchange.getResponse().bufferFactory().wrap(bytes);

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}