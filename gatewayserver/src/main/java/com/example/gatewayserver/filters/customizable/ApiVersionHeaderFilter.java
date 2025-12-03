package com.example.gatewayserver.filters.customizable;

import org.springframework.boot.info.BuildProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Minimal filter that adds the API version to every response header.
 * Header name: X-API-Version
 *
 * Source of version:
 * - If Spring Boot BuildProperties are available (via build-info), use build.version
 * - Otherwise fallback to "local"
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 8)
public class ApiVersionHeaderFilter implements GlobalFilter {

    private static final String HDR_API_VERSION = "X-API-Version";
    private final String version;

    public ApiVersionHeaderFilter(BuildProperties buildProperties) {
        this.version = buildProperties != null && buildProperties.getVersion() != null
                ? buildProperties.getVersion()
                : "local";
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        exchange.getResponse().beforeCommit(() -> {
            exchange.getResponse().getHeaders().set(HDR_API_VERSION, version);
            return Mono.empty();
        });
        return chain.filter(exchange);
    }
}
