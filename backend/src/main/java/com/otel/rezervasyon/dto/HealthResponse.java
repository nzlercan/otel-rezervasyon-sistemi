package com.otel.rezervasyon.dto;

import java.time.LocalDateTime;

public class HealthResponse {

    private String status;
    private String database;
    private Integer odaSayisi;
    private LocalDateTime timestamp;

    public HealthResponse() {
    }

    public HealthResponse(String status, String database, Integer odaSayisi, LocalDateTime timestamp) {
        this.status = status;
        this.database = database;
        this.odaSayisi = odaSayisi;
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public Integer getOdaSayisi() {
        return odaSayisi;
    }

    public void setOdaSayisi(Integer odaSayisi) {
        this.odaSayisi = odaSayisi;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
