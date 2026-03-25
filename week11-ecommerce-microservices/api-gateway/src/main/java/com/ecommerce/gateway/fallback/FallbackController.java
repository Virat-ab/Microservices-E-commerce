package com.ecommerce.gateway.fallback;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

@RestController
public class FallbackController {

    @RequestMapping("/fallback/product-service")
    public Mono<ResponseEntity<Map<String, Object>>> productFallback() {
        return fallback("product-service");
    }

    @RequestMapping("/fallback/order-service")
    public Mono<ResponseEntity<Map<String, Object>>> orderFallback() {
        return fallback("order-service");
    }

    @RequestMapping("/fallback/payment-service")
    public Mono<ResponseEntity<Map<String, Object>>> paymentFallback() {
        return fallback("payment-service");
    }

    private Mono<ResponseEntity<Map<String, Object>>> fallback(String service) {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
            "success", false,
            "errorCode", "SERVICE_UNAVAILABLE",
            "message", service + " is temporarily unavailable. Please try again later.",
            "timestamp", Instant.now().toString()
        )));
    }
}
