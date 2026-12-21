package com.otel.rezervasyon.entity;

import com.otel.rezervasyon.entity.enums.TemizlikDurum;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "temizlik_kaydi")
public class TemizlikKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(name = "temizlik_tarihi", nullable = false)
    private LocalDateTime temizlikTarihi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, columnDefinition = "ENUM('BEKLIYOR', 'DEVAM_EDIYOR', 'TAMAMLANDI')")
    private TemizlikDurum durum = TemizlikDurum.TAMAMLANDI;

    @Column(name = "notlar", length = 255)
    private String notlar;

    public TemizlikKaydi() {
    }

    @PrePersist
    public void prePersist() {
        if (temizlikTarihi == null) {
            temizlikTarihi = LocalDateTime.now();
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Oda getOda() {
        return oda;
    }

    public void setOda(Oda oda) {
        this.oda = oda;
    }

    public Personel getPersonel() {
        return personel;
    }

    public void setPersonel(Personel personel) {
        this.personel = personel;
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
