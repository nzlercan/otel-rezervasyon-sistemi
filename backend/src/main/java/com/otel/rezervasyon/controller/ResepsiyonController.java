package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.CheckInRequest;
import com.otel.rezervasyon.dto.CheckOutRequest;
import com.otel.rezervasyon.dto.CheckOutResponse;
import com.otel.rezervasyon.dto.GunlukGirisCikisDto;
import com.otel.rezervasyon.dto.KonaklamaHizmetEkleRequest;
import com.otel.rezervasyon.dto.KonaklamaHizmetResponse;
import com.otel.rezervasyon.dto.KonaklamaResponse;
import com.otel.rezervasyon.dto.OdaDurumTemizlikDto;
import com.otel.rezervasyon.dto.TemizlikKaydiCreateRequest;
import com.otel.rezervasyon.dto.TemizlikKaydiResponse;
import com.otel.rezervasyon.security.CustomUserDetails;
import com.otel.rezervasyon.service.ResepsiyonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Resepsiyon gorunumleri, check-in, ek hizmet, temizlik ve check-out uc noktalari.
 */
@RestController
@RequestMapping("/api/resepsiyon")
@Tag(
        name = "Resepsiyon Operasyonlari",
        description = "Gunluk giris/cikis, oda durumlari, check-in, ek hizmet, temizlik ve check-out islemleri"
)
public class ResepsiyonController {

    private final ResepsiyonService resepsiyonService;

    public ResepsiyonController(ResepsiyonService resepsiyonService) {
        this.resepsiyonService = resepsiyonService;
    }

    @GetMapping("/gunluk-giris-cikis")
    @Operation(summary = "vw_gunluk_giris_cikis gorunumunden bugunun beklenen giris ve cikislarini listele")
    public ResponseEntity<List<GunlukGirisCikisDto>> gunlukGirisCikis() {
        return ResponseEntity.ok(resepsiyonService.gunlukGirisCikisListele());
    }

    @GetMapping("/oda-durumlari")
    @Operation(summary = "vw_oda_durum_temizlik gorunumunden oda durumlari ve son temizlik bilgilerini listele")
    public ResponseEntity<List<OdaDurumTemizlikDto>> odaDurumlari() {
        return ResponseEntity.ok(resepsiyonService.odaDurumlariListele());
    }

    @PostMapping("/check-in")
    @Operation(summary = "Onayli rezervasyon icin check-in kaydi olustur")
    public ResponseEntity<KonaklamaResponse> checkIn(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CheckInRequest request
    ) {
        KonaklamaResponse response = resepsiyonService.checkInYap(currentUser, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/konaklamalar/{konaklamaId}/hizmetler")
    @Operation(summary = "Aktif konaklamaya ek hizmet ekle ve anlik fiyati kaydet")
    public ResponseEntity<KonaklamaHizmetResponse> ekHizmetEkle(
            @PathVariable Integer konaklamaId,
            @Valid @RequestBody KonaklamaHizmetEkleRequest request
    ) {
        KonaklamaHizmetResponse response = resepsiyonService.ekHizmetEkle(konaklamaId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/temizlik")
    @Operation(summary = "Oda temizlik kaydi olustur ve tamamlandiysa odayi BOS durumuna al")
    public ResponseEntity<TemizlikKaydiResponse> temizlikKaydiOlustur(
            @Valid @RequestBody TemizlikKaydiCreateRequest request
    ) {
        TemizlikKaydiResponse response = resepsiyonService.temizlikKaydiOlustur(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/konaklamalar/{konaklamaId}/check-out")
    @Operation(summary = "Konaklama check-out islemini, odeme kaydini ve fatura e-postasini atomik olarak calistir")
    public ResponseEntity<CheckOutResponse> checkOut(
            @PathVariable Integer konaklamaId,
            @Valid @RequestBody CheckOutRequest request
    ) {
        return ResponseEntity.ok(resepsiyonService.checkOutYap(konaklamaId, request));
    }
}
