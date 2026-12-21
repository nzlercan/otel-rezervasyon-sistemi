package com.otel.rezervasyon.entity;

import com.otel.rezervasyon.entity.enums.IslemTuru;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "islem_log")
public class IslemLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tablo_adi", nullable = false, length = 50)
    private String tabloAdi;

    @Enumerated(EnumType.STRING)
    @Column(name = "islem_turu", nullable = false, columnDefinition = "ENUM('INSERT', 'UPDATE', 'DELETE')")
    private IslemTuru islemTuru;

    @Column(name = "kayit_id", nullable = false)
    private Integer kayitId;

    @Column(name = "eski_deger", columnDefinition = "TEXT")
    private String eskiDeger;

    @Column(name = "yeni_deger", columnDefinition = "TEXT")
    private String yeniDeger;

    @Column(name = "islem_zamani", nullable = false, insertable = false, updatable = false)
    private LocalDateTime islemZamani;

    public IslemLog() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTabloAdi() {
        return tabloAdi;
    }

    public void setTabloAdi(String tabloAdi) {
        this.tabloAdi = tabloAdi;
    }

    public IslemTuru getIslemTuru() {
        return islemTuru;
    }

    public void setIslemTuru(IslemTuru islemTuru) {
        this.islemTuru = islemTuru;
    }

    public Integer getKayitId() {
        return kayitId;
    }

    public void setKayitId(Integer kayitId) {
        this.kayitId = kayitId;
    }

    public String getEskiDeger() {
        return eskiDeger;
    }

    public void setEskiDeger(String eskiDeger) {
        this.eskiDeger = eskiDeger;
    }

    public String getYeniDeger() {
        return yeniDeger;
    }

    public void setYeniDeger(String yeniDeger) {
        this.yeniDeger = yeniDeger;
    }

    public LocalDateTime getIslemZamani() {
        return islemZamani;
    }

    public void setIslemZamani(LocalDateTime islemZamani) {
        this.islemZamani = islemZamani;
    }
}
