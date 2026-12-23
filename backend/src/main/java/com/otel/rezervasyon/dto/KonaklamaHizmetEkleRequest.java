package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class KonaklamaHizmetEkleRequest {

    @NotNull(message = "Ek hizmet secimi zorunludur.")
    private Integer ekHizmetId;

    @NotNull(message = "Adet zorunludur.")
    @Min(value = 1, message = "Adet en az 1 olmalidir.")
    private Integer adet;

    public KonaklamaHizmetEkleRequest() {
    }

    public Integer getEkHizmetId() {
        return ekHizmetId;
    }

    public void setEkHizmetId(Integer ekHizmetId) {
        this.ekHizmetId = ekHizmetId;
    }

    public Integer getAdet() {
        return adet;
    }

    public void setAdet(Integer adet) {
        this.adet = adet;
    }
}
