package com.otel.rezervasyon.dto;

import com.otel.rezervasyon.entity.enums.OdemeTuru;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CheckOutResponse {

    private Integer konaklamaId;
    private Integer rezervasyonId;
    private String odaNo;
    private Integer geceSayisi;
    private BigDecimal odaTutari;
    private BigDecimal ekHizmetTutari;
    private BigDecimal toplamTutar;
    private BigDecimal odenenTutar;
    private OdemeTuru odemeTuru;
    private LocalDateTime cikisZamani;
    private boolean mailGonderildi;

    public CheckOutResponse() {
    }

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public Integer getRezervasyonId() {
        return rezervasyonId;
    }

    public void setRezervasyonId(Integer rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public Integer getGeceSayisi() {
        return geceSayisi;
    }

    public void setGeceSayisi(Integer geceSayisi) {
        this.geceSayisi = geceSayisi;
    }

    public BigDecimal getOdaTutari() {
        return odaTutari;
    }

    public void setOdaTutari(BigDecimal odaTutari) {
        this.odaTutari = odaTutari;
    }

    public BigDecimal getEkHizmetTutari() {
        return ekHizmetTutari;
    }

    public void setEkHizmetTutari(BigDecimal ekHizmetTutari) {
        this.ekHizmetTutari = ekHizmetTutari;
    }

    public BigDecimal getToplamTutar() {
        return toplamTutar;
    }

    public void setToplamTutar(BigDecimal toplamTutar) {
        this.toplamTutar = toplamTutar;
    }

    public BigDecimal getOdenenTutar() {
        return odenenTutar;
    }

    public void setOdenenTutar(BigDecimal odenenTutar) {
        this.odenenTutar = odenenTutar;
    }

    public OdemeTuru getOdemeTuru() {
        return odemeTuru;
    }

    public void setOdemeTuru(OdemeTuru odemeTuru) {
        this.odemeTuru = odemeTuru;
    }

    public LocalDateTime getCikisZamani() {
        return cikisZamani;
    }

    public void setCikisZamani(LocalDateTime cikisZamani) {
        this.cikisZamani = cikisZamani;
    }

    public boolean isMailGonderildi() {
        return mailGonderildi;
    }

    public void setMailGonderildi(boolean mailGonderildi) {
        this.mailGonderildi = mailGonderildi;
    }
}
