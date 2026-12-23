package com.otel.rezervasyon.dto;

import com.otel.rezervasyon.entity.enums.OdaDurum;
import com.otel.rezervasyon.entity.enums.TemizlikDurum;

import java.time.LocalDateTime;

public class TemizlikKaydiResponse {

    private Integer id;
    private Integer odaId;
    private String odaNo;
    private OdaDurum odaDurumu;
    private Integer personelId;
    private String personelAdSoyad;
    private LocalDateTime temizlikTarihi;
    private TemizlikDurum durum;
    private String notlar;

    public TemizlikKaydiResponse() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public OdaDurum getOdaDurumu() {
        return odaDurumu;
    }

    public void setOdaDurumu(OdaDurum odaDurumu) {
        this.odaDurumu = odaDurumu;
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

    public LocalDateTime getTemizlikTarihi() {
        return temizlikTarihi;
    }

    public void setTemizlikTarihi(LocalDateTime temizlikTarihi) {
        this.temizlikTarihi = temizlikTarihi;
    }

    public TemizlikDurum getDurum() {
        return durum;
    }

    public void setDurum(TemizlikDurum durum) {
        this.durum = durum;
    }

    public String getNotlar() {
        return notlar;
    }

    public void setNotlar(String notlar) {
        this.notlar = notlar;
    }
}
