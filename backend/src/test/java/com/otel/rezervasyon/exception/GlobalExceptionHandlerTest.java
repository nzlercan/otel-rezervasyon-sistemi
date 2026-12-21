package com.otel.rezervasyon.exception;

import com.otel.rezervasyon.dto.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldReturn404WhenResourceNotFound() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/odalar/999");

        ResponseEntity<ApiErrorResponse> response = handler.handleNotFound(
                new ResourceNotFoundException("Oda bulunamadi."),
                request
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Oda bulunamadi.", response.getBody().getMessage());
        assertEquals("/api/odalar/999", response.getBody().getPath());
    }

    @Test
    void shouldReturn400WhenBusinessRuleViolated() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/rezervasyonlar");

        ResponseEntity<ApiErrorResponse> response = handler.handleBusinessRule(
                new BusinessRuleException("Cikis tarihi giris tarihinden sonra olmalidir."),
                request
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Cikis tarihi giris tarihinden sonra olmalidir.", response.getBody().getMessage());
    }

    @Test
    void shouldReturn409WithTriggerMessageOnSqlState45000() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/rezervasyonlar");
        SQLException triggerException = new SQLException(
                "Secilen oda bu tarih araliginda zaten rezerve edilmistir.",
                "45000",
                1644
        );
        DataIntegrityViolationException wrapped = new DataIntegrityViolationException("Trigger hatasi", triggerException);

        ResponseEntity<ApiErrorResponse> response = handler.handleDatabaseException(wrapped, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Secilen oda bu tarih araliginda zaten rezerve edilmistir.", response.getBody().getMessage());
    }

    @Test
    void shouldReturn401OnBadCredentials() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");

        ResponseEntity<ApiErrorResponse> response = handler.handleAuthenticationException(
                new BadCredentialsException("Bad credentials"),
                request
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Kullanici adi veya sifre hatali.", response.getBody().getMessage());
    }

    @Test
    void shouldReturn403OnAccessDenied() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/yonetici/rapor");

        ResponseEntity<ApiErrorResponse> response = handler.handleAccessDeniedException(
                new AccessDeniedException("Forbidden"),
                request
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Bu islem icin yetkiniz bulunmamaktadir.", response.getBody().getMessage());
    }
}
