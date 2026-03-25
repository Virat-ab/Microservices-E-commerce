package com.ecommerce.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String requestId = UUID.randomUUID().toString();
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
            .header("X-Request-ID", requestId)
            .header("X-Gateway-Timestamp", String.valueOf(System.currentTimeMillis()))
            .build();

        long startTime = System.currentTimeMillis();
        log.info("[{}] --> {} {}", requestId,
            mutatedRequest.getMethod(), mutatedRequest.getPath());

        return chain.filter(exchange.mutate().request(mutatedRequest).build())
            .doFinally(signalType -> {
                long duration = System.currentTimeMillis() - startTime;
                log.info("[{}] <-- {} {} ({}ms)", requestId,
                    exchange.getResponse().getStatusCode(),
                    mutatedRequest.getPath(), duration);
            });
    }

    @Override
    public int getOrder() { return -1; }
}
