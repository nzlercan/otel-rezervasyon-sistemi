package com.otel.rezervasyon.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class GunlukGirisCikisDto {

    private Integer rezervasyonId;
    private String islemTipi;
    private LocalDate girisTarihi;
    private LocalDate cikisTarihi;
    private Integer kisiSayisi;
    private String rezervasyonDurumu;
    private Integer misafirId;
    private String misafirAdSoyad;
    private String telefon;
    private String eposta;
    private Integer odaId;
    private String odaNo;
    private Integer kat;
    private String tipAdi;
    private String odaDurumu;
    private Integer konaklamaId;
    private LocalDateTime gercekGirisZamani;
    private LocalDateTime gercekCikisZamani;

    public GunlukGirisCikisDto() {
    }

    public Integer getRezervasyonId() {
        return rezervasyonId;
    }

    public void setRezervasyonId(Integer rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public String getIslemTipi() {
        return islemTipi;
    }

    public void setIslemTipi(String islemTipi) {
        this.islemTipi = islemTipi;
    }

    public LocalDate getGirisTarihi() {
        return girisTarihi;
    }

    public void setGirisTarihi(LocalDate girisTarihi) {
        this.girisTarihi = girisTarihi;
    }

    public LocalDate getCikisTarihi() {
        return cikisTarihi;
    }

    public void setCikisTarihi(LocalDate cikisTarihi) {
        this.cikisTarihi = cikisTarihi;
    }

    public Integer getKisiSayisi() {
        return kisiSayisi;
    }

    public void setKisiSayisi(Integer kisiSayisi) {
        this.kisiSayisi = kisiSayisi;
    }

    public String getRezervasyonDurumu() {
        return rezervasyonDurumu;
    }

    public void setRezervasyonDurumu(String rezervasyonDurumu) {
        this.rezervasyonDurumu = rezervasyonDurumu;
    }

    public Integer getMisafirId() {
        return misafirId;
    }

    public void setMisafirId(Integer misafirId) {
        this.misafirId = misafirId;
    }

    public String getMisafirAdSoyad() {
        return misafirAdSoyad;
    }

    public void setMisafirAdSoyad(String misafirAdSoyad) {
        this.misafirAdSoyad = misafirAdSoyad;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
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

    public String getOdaDurumu() {
        return odaDurumu;
    }

    public void setOdaDurumu(String odaDurumu) {
        this.odaDurumu = odaDurumu;
    }

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public LocalDateTime getGercekGirisZamani() {
        return gercekGirisZamani;
    }

    public void setGercekGirisZamani(LocalDateTime gercekGirisZamani) {
        this.gercekGirisZamani = gercekGirisZamani;
    }

    public LocalDateTime getGercekCikisZamani() {
        return gercekCikisZamani;
    }

    public void setGercekCikisZamani(LocalDateTime gercekCikisZamani) {
        this.gercekCikisZamani = gercekCikisZamani;
    }
}
