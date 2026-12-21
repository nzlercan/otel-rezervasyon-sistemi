package com.otel.rezervasyon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "konaklama_hizmeti")
public class KonaklamaHizmeti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ek_hizmet_id", nullable = false)
    private EkHizmet ekHizmet;

    @Column(name = "adet", nullable = false)
    private Integer adet = 1;

    @Column(name = "birim_fiyat_anlik", nullable = false, precision = 10, scale = 2)
    private BigDecimal birimFiyatAnlik;

    @Column(name = "tarih", nullable = false)
    private LocalDateTime tarih;

    public KonaklamaHizmeti() {
    }

    @PrePersist
    public void prePersist() {
        if (tarih == null) {
            tarih = LocalDateTime.now();
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Konaklama getKonaklama() {
        return konaklama;
    }

    public void setKonaklama(Konaklama konaklama) {
        this.konaklama = konaklama;
    }

    public EkHizmet getEkHizmet() {
        return ekHizmet;
    }

    public void setEkHizmet(EkHizmet ekHizmet) {
        this.ekHizmet = ekHizmet;
    }

    public Integer getAdet() {
        return adet;
    }

    public void setAdet(Integer adet) {
        this.adet = adet;
    }

    public BigDecimal getBirimFiyatAnlik() {
        return birimFiyatAnlik;
    }

    public void setBirimFiyatAnlik(BigDecimal birimFiyatAnlik) {
        this.birimFiyatAnlik = birimFiyatAnlik;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }
}
