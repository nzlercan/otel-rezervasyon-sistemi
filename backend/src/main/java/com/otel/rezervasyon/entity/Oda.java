package com.otel.rezervasyon.entity;

import com.otel.rezervasyon.entity.enums.OdaDurum;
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

@Entity
@Table(name = "oda")
public class Oda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "oda_no", nullable = false, unique = true, length = 10)
    private String odaNo;

    @Column(name = "kat", nullable = false)
    private Integer kat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_tipi_id", nullable = false)
    private OdaTipi odaTipi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, columnDefinition = "ENUM('BOS', 'DOLU', 'TEMIZLIKTE', 'BAKIMDA')")
    private OdaDurum durum = OdaDurum.BOS;

    public Oda() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public Integer getKat() {
        return kat;
    }

    public void setKat(Integer kat) {
        this.kat = kat;
    }

    public OdaTipi getOdaTipi() {
        return odaTipi;
    }

    public void setOdaTipi(OdaTipi odaTipi) {
        this.odaTipi = odaTipi;
    }

    public OdaDurum getDurum() {
        return durum;
    }

    public void setDurum(OdaDurum durum) {
        this.durum = durum;
    }
}
