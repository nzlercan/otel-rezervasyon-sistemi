package com.otel.rezervasyon.entity;

import com.otel.rezervasyon.entity.enums.RezervasyonDurum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rezervasyon")
public class Rezervasyon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "misafir_id", nullable = false)
    private Misafir misafir;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @Column(name = "giris_tarihi", nullable = false)
    private LocalDate girisTarihi;

    @Column(name = "cikis_tarihi", nullable = false)
    private LocalDate cikisTarihi;

    @Column(name = "kisi_sayisi", nullable = false)
    private Integer kisiSayisi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, columnDefinition = "ENUM('BEKLEMEDE', 'ONAYLI', 'IPTAL', 'TAMAMLANDI')")
    private RezervasyonDurum durum = RezervasyonDurum.ONAYLI;

    @Column(name = "toplam_tahmini_tutar", precision = 10, scale = 2)
    private BigDecimal toplamTahminiTutar;

    @Column(name = "olusturma_tarihi", nullable = false, insertable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    public Rezervasyon() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Misafir getMisafir() {
        return misafir;
    }

    public void setMisafir(Misafir misafir) {
        this.misafir = misafir;
    }

    public Oda getOda() {
        return oda;
    }

    public void setOda(Oda oda) {
        this.oda = oda;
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

    public RezervasyonDurum getDurum() {
        return durum;
    }

    public void setDurum(RezervasyonDurum durum) {
        this.durum = durum;
    }

    public BigDecimal getToplamTahminiTutar() {
        return toplamTahminiTutar;
    }

    public void setToplamTahminiTutar(BigDecimal toplamTahminiTutar) {
        this.toplamTahminiTutar = toplamTahminiTutar;
    }

    public LocalDateTime getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(LocalDateTime olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }
}
