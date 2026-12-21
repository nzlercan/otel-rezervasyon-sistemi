package com.otel.rezervasyon.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Uygulamanin ayakta oldugunu ve MySQL (otel_db) baglantisini dogrulayan test ucu.
 */
@RestController
@RequestMapping("/api/health")
@Tag(name = "Sistem Saglik Kontrolu", description = "Uygulama ve veritabani baglanti dogrulama uc noktasi")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "Uygulama ve MySQL saglik kontrolu")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", LocalDateTime.now());

        try {
            Integer odaSayisi = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM oda", Integer.class);
            response.put("status", "UP");
            response.put("database", "CONNECTED");
            response.put("odaSayisi", odaSayisi != null ? odaSayisi : 0);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            response.put("status", "DOWN");
            response.put("database", "ERROR");
            response.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }
    }
}
