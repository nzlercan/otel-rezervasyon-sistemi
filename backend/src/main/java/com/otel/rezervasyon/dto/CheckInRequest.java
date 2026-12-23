package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CheckInRequest {

    @NotNull(message = "Rezervasyon secimi zorunludur.")
    private Integer rezervasyonId;

    @Size(max = 255, message = "Notlar en fazla 255 karakter olabilir.")
    private String notlar;

    public CheckInRequest() {
    }

    public Integer getRezervasyonId() {
        return rezervasyonId;
    }

    public void setRezervasyonId(Integer rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public String getNotlar() {
        return notlar;
    }

    public void setNotlar(String notlar) {
        this.notlar = notlar;
    }
}
