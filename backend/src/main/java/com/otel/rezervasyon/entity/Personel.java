package com.otel.rezervasyon.entity;

import com.otel.rezervasyon.entity.enums.PersonelGorev;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "personel")
public class Personel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ad", nullable = false, length = 60)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 60)
    private String soyad;

    @Enumerated(EnumType.STRING)
    @Column(name = "gorev", nullable = false, columnDefinition = "ENUM('RESEPSIYON', 'KAT_GOREVLISI', 'YONETICI')")
    private PersonelGorev gorev;

    @Column(name = "telefon", length = 20)
    private String telefon;

    @Column(name = "eposta", nullable = false, unique = true, length = 120)
    private String eposta;

    @Column(name = "ise_giris_tarihi", nullable = false)
    private LocalDate iseGirisTarihi;

    @Column(name = "aktif", nullable = false, columnDefinition = "TINYINT(1)")
    private Boolean aktif = Boolean.TRUE;

    public Personel() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public PersonelGorev getGorev() {
        return gorev;
    }

    public void setGorev(PersonelGorev gorev) {
        this.gorev = gorev;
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

    public LocalDate getIseGirisTarihi() {
        return iseGirisTarihi;
    }

    public void setIseGirisTarihi(LocalDate iseGirisTarihi) {
        this.iseGirisTarihi = iseGirisTarihi;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }
}
