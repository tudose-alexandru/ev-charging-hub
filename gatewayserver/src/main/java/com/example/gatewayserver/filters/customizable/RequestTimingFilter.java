package com.example.gatewayserver.filters.customizable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Order(3)
@Component
public class RequestTimingFilter implements GlobalFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestTimingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        long start = System.currentTimeMillis();

        exchange.getRequest()
                .mutate()
                .header("X-Request-Start-Time", String.valueOf(start))
                .build();

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - start;
            logger.info("Request to {} took {} ms", exchange.getRequest().getURI().getPath(), duration);
            exchange.getResponse()
                    .getHeaders()
                    .add("X-Response-Time", String.valueOf(duration) + "ms");
        }));
    }
}
