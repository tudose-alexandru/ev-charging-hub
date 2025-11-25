package com.example.gatewayserver.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator projectRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route(p -> p
                        .path("/billing/**")
                        .filters(f -> f
                                .addRequestHeader("X-Service", "billing-service")
                                .addResponseHeader("X-Service", "billing-service")
                                .rewritePath("/billing/(?<segment>.*)", "/${segment}")
                        )
                        .uri("lb://billing-service"))
                .route(p -> p
                        .path("/reservation/**")
                        .filters(f -> f
                                .addRequestHeader("X-Service", "reservation-service")
                                .addResponseHeader("X-Service", "reservation-service")
                                .rewritePath("/reservation/(?<segment>.*)", "/${segment}")
                        )
                        .uri("lb://reservation-service"))
                .route(p -> p
                        .path("/station/**")
                        .filters(f -> f
                                .addRequestHeader("X-Service", "station-service")
                                .addResponseHeader("X-Service", "station-service")
                                .rewritePath("/station/(?<segment>.*)", "/${segment}")
                        )
                        .uri("lb://station-service"))
                .build();
    }
}
