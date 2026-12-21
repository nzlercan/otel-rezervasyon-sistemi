package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class OdaTipiDto {

    private Integer id;

    @NotBlank(message = "Oda tipi adi bos olamaz.")
    @Size(max = 50, message = "Oda tipi adi en fazla 50 karakter olabilir.")
    private String tipAdi;

    @NotNull(message = "Kapasite zorunludur.")
    @Min(value = 1, message = "Kapasite en az 1 olmalidir.")
    private Integer kapasite;

    private String aciklama;

    @NotNull(message = "Temel fiyat zorunludur.")
    @DecimalMin(value = "0.00", message = "Temel fiyat negatif olamaz.")
    private BigDecimal temelFiyat;

    public OdaTipiDto() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTipAdi() {
        return tipAdi;
    }

    public void setTipAdi(String tipAdi) {
        this.tipAdi = tipAdi;
    }

    public Integer getKapasite() {
        return kapasite;
    }

    public void setKapasite(Integer kapasite) {
        this.kapasite = kapasite;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public BigDecimal getTemelFiyat() {
        return temelFiyat;
    }

    public void setTemelFiyat(BigDecimal temelFiyat) {
        this.temelFiyat = temelFiyat;
    }
}
