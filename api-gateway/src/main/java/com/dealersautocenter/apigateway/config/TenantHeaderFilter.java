package com.dealersautocenter.apigateway.config;

import java.nio.charset.StandardCharsets;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * @author chesterjavier
 * @Date 11/11/25
 */
@Component
public class TenantHeaderFilter implements GlobalFilter, Ordered {
  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String tenantHeader = exchange.getRequest().getHeaders().getFirst("X-Tenant-Id");
    if (tenantHeader == null || tenantHeader.isBlank()) {
      exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
      exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
      String jsonError = "{\"error\":\"Missing or invalid X-Tenant-Id header\"}";
      byte[] bytes = jsonError.getBytes(StandardCharsets.UTF_8);
      DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
      return exchange.getResponse().writeWith(Mono.just(buffer));
    }
    return chain.filter(exchange);
  }

  @Override
  public int getOrder() {
    return -1;
  }
}

