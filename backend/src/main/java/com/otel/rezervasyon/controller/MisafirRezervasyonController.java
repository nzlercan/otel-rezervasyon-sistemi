package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.OdaDto;
import com.otel.rezervasyon.dto.RezervasyonCreateRequest;
import com.otel.rezervasyon.dto.RezervasyonResponse;
import com.otel.rezervasyon.security.CustomUserDetails;
import com.otel.rezervasyon.service.MisafirRezervasyonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Misafir bos oda arama, rezervasyon olusturma, listeleme ve iptal uc noktalari.
 */
@RestController
@RequestMapping("/api/misafir")
@Tag(
        name = "Misafir Rezervasyon",
        description = "Misafir bos oda arama, rezervasyon olusturma, listeleme ve iptal islemleri"
)
public class MisafirRezervasyonController {

    private final MisafirRezervasyonService misafirRezervasyonService;

    public MisafirRezervasyonController(MisafirRezervasyonService misafirRezervasyonService) {
        this.misafirRezervasyonService = misafirRezervasyonService;
    }

    @GetMapping("/bos-odalar")
    @Operation(summary = "Tarih araligi ve opsiyonel oda tipi filtresine gore musait odalari listele")
    public ResponseEntity<List<OdaDto>> bosOdalariAra(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate girisTarihi,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikisTarihi,
            @RequestParam(required = false) Integer odaTipiId
    ) {
        return ResponseEntity.ok(misafirRezervasyonService.bosOdalariAra(girisTarihi, cikisTarihi, odaTipiId));
    }

    @PostMapping("/rezervasyonlar")
    @Operation(summary = "Oturum acan misafir icin yeni rezervasyon olustur")
    public ResponseEntity<RezervasyonResponse> rezervasyonOlustur(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody RezervasyonCreateRequest request
    ) {
        RezervasyonResponse response = misafirRezervasyonService.rezervasyonOlustur(currentUser, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/rezervasyonlar")
    @Operation(summary = "Oturum acan misafirin kendi rezervasyonlarini listele")
    public ResponseEntity<List<RezervasyonResponse>> kendiRezervasyonlarim(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.ok(misafirRezervasyonService.kendiRezervasyonlarim(currentUser));
    }

    @PutMapping("/rezervasyonlar/{id}/iptal")
    @Operation(summary = "Oturum acan misafirin kendi aktif rezervasyonunu iptal et")
    public ResponseEntity<RezervasyonResponse> rezervasyonIptalEt(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Integer id
    ) {
        return ResponseEntity.ok(misafirRezervasyonService.rezervasyonIptalEt(currentUser, id));
    }
}
