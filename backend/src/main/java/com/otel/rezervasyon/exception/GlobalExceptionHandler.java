package com.otel.rezervasyon.exception;

import com.otel.rezervasyon.dto.ApiErrorResponse;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tum REST uc noktalarindan firlatilan hatalari standart JSON formatina donusturur.
 * MySQL trigger (SQLSTATE 45000) ve veritabani kisit ihlallerini anlamli HTTP kodlarina cevirir.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ApiErrorResponse body = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Gonderilen istek verilerinde dogrulama hatasi bulundu.",
                request.getRequestURI(),
                fieldErrors
        );
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessRule(
            BusinessRuleException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Kullanici adi veya sifre hatali.", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.FORBIDDEN, "Bu islem icin yetkiniz bulunmamaktadir.", request);
    }

    @ExceptionHandler({
            DataIntegrityViolationException.class,
            JpaSystemException.class,
            PersistenceException.class,
            SQLException.class
    })
    public ResponseEntity<ApiErrorResponse> handleDatabaseException(
            Exception ex,
            HttpServletRequest request
    ) {
        SQLException sqlEx = findSqlException(ex);
        if (sqlEx != null) {
            if ("45000".equals(sqlEx.getSQLState())) {
                return buildResponse(HttpStatus.CONFLICT, sqlEx.getMessage(), request);
            }
            if (sqlEx.getErrorCode() == 1062) {
                return buildResponse(HttpStatus.CONFLICT, "Bu kayit sistemde zaten mevcut (benzersiz alan ihlali).", request);
            }
            if (sqlEx.getErrorCode() == 3819) {
                return buildResponse(HttpStatus.BAD_REQUEST, "Veritabani CHECK kisiti ihlal edildi: " + sqlEx.getMessage(), request);
            }
            if (sqlEx.getErrorCode() == 1451 || sqlEx.getErrorCode() == 1452) {
                return buildResponse(HttpStatus.CONFLICT, "Iliskili kayit bulundugu veya gecersiz referans verildigi icin islem engellendi.", request);
            }
        }

        return buildResponse(
                HttpStatus.CONFLICT,
                "Veritabani butunluk veya is kurali kisiti ihlal edildi.",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Beklenmeyen bir sunucu hatasi olustu.",
                request
        );
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        ApiErrorResponse body = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                null
        );
        return ResponseEntity.status(status).body(body);
    }

    private SQLException findSqlException(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof SQLException sqlException) {
                return sqlException;
            }
            current = current.getCause();
        }
        return null;
    }
}
