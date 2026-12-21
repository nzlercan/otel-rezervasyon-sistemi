package com.otel.rezervasyon.dto;

import com.otel.rezervasyon.entity.enums.KullaniciRol;

public class AuthResponse {

    private String token;
    private String tokenTipi;
    private Integer kullaniciId;
    private String kullaniciAdi;
    private KullaniciRol rol;
    private Integer misafirId;
    private Integer personelId;

    public AuthResponse() {
    }

    public AuthResponse(
            String token,
            String tokenTipi,
            Integer kullaniciId,
            String kullaniciAdi,
            KullaniciRol rol,
            Integer misafirId,
            Integer personelId
    ) {
        this.token = token;
        this.tokenTipi = tokenTipi;
        this.kullaniciId = kullaniciId;
        this.kullaniciAdi = kullaniciAdi;
        this.rol = rol;
        this.misafirId = misafirId;
        this.personelId = personelId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenTipi() {
        return tokenTipi;
    }

    public void setTokenTipi(String tokenTipi) {
        this.tokenTipi = tokenTipi;
    }

    public Integer getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(Integer kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public KullaniciRol getRol() {
        return rol;
    }

    public void setRol(KullaniciRol rol) {
        this.rol = rol;
    }

    public Integer getMisafirId() {
        return misafirId;
    }

    public void setMisafirId(Integer misafirId) {
        this.misafirId = misafirId;
    }

    public Integer getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
    }
}
