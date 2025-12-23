package com.example.gatewayserver.filters.customizable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Order(4)
@Component
public class ClientRegionFilter implements GlobalFilter {

    private static final Logger logger = LoggerFactory.getLogger(ClientRegionFilter.class);
    private static final String CLIENT_REGION_HEADER = "X-Client-Region";
    private static final String ACCEPT_LANGUAGE_HEADER = "Accept-Language";
    private static final String DEFAULT_REGION = "unknown";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Determine region from available sources
        String region = determineRegion(exchange.getRequest().getHeaders());

        // Log the determined region
        logger.info("X-Client-Region={}", region);

        // Add X-Client-Region header to request
        ServerWebExchange modifiedExchange = exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .header(CLIENT_REGION_HEADER, region)
                        .build())
                .build();

        // Echo X-Client-Region header on response
        return chain.filter(modifiedExchange).then(Mono.fromRunnable(() -> {
            modifiedExchange.getResponse()
                    .getHeaders()
                    .add(CLIENT_REGION_HEADER, region);
        }));
    }

    /**
     * Determine region using the first matching source:
     * 1. Request header "X-Client-Region"
     * 2. Request header "Accept-Language" (take primary language tag)
     * 3. Fallback to "unknown"
     */
    private String determineRegion(HttpHeaders headers) {
        // Check X-Client-Region header first
        String clientRegion = headers.getFirst(CLIENT_REGION_HEADER);
        if (clientRegion != null && !clientRegion.trim().isEmpty()) {
            return clientRegion.trim();
        }

        // Check Accept-Language header second
        String acceptLanguage = headers.getFirst(ACCEPT_LANGUAGE_HEADER);
        if (acceptLanguage != null && !acceptLanguage.trim().isEmpty()) {
            return extractPrimaryLanguageTag(acceptLanguage);
        }

        // Fallback to default
        return DEFAULT_REGION;
    }

    /**
     * Extract the primary language tag from Accept-Language header.
     * Examples:
     *   "en-US" -> "en-US"
     *   "fr-CA,fr;q=0.9" -> "fr-CA"
     *   "en" -> "en"
     */
    private String extractPrimaryLanguageTag(String acceptLanguage) {
        // Split by comma to get the first (highest priority) language
        String primary = acceptLanguage.split(",")[0].trim();

        // Remove quality factor if present (e.g., ";q=0.9")
        int semicolonIndex = primary.indexOf(';');
        if (semicolonIndex > 0) {
            primary = primary.substring(0, semicolonIndex).trim();
        }

        return primary.isEmpty() ? DEFAULT_REGION : primary;
    }
}

