package com.otel.rezervasyon.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class KonaklamaHizmetResponse {

    private Integer id;
    private Integer konaklamaId;
    private Integer ekHizmetId;
    private String hizmetAdi;
    private Integer adet;
    private BigDecimal birimFiyatAnlik;
    private BigDecimal satirToplami;
    private LocalDateTime tarih;

    public KonaklamaHizmetResponse() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public Integer getEkHizmetId() {
        return ekHizmetId;
    }

    public void setEkHizmetId(Integer ekHizmetId) {
        this.ekHizmetId = ekHizmetId;
    }

    public String getHizmetAdi() {
        return hizmetAdi;
    }

    public void setHizmetAdi(String hizmetAdi) {
        this.hizmetAdi = hizmetAdi;
    }

    public Integer getAdet() {
        return adet;
    }

    public void setAdet(Integer adet) {
        this.adet = adet;
    }

    public BigDecimal getBirimFiyatAnlik() {
        return birimFiyatAnlik;
    }

    public void setBirimFiyatAnlik(BigDecimal birimFiyatAnlik) {
        this.birimFiyatAnlik = birimFiyatAnlik;
    }

    public BigDecimal getSatirToplami() {
        return satirToplami;
    }

    public void setSatirToplami(BigDecimal satirToplami) {
        this.satirToplami = satirToplami;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }
}
