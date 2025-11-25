package com.example.gatewayserver.filters.customizable;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Order(3)
@Component
public class RequestTimingFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        long start = System.currentTimeMillis();

        exchange.getRequest()
                .mutate()
                .header("X-Request-Start-Time", String.valueOf(start))
                .build();

        return chain.filter(exchange).doOnSuccess(f ->{
            long duration = System.currentTimeMillis() - start;
            exchange.getResponse()
                    .getHeaders()
                    .add("X-Request-Start-Time", String.valueOf(duration) + "ms");
        });
    }
}
