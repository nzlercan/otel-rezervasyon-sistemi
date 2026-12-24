package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class EkHizmetDto {

    private Integer id;

    @NotBlank(message = "Hizmet adi bos olamaz.")
    @Size(max = 80, message = "Hizmet adi en fazla 80 karakter olabilir.")
    private String hizmetAdi;

    @NotNull(message = "Birim fiyat zorunludur.")
    @DecimalMin(value = "0.00", message = "Birim fiyat negatif olamaz.")
    private BigDecimal birimFiyat;

    @Size(max = 255, message = "Aciklama en fazla 255 karakter olabilir.")
    private String aciklama;

    private Boolean aktif;

    public EkHizmetDto() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getHizmetAdi() {
        return hizmetAdi;
    }

    public void setHizmetAdi(String hizmetAdi) {
        this.hizmetAdi = hizmetAdi;
    }

    public BigDecimal getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(BigDecimal birimFiyat) {
        this.birimFiyat = birimFiyat;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }
}
