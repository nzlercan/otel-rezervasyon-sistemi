package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthLoginRequest {

    @NotBlank(message = "Kullanici adi bos olamaz.")
    private String kullaniciAdi;

    @NotBlank(message = "Sifre bos olamaz.")
    private String sifre;

    public AuthLoginRequest() {
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }
}
