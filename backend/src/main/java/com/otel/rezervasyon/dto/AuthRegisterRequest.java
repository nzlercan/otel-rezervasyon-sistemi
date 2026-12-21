package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class AuthRegisterRequest {

    @NotBlank(message = "Kullanici adi bos olamaz.")
    @Size(min = 3, max = 80, message = "Kullanici adi 3 ile 80 karakter arasinda olmalidir.")
    private String kullaniciAdi;

    @NotBlank(message = "Sifre bos olamaz.")
    @Size(min = 6, max = 100, message = "Sifre en az 6 karakter olmalidir.")
    private String sifre;

    @NotBlank(message = "Ad alani bos olamaz.")
    @Size(max = 60, message = "Ad en fazla 60 karakter olabilir.")
    private String ad;

    @NotBlank(message = "Soyad alani bos olamaz.")
    @Size(max = 60, message = "Soyad en fazla 60 karakter olabilir.")
    private String soyad;

    @NotBlank(message = "TC veya pasaport numarasi bos olamaz.")
    @Size(max = 20, message = "TC veya pasaport numarasi en fazla 20 karakter olabilir.")
    private String tcPasaportNo;

    @NotBlank(message = "Telefon numarasi bos olamaz.")
    @Size(max = 20, message = "Telefon numarasi en fazla 20 karakter olabilir.")
    private String telefon;

    @NotBlank(message = "E-posta adresi bos olamaz.")
    @Email(message = "Gecerli bir e-posta adresi giriniz.")
    @Size(max = 120, message = "E-posta en fazla 120 karakter olabilir.")
    private String eposta;

    private LocalDate dogumTarihi;

    public AuthRegisterRequest() {
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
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

    public String getTcPasaportNo() {
        return tcPasaportNo;
    }

    public void setTcPasaportNo(String tcPasaportNo) {
        this.tcPasaportNo = tcPasaportNo;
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

    public LocalDate getDogumTarihi() {
        return dogumTarihi;
    }

    public void setDogumTarihi(LocalDate dogumTarihi) {
        this.dogumTarihi = dogumTarihi;
    }
}
