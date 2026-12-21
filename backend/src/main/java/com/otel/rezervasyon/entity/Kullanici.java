package com.otel.rezervasyon.entity;

import com.otel.rezervasyon.entity.enums.KullaniciRol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "kullanici")
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "kullanici_adi", nullable = false, unique = true, length = 80)
    private String kullaniciAdi;

    @Column(name = "sifre_hash", nullable = false, length = 255)
    private String sifreHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, columnDefinition = "ENUM('MISAFIR', 'RESEPSIYON', 'YONETICI')")
    private KullaniciRol rol;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "misafir_id", unique = true)
    private Misafir misafir;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "personel_id", unique = true)
    private Personel personel;

    @Column(name = "aktif", nullable = false, columnDefinition = "TINYINT(1)")
    private Boolean aktif = Boolean.TRUE;

    @Column(name = "olusturma_tarihi", nullable = false, insertable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    public Kullanici() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public void setSifreHash(String sifreHash) {
        this.sifreHash = sifreHash;
    }

    public KullaniciRol getRol() {
        return rol;
    }

    public void setRol(KullaniciRol rol) {
        this.rol = rol;
    }

    public Misafir getMisafir() {
        return misafir;
    }

    public void setMisafir(Misafir misafir) {
        this.misafir = misafir;
    }

    public Personel getPersonel() {
        return personel;
    }

    public void setPersonel(Personel personel) {
        this.personel = personel;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }

    public LocalDateTime getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(LocalDateTime olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }
}
