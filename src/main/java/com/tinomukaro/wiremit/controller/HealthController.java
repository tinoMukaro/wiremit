package com.tinomukaro.wiremit.controller;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@RestController
@RequiredArgsConstructor
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/health")
    public Map<String, String> health() {
        try {
            jdbcTemplate.execute("SELECT 1");
            return Map.of("status", "ok");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    SERVICE_UNAVAILABLE,
                    "Database unavailable",
                    exception);
        }
    }
}
