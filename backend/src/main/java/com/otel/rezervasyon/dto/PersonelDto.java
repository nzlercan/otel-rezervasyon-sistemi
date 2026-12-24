package com.otel.rezervasyon.dto;

import com.otel.rezervasyon.entity.enums.PersonelGorev;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class PersonelDto {

    private Integer id;

    @NotBlank(message = "Personel adi bos olamaz.")
    @Size(max = 60, message = "Ad en fazla 60 karakter olabilir.")
    private String ad;

    @NotBlank(message = "Personel soyadi bos olamaz.")
    @Size(max = 60, message = "Soyad en fazla 60 karakter olabilir.")
    private String soyad;

    @NotNull(message = "Personel gorevi zorunludur.")
    private PersonelGorev gorev;

    @Size(max = 20, message = "Telefon numarasi en fazla 20 karakter olabilir.")
    private String telefon;

    @NotBlank(message = "E-posta adresi bos olamaz.")
    @Email(message = "Gecerli bir e-posta adresi giriniz.")
    @Size(max = 120, message = "E-posta en fazla 120 karakter olabilir.")
    private String eposta;

    @NotNull(message = "Ise giris tarihi zorunludur.")
    private LocalDate iseGirisTarihi;

    private Boolean aktif;

    public PersonelDto() {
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
