package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SezonFiyatiDto {

    private Integer id;

    @NotNull(message = "Oda tipi secimi zorunludur.")
    private Integer odaTipiId;

    private String tipAdi;

    @NotBlank(message = "Sezon adi bos olamaz.")
    @Size(max = 80, message = "Sezon adi en fazla 80 karakter olabilir.")
    private String sezonAdi;

    @NotNull(message = "Baslangic tarihi zorunludur.")
    private LocalDate baslangicTarihi;

    @NotNull(message = "Bitis tarihi zorunludur.")
    private LocalDate bitisTarihi;

    @NotNull(message = "Gecelik fiyat zorunludur.")
    @DecimalMin(value = "0.00", message = "Gecelik fiyat negatif olamaz.")
    private BigDecimal gecelikFiyat;

    public SezonFiyatiDto() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getSezonAdi() {
        return sezonAdi;
    }

    public void setSezonAdi(String sezonAdi) {
        this.sezonAdi = sezonAdi;
    }

    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }

    public void setBaslangicTarihi(LocalDate baslangicTarihi) {
        this.baslangicTarihi = baslangicTarihi;
    }

    public LocalDate getBitisTarihi() {
        return bitisTarihi;
    }

    public void setBitisTarihi(LocalDate bitisTarihi) {
        this.bitisTarihi = bitisTarihi;
    }

    public BigDecimal getGecelikFiyat() {
        return gecelikFiyat;
    }

    public void setGecelikFiyat(BigDecimal gecelikFiyat) {
        this.gecelikFiyat = gecelikFiyat;
    }
}
