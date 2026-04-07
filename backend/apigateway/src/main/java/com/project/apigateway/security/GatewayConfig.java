package com.project.apigateway.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    private JwtAuthenticationFilter filter;

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()

                .route("user-service-docs", r -> r
                        .path("/v3/api-docs/user-service")
                        .filters(f -> f.rewritePath("/v3/api-docs/user-service", "/v3/api-docs"))
                        .uri("http://localhost:8082"))

                .route("auth-service-docs", r -> r
                        .path("/v3/api-docs/auth-service")
                        .filters(f -> f.rewritePath("/v3/api-docs/auth-service", "/v3/api-docs"))
                        .uri("http://localhost:8083"))

                .route("performance-service-docs", r -> r
                        .path("/v3/api-docs/performance-service")
                        .filters(f -> f.rewritePath("/v3/api-docs/performance-service", "/v3/api-docs"))
                        .uri("http://localhost:8085"))

                .route("recommendation-service-docs", r -> r
                        .path("/v3/api-docs/recommendation-service")
                        .filters(f -> f.rewritePath("/v3/api-docs/recommendation-service", "/v3/api-docs"))
                        .uri("http://localhost:8086"))

                .route("user-service-register", r -> r
                        .path("/api/users/adduser")
                        .uri("http://localhost:8082"))

                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .uri("http://localhost:8083"))

                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f.filter(filter))
                        .uri("http://localhost:8082"))

                .route("performance-service", r -> r
                        .path("/api/performance/**")
                        .filters(f -> f.filter(filter))
                        .uri("http://localhost:8085"))

                .route("recommend-service", r -> r
                        .path("/api/recommend/**")
                        .filters(f -> f.filter(filter))
                        .uri("http://localhost:8086"))

                .build();
    }
}