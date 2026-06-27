package com.rideshare.gateway.config;

import com.rideshare.gateway.filter.JwtGatewayFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * API Gateway route configuration.
 * Routes requests to the appropriate microservices.
 */
@Configuration
public class GatewayConfig {

    private final JwtGatewayFilter jwtGatewayFilter;

    public GatewayConfig(JwtGatewayFilter jwtGatewayFilter) {
        this.jwtGatewayFilter = jwtGatewayFilter;
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth Service — no JWT filter (public endpoints)
                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .uri("http://localhost:8081"))

                // User Service — protected with JWT
                .route("user-service", r -> r
                        .path("/api/users/**", "/api/drivers/**")
                        .filters(f -> f.filter(jwtGatewayFilter))
                        .uri("http://localhost:8082"))

                // Ride Service — protected with JWT
                .route("ride-service", r -> r
                        .path("/api/rides/**")
                        .filters(f -> f.filter(jwtGatewayFilter))
                        .uri("http://localhost:8083"))

                // Driver Service — protected with JWT
                .route("driver-service-location", r -> r
                        .path("/api/drivers/*/location", "/api/drivers/nearby",
                               "/api/drivers/assign", "/api/drivers/assignments/**",
                               "/api/drivers/*/assignments/**")
                        .filters(f -> f.filter(jwtGatewayFilter))
                        .uri("http://localhost:8084"))

                // Swagger docs for each service
                .route("auth-swagger", r -> r
                        .path("/auth/v3/api-docs/**")
                        .filters(f -> f.rewritePath("/auth/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8081"))
                .route("user-swagger", r -> r
                        .path("/user/v3/api-docs/**")
                        .filters(f -> f.rewritePath("/user/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8082"))
                .route("ride-swagger", r -> r
                        .path("/ride/v3/api-docs/**")
                        .filters(f -> f.rewritePath("/ride/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8083"))
                .route("driver-swagger", r -> r
                        .path("/driver/v3/api-docs/**")
                        .filters(f -> f.rewritePath("/driver/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8084"))

                .build();
    }
}
