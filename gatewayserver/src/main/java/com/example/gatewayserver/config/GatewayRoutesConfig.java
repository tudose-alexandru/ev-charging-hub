package com.example.gatewayserver.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator universityRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route(p -> p
                        .path("/university/courses/**")
                        .filters(f -> f
                                .addRequestHeader("X-Service", "courses-service")
                                .addResponseHeader("X-Service", "courses-service")
                                .rewritePath("/university/courses/(?<segment>.*)", "/${segment}")
                        )
                        .uri("lb://courses"))
                .route(p -> p
                        .path("/university/secretary/**")
                        .filters(f -> f
                                .addRequestHeader("X-Service", "secretary-service")
                                .addResponseHeader("X-Service", "secretary-service")
                                .rewritePath("/university/secretary/(?<segment>.*)", "/${segment}")
                        )
                        .uri("lb://secretary"))
                .route(p -> p
                        .path("/university/enrollment/**")
                        .filters(f -> f
                                .addRequestHeader("X-Service", "enrollment-service")
                                .addResponseHeader("X-Service", "enrollment-service")
                                .rewritePath("/university/enrollment/(?<segment>.*)", "/${segment}")
                        )
                        .uri("lb://enrollment"))
                .build();
    }
}
