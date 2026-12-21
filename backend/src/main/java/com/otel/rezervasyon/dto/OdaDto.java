package com.otel.rezervasyon.dto;

import com.otel.rezervasyon.entity.enums.OdaDurum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class OdaDto {

    private Integer id;

    @NotBlank(message = "Oda numarasi bos olamaz.")
    @Size(max = 10, message = "Oda numarasi en fazla 10 karakter olabilir.")
    private String odaNo;

    @NotNull(message = "Kat bilgisi zorunludur.")
    private Integer kat;

    @NotNull(message = "Oda tipi secimi zorunludur.")
    private Integer odaTipiId;

    private String tipAdi;
    private Integer kapasite;
    private BigDecimal temelFiyat;
    private OdaDurum durum;

    public OdaDto() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public Integer getKat() {
        return kat;
    }

    public void setKat(Integer kat) {
        this.kat = kat;
    }

    public Integer getOdaTipiId() {
        return odaTipiId;
    }

    public void setOdaTipiId(Integer odaTipiId) {
        this.odaTipiId = odaTipiId;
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

    public BigDecimal getTemelFiyat() {
        return temelFiyat;
    }

    public void setTemelFiyat(BigDecimal temelFiyat) {
        this.temelFiyat = temelFiyat;
    }

    public OdaDurum getDurum() {
        return durum;
    }

    public void setDurum(OdaDurum durum) {
        this.durum = durum;
    }
}
