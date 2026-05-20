package com.lostfound.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class GatewayFallbackController {

    @GetMapping("/_gateway/ping")
    public Map<String, Object> ping() {
        return Map.of(
                "service", "gateway-service",
                "status", "UP"
        );
    }

    @GetMapping("/_gateway/not-implemented")
    public Map<String, String> notImplemented() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Target service is not implemented yet.");
    }
}
