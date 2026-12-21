package com.otel.rezervasyon.security;

import com.otel.rezervasyon.entity.enums.KullaniciRol;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "OtelRezervasyonSistemi2026GuvenliJwtImzaAnahtariEnAz256BitUzunlukta";

    @Test
    void shouldGenerateAndValidateTokenWithRole() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600000L);
        CustomUserDetails user = new CustomUserDetails(
                1,
                "yonetici",
                "hash",
                KullaniciRol.YONETICI,
                null,
                1,
                true
        );

        String token = jwtService.generateToken(user);

        assertEquals("yonetici", jwtService.extractUsername(token));
        assertEquals("YONETICI", jwtService.extractRole(token));
        assertTrue(jwtService.isTokenValid(token, user));

        CustomUserDetails otherUser = new CustomUserDetails(
                2,
                "resepsiyon1",
                "hash",
                KullaniciRol.RESEPSIYON,
                null,
                2,
                true
        );
        assertFalse(jwtService.isTokenValid(token, otherUser));
    }

    @Test
    void shouldMatchSeedDemoPasswordHash() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String seedHash = "$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.";

        assertTrue(encoder.matches("123456", seedHash));
    }
}
