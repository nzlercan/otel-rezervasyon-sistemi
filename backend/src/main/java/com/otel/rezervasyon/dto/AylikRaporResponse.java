package com.otel.rezervasyon.dto;

import java.math.BigDecimal;

public class AylikRaporResponse {

    private Integer yil;
    private Integer ay;
    private Integer toplamOdaSayisi;
    private Integer ayGunSayisi;
    private Integer kapasiteOdaGece;
    private Integer doluOdaGece;
    private BigDecimal dolulukOraniYuzde;
    private Integer toplamRezervasyonSayisi;
    private BigDecimal toplamGelir;

    public AylikRaporResponse() {
    }

    public Integer getYil() {
        return yil;
    }

    public void setYil(Integer yil) {
        this.yil = yil;
    }

    public Integer getAy() {
        return ay;
    }

    public void setAy(Integer ay) {
        this.ay = ay;
    }

    public Integer getToplamOdaSayisi() {
        return toplamOdaSayisi;
    }

    public void setToplamOdaSayisi(Integer toplamOdaSayisi) {
        this.toplamOdaSayisi = toplamOdaSayisi;
    }

    public Integer getAyGunSayisi() {
        return ayGunSayisi;
    }

    public void setAyGunSayisi(Integer ayGunSayisi) {
        this.ayGunSayisi = ayGunSayisi;
    }

    public Integer getKapasiteOdaGece() {
        return kapasiteOdaGece;
    }

    public void setKapasiteOdaGece(Integer kapasiteOdaGece) {
        this.kapasiteOdaGece = kapasiteOdaGece;
    }

    public Integer getDoluOdaGece() {
        return doluOdaGece;
    }

    public void setDoluOdaGece(Integer doluOdaGece) {
        this.doluOdaGece = doluOdaGece;
    }

    public BigDecimal getDolulukOraniYuzde() {
        return dolulukOraniYuzde;
    }

    public void setDolulukOraniYuzde(BigDecimal dolulukOraniYuzde) {
        this.dolulukOraniYuzde = dolulukOraniYuzde;
    }

    public Integer getToplamRezervasyonSayisi() {
        return toplamRezervasyonSayisi;
    }

    public void setToplamRezervasyonSayisi(Integer toplamRezervasyonSayisi) {
        this.toplamRezervasyonSayisi = toplamRezervasyonSayisi;
    }

    public BigDecimal getToplamGelir() {
        return toplamGelir;
    }

    public void setToplamGelir(BigDecimal toplamGelir) {
        this.toplamGelir = toplamGelir;
    }
}
