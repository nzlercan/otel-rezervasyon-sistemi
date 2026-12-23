package com.otel.rezervasyon.dto;

import com.otel.rezervasyon.entity.enums.OdemeTuru;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CheckOutRequest {

    private BigDecimal tutar;

    @NotNull(message = "Odeme turu zorunludur.")
    private OdemeTuru odemeTuru;

    @Size(max = 255, message = "Aciklama en fazla 255 karakter olabilir.")
    private String aciklama;

    public CheckOutRequest() {
    }

    public BigDecimal getTutar() {
        return tutar;
    }

    public void setTutar(BigDecimal tutar) {
        this.tutar = tutar;
    }

    public OdemeTuru getOdemeTuru() {
        return odemeTuru;
    }

    public void setOdemeTuru(OdemeTuru odemeTuru) {
        this.odemeTuru = odemeTuru;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
