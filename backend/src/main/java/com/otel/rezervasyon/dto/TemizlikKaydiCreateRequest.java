package com.otel.rezervasyon.dto;

import com.otel.rezervasyon.entity.enums.TemizlikDurum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TemizlikKaydiCreateRequest {

    @NotNull(message = "Oda secimi zorunludur.")
    private Integer odaId;

    @NotNull(message = "Personel secimi zorunludur.")
    private Integer personelId;

    private TemizlikDurum durum = TemizlikDurum.TAMAMLANDI;

    @Size(max = 255, message = "Notlar en fazla 255 karakter olabilir.")
    private String notlar;

    public TemizlikKaydiCreateRequest() {
    }

    public Integer getOdaId() {
        return odaId;
    }

    public void setOdaId(Integer odaId) {
        this.odaId = odaId;
    }

    public Integer getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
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
