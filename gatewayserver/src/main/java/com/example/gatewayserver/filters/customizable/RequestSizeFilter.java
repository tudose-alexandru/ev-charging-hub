package com.example.gatewayserver.filters.customizable;

import com.example.gatewayserver.filters.manual.RequestTraceFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Order(2)
@Component
public class RequestSizeFilter implements GlobalFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        long size = exchange.getRequest().getHeaders().getContentLength();

        exchange.getRequest()
                    .mutate()
                    .header("X-Request-Size", String.valueOf(size))
                .build();

        exchange.getResponse()
                .getHeaders()
                .add("X-Request-Size", String.valueOf(size));

        return chain.filter(exchange);
    }
}
