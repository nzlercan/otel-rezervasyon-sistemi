package com.otel.rezervasyon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "konaklama")
public class Konaklama {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rezervasyon_id", nullable = false, unique = true)
    private Rezervasyon rezervasyon;

    @Column(name = "gercek_giris_zamani", nullable = false)
    private LocalDateTime gercekGirisZamani;

    @Column(name = "gercek_cikis_zamani")
    private LocalDateTime gercekCikisZamani;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(name = "notlar", length = 255)
    private String notlar;

    public Konaklama() {
    }

    @PrePersist
    public void prePersist() {
        if (gercekGirisZamani == null) {
            gercekGirisZamani = LocalDateTime.now();
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Rezervasyon getRezervasyon() {
        return rezervasyon;
    }

    public void setRezervasyon(Rezervasyon rezervasyon) {
        this.rezervasyon = rezervasyon;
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

    public Personel getPersonel() {
        return personel;
    }

    public void setPersonel(Personel personel) {
        this.personel = personel;
    }

    public String getNotlar() {
        return notlar;
    }

    public void setNotlar(String notlar) {
        this.notlar = notlar;
    }
}
