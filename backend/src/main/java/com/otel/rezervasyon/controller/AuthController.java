package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.AuthLoginRequest;
import com.otel.rezervasyon.dto.AuthRegisterRequest;
import com.otel.rezervasyon.dto.AuthResponse;
import com.otel.rezervasyon.security.CustomUserDetails;
import com.otel.rezervasyon.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kimlik dogrulama (giris, misafir kaydi ve aktif oturum bilgisi) uc noktalari.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Kimlik Dogrulama", description = "JWT giris, misafir kaydi ve oturum kontrol islemleri")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Kullanici adi ve sifre ile giris yapip JWT token al")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Yeni misafir ve MISAFIR rollu kullanici hesabi olustur")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody AuthRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Bearer JWT ile oturum acan kullanicinin rol ve kimlik bilgisini getir")
    public ResponseEntity<AuthResponse> currentUser(@AuthenticationPrincipal CustomUserDetails userDetails) {
        AuthResponse response = new AuthResponse(
                null,
                "Bearer",
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getRol(),
                userDetails.getMisafirId(),
                userDetails.getPersonelId()
        );
        return ResponseEntity.ok(response);
    }
}
