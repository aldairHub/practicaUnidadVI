package org.uteq.backend.security;

import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.uteq.backend.dto.ApiResponse;

import java.util.*;

/**
 * Captura todas las excepciones y devuelve un JSON consistente.
 * Colocado en el paquete security porque controla lo que
 * el cliente puede y no puede ver sobre los errores internos.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 400 — Validaciones de @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidacion(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getAllErrors().forEach(e -> {
            errores.put(((FieldError) e).getField(), e.getDefaultMessage());
        });
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, "Error de validación", errores));
    }

    // 404 / 409 — Errores de negocio lanzados con RuntimeException
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntime(RuntimeException ex) {
        HttpStatus status = ex.getMessage().contains("no encontrado")
                ? HttpStatus.NOT_FOUND
                : HttpStatus.CONFLICT;
        return ResponseEntity.status(status)
                .body(ApiResponse.error(ex.getMessage()));
    }

    // 500 — Cualquier otro error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error interno del servidor"));
    }
}
