package com.otel.rezervasyon.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OdaDurumTemizlikDto {

    private Integer odaId;
    private String odaNo;
    private Integer kat;
    private String tipAdi;
    private Integer kapasite;
    private BigDecimal temelFiyat;
    private String odaDurumu;
    private LocalDateTime sonTemizlikTarihi;
    private String sonTemizlikDurumu;
    private String sonTemizleyenPersonel;
    private String sonTemizlikNotu;

    public OdaDurumTemizlikDto() {
    }

    public Integer getOdaId() {
        return odaId;
    }

    public void setOdaId(Integer odaId) {
        this.odaId = odaId;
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

    public String getOdaDurumu() {
        return odaDurumu;
    }

    public void setOdaDurumu(String odaDurumu) {
        this.odaDurumu = odaDurumu;
    }

    public LocalDateTime getSonTemizlikTarihi() {
        return sonTemizlikTarihi;
    }

    public void setSonTemizlikTarihi(LocalDateTime sonTemizlikTarihi) {
        this.sonTemizlikTarihi = sonTemizlikTarihi;
    }

    public String getSonTemizlikDurumu() {
        return sonTemizlikDurumu;
    }

    public void setSonTemizlikDurumu(String sonTemizlikDurumu) {
        this.sonTemizlikDurumu = sonTemizlikDurumu;
    }

    public String getSonTemizleyenPersonel() {
        return sonTemizleyenPersonel;
    }

    public void setSonTemizleyenPersonel(String sonTemizleyenPersonel) {
        this.sonTemizleyenPersonel = sonTemizleyenPersonel;
    }

    public String getSonTemizlikNotu() {
        return sonTemizlikNotu;
    }

    public void setSonTemizlikNotu(String sonTemizlikNotu) {
        this.sonTemizlikNotu = sonTemizlikNotu;
    }
}
