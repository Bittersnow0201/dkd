package com.dkd.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
@Order(-2)
public class GatewayExceptionHandler implements WebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        Throwable cause = ex;
        while (cause != null) {
            if (cause instanceof ExpiredJwtException) {
                return writeResponse(exchange.getResponse(), HttpStatus.UNAUTHORIZED,
                        "登录已过期，请重新登录");
            }
            if (cause instanceof JwtException) {
                return writeResponse(exchange.getResponse(), HttpStatus.UNAUTHORIZED,
                        "token无效，请重新登录");
            }
            cause = cause.getCause();
        }
        return Mono.error(ex);
    }

    private Mono<Void> writeResponse(ServerHttpResponse response, HttpStatus status, String message) {
        if (response.isCommitted()) {
            return Mono.empty();
        }
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"message\":\"" + message + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
