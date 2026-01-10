package com.example.gatewayserver.filters.customizable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
@Component
public class RateLimitMetadataFilter implements GlobalFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitMetadataFilter.class);

    public static final String HDR_TOKEN = "X-RateLimit-Token";
    public static final String HDR_REMAINING = "X-RateLimit-Remaining";
    public static final String HDR_RESET = "X-RateLimit-Reset";
    public static final String HDR_LIMIT = "X-RateLimit-Limit";
    public static final String ATTR_TOKEN = "rateLimitToken";

    private static final int LIMIT = 10;
    private static final int WINDOW_SECONDS = 10;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    private static final class Window {
        long windowStartEpochSec;
        int count;

        Window(long now) {
            this.windowStartEpochSec = now;
            this.count = 0;
        }

        synchronized Probe tryConsume(long now) {
            if (now - windowStartEpochSec >= WINDOW_SECONDS) {
                long windowsPassed = (now - windowStartEpochSec) / WINDOW_SECONDS;
                windowStartEpochSec += windowsPassed * WINDOW_SECONDS;
                count = 0;
            }
            if (count < LIMIT) {
                count++;
                long reset = windowStartEpochSec + WINDOW_SECONDS;
                return new Probe(true, LIMIT - count, reset);
            } else {
                long reset = windowStartEpochSec + WINDOW_SECONDS;
                return new Probe(false, 0, reset);
            }
        }
    }

    private record Probe(boolean allowed, int remaining, long resetEpochSec) {}

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String token = exchange.getRequest().getHeaders().getFirst(HDR_TOKEN);
        if (token == null || token.isBlank()) {
            token = "anonymous";
        }

        exchange.getAttributes().put(ATTR_TOKEN, token);
        log.info("X-RateLimit-Token={}", token);

        long now = Instant.now().getEpochSecond();
        Window w = windows.computeIfAbsent(token, t -> new Window(now));
        Probe probe = w.tryConsume(now);

        final int remainingSnapshot = probe.remaining();
        final long resetSnapshot = probe.resetEpochSec();
        exchange.getResponse().beforeCommit(() -> {
            exchange.getResponse().getHeaders().set(HDR_LIMIT, String.valueOf(LIMIT));
            exchange.getResponse().getHeaders().set(HDR_REMAINING, String.valueOf(remainingSnapshot));
            exchange.getResponse().getHeaders().set(HDR_RESET, String.valueOf(resetSnapshot));
            return Mono.empty();
        });

        if (!probe.allowed()) {
            log.warn("Rate limit exceeded for token: {}. Remaining: {}. Reset at: {}", token, probe.remaining(), probe.resetEpochSec());
            long retryAfter = Math.max(0, probe.resetEpochSec() - now);
            exchange.getResponse().getHeaders().set("Retry-After", String.valueOf(retryAfter));
            exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS);
            return exchange.getResponse().setComplete();
        }

        log.debug("Rate limit for token: {}. Remaining: {}. Reset at: {}", token, probe.remaining(), probe.resetEpochSec());
        return chain.filter(exchange).then();
    }
}
