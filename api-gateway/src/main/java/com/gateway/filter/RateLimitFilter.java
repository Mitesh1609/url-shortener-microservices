package com.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
public class RateLimitFilter extends AbstractGatewayFilterFactory<RateLimitFilter.Config> {

    private final WebClient webClient;

    public RateLimitFilter() {
        super(Config.class);
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:8083")
                .build();
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String clientIp = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();

            // Call rate limiter service
            return webClient.post()
                    .uri("/rate-limit/check")
                    .bodyValue(Map.of(
                            "identifier", clientIp,
                            "resource", "shorten-url"
                    ))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .flatMap(response -> {
                        boolean allowed = (boolean) response.get("allowed");

                        if (allowed) {
                            return chain.filter(exchange);
                        } else {
                            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                            return exchange.getResponse().setComplete();
                        }
                    })
                    .onErrorResume(e -> {
                        // If rate limiter is down, allow the request
                        return chain.filter(exchange);
                    });
        };
    }

    public static class Config {
        // Configuration properties if needed
    }
}
