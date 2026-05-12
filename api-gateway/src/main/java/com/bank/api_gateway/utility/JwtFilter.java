package com.bank.api_gateway.utility;

import com.bank.api_gateway.dto.Roles;
import com.bank.api_gateway.exception.APIException;
import com.google.common.net.HttpHeaders;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

import static com.bank.api_gateway.utility.RouteValidator.isAdminApi;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtFilter implements GlobalFilter {

    private final JwtUtil jwtUtil;
    private final List<String> openEndpoints = List.of(
            "/auth/register",
            "/auth/login"
    );
    private static final String BEARER = "Bearer ";


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        if (openEndpoints.stream().anyMatch(path::contains)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (Objects.isNull(authHeader) || !authHeader.startsWith(BEARER)) {
            throw new APIException("Missing Token");
        }
        String token = authHeader.substring(7);

        try {
            jwtUtil.validateToken(token);
        }catch (Exception e){
            throw new APIException("Invalid Token");
        }
        String role = jwtUtil.extractRole(token);
        if (isAdminApi(path) && !role.equals(Roles.ADMIN.name())) {
            throw new APIException("Access Denied: ADMIN only");
        }

        return chain.filter(exchange);
    }
}
