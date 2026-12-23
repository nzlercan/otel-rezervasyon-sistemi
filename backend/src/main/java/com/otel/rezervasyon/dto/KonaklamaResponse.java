package com.otel.rezervasyon.dto;

import java.time.LocalDateTime;

public class KonaklamaResponse {

    private Integer id;
    private Integer rezervasyonId;
    private Integer misafirId;
    private String misafirAdSoyad;
    private Integer odaId;
    private String odaNo;
    private Integer personelId;
    private String personelAdSoyad;
    private LocalDateTime gercekGirisZamani;
    private LocalDateTime gercekCikisZamani;
    private String notlar;

    public KonaklamaResponse() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getRezervasyonId() {
        return rezervasyonId;
    }

    public void setRezervasyonId(Integer rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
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

    public Integer getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
    }

    public String getPersonelAdSoyad() {
        return personelAdSoyad;
    }

    public void setPersonelAdSoyad(String personelAdSoyad) {
        this.personelAdSoyad = personelAdSoyad;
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

    public String getNotlar() {
        return notlar;
    }

    public void setNotlar(String notlar) {
        this.notlar = notlar;
    }
}
