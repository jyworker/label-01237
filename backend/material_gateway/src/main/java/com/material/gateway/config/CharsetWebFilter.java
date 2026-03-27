package com.material.gateway.config;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CharsetWebFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            String contentType = exchange.getResponse().getHeaders().getFirst(HttpHeaders.CONTENT_TYPE);
            if (contentType != null && contentType.contains("application/json") && !contentType.contains("charset")) {
                exchange.getResponse().getHeaders().set(HttpHeaders.CONTENT_TYPE,
                        contentType + ";charset=UTF-8");
            }
        }));
    }
}
