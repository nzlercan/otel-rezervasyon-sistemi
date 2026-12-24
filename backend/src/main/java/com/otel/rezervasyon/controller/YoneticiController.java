package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.AylikRaporResponse;
import com.otel.rezervasyon.dto.EkHizmetDto;
import com.otel.rezervasyon.dto.OdaDto;
import com.otel.rezervasyon.dto.OdaTipiDto;
import com.otel.rezervasyon.dto.PersonelDto;
import com.otel.rezervasyon.dto.SezonFiyatiDto;
import com.otel.rezervasyon.service.YoneticiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Yonetici rolune ozel oda tipi, oda, sezon fiyati, personel, ek hizmet CRUD
 * ve aylik doluluk/gelir raporu uc noktalari.
 */
@RestController
@RequestMapping("/api/yonetici")
@Tag(
        name = "Yonetici Islemleri",
        description = "Oda tipi, oda, sezon fiyati, personel, ek hizmet CRUD ve aylik doluluk/gelir raporlamasi"
)
public class YoneticiController {

    private final YoneticiService yoneticiService;

    public YoneticiController(YoneticiService yoneticiService) {
        this.yoneticiService = yoneticiService;
    }

    // -------------------------------------------------------------------------
    // Oda Tipleri CRUD
    // -------------------------------------------------------------------------

    @GetMapping("/oda-tipleri")
    @Operation(summary = "Tum oda tiplerini listele")
    public ResponseEntity<List<OdaTipiDto>> odaTipleriniListele() {
        return ResponseEntity.ok(yoneticiService.odaTipleriniListele());
    }

    @PostMapping("/oda-tipleri")
    @Operation(summary = "Yeni oda tipi olustur")
    public ResponseEntity<OdaTipiDto> odaTipiOlustur(@Valid @RequestBody OdaTipiDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(yoneticiService.odaTipiOlustur(request));
    }

    @PutMapping("/oda-tipleri/{id}")
    @Operation(summary = "Mevcut oda tipini guncelle")
    public ResponseEntity<OdaTipiDto> odaTipiGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody OdaTipiDto request
    ) {
        return ResponseEntity.ok(yoneticiService.odaTipiGuncelle(id, request));
    }

    @DeleteMapping("/oda-tipleri/{id}")
    @Operation(summary = "Oda tipini sil")
    public ResponseEntity<Void> odaTipiSil(@PathVariable Integer id) {
        yoneticiService.odaTipiSil(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Odalar CRUD
    // -------------------------------------------------------------------------

    @GetMapping("/odalar")
    @Operation(summary = "Tum odalari listele")
    public ResponseEntity<List<OdaDto>> odalariListele() {
        return ResponseEntity.ok(yoneticiService.odalariListele());
    }

    @PostMapping("/odalar")
    @Operation(summary = "Yeni oda olustur")
    public ResponseEntity<OdaDto> odaOlustur(@Valid @RequestBody OdaDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(yoneticiService.odaOlustur(request));
    }

    @PutMapping("/odalar/{id}")
    @Operation(summary = "Mevcut odayi guncelle")
    public ResponseEntity<OdaDto> odaGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody OdaDto request
    ) {
        return ResponseEntity.ok(yoneticiService.odaGuncelle(id, request));
    }

    @DeleteMapping("/odalar/{id}")
    @Operation(summary = "Odayi sil")
    public ResponseEntity<Void> odaSil(@PathVariable Integer id) {
        yoneticiService.odaSil(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Sezon Fiyatlari CRUD
    // -------------------------------------------------------------------------

    @GetMapping("/sezon-fiyatlari")
    @Operation(summary = "Tum sezon fiyatlarini listele")
    public ResponseEntity<List<SezonFiyatiDto>> sezonFiyatlariniListele() {
        return ResponseEntity.ok(yoneticiService.sezonFiyatlariniListele());
    }

    @PostMapping("/sezon-fiyatlari")
    @Operation(summary = "Yeni sezon fiyati tanimla")
    public ResponseEntity<SezonFiyatiDto> sezonFiyatiOlustur(@Valid @RequestBody SezonFiyatiDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(yoneticiService.sezonFiyatiOlustur(request));
    }

    @PutMapping("/sezon-fiyatlari/{id}")
    @Operation(summary = "Mevcut sezon fiyatini guncelle")
    public ResponseEntity<SezonFiyatiDto> sezonFiyatiGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody SezonFiyatiDto request
    ) {
        return ResponseEntity.ok(yoneticiService.sezonFiyatiGuncelle(id, request));
    }

    @DeleteMapping("/sezon-fiyatlari/{id}")
    @Operation(summary = "Sezon fiyatini sil")
    public ResponseEntity<Void> sezonFiyatiSil(@PathVariable Integer id) {
        yoneticiService.sezonFiyatiSil(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Personel CRUD
    // -------------------------------------------------------------------------

    @GetMapping("/personel")
    @Operation(summary = "Tum personeli listele")
    public ResponseEntity<List<PersonelDto>> personelListele() {
        return ResponseEntity.ok(yoneticiService.personelListele());
    }

    @PostMapping("/personel")
    @Operation(summary = "Yeni personel kaydi olustur")
    public ResponseEntity<PersonelDto> personelOlustur(@Valid @RequestBody PersonelDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(yoneticiService.personelOlustur(request));
    }

    @PutMapping("/personel/{id}")
    @Operation(summary = "Mevcut personel kaydini guncelle")
    public ResponseEntity<PersonelDto> personelGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody PersonelDto request
    ) {
        return ResponseEntity.ok(yoneticiService.personelGuncelle(id, request));
    }

    @DeleteMapping("/personel/{id}")
    @Operation(summary = "Personel kaydini sil")
    public ResponseEntity<Void> personelSil(@PathVariable Integer id) {
        yoneticiService.personelSil(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Ek Hizmetler CRUD
    // -------------------------------------------------------------------------

    @GetMapping("/ek-hizmetler")
    @Operation(summary = "Tum ek hizmetleri listele")
    public ResponseEntity<List<EkHizmetDto>> ekHizmetleriListele() {
        return ResponseEntity.ok(yoneticiService.ekHizmetleriListele());
    }

    @PostMapping("/ek-hizmetler")
    @Operation(summary = "Yeni ek hizmet olustur")
    public ResponseEntity<EkHizmetDto> ekHizmetOlustur(@Valid @RequestBody EkHizmetDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(yoneticiService.ekHizmetOlustur(request));
    }

    @PutMapping("/ek-hizmetler/{id}")
    @Operation(summary = "Mevcut ek hizmeti guncelle")
    public ResponseEntity<EkHizmetDto> ekHizmetGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody EkHizmetDto request
    ) {
        return ResponseEntity.ok(yoneticiService.ekHizmetGuncelle(id, request));
    }

    @DeleteMapping("/ek-hizmetler/{id}")
    @Operation(summary = "Ek hizmeti sil")
    public ResponseEntity<Void> ekHizmetSil(@PathVariable Integer id) {
        yoneticiService.ekHizmetSil(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Aylik Doluluk ve Gelir Raporu
    // -------------------------------------------------------------------------

    @GetMapping("/raporlar/aylik")
    @Operation(summary = "sp_aylik_doluluk_gelir_raporu proseduru ile aylik doluluk ve gelir raporunu getir")
    public ResponseEntity<AylikRaporResponse> aylikRaporGetir(
            @RequestParam Integer yil,
            @RequestParam Integer ay
    ) {
        return ResponseEntity.ok(yoneticiService.aylikRaporGetir(yil, ay));
    }
}
