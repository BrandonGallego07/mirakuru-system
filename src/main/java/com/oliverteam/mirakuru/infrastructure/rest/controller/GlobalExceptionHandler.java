package com.oliverteam.mirakuru.infrastructure.rest.controller;

import com.oliverteam.mirakuru.domain.exceptions.AfectadoException;
import com.oliverteam.mirakuru.domain.exceptions.AfectadoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones — Adaptador de la capa REST.
 *
 * Centraliza la traducción de excepciones de dominio a respuestas HTTP.
 * Esto evita que la lógica de manejo de errores quede dispersa en cada controlador.
 *
 * Principio SRP: este componente solo maneja cómo se presentan los errores en HTTP.
 * Principio OCP: para agregar el manejo de una nueva excepción, solo se agrega
 * un nuevo método @ExceptionHandler sin modificar los existentes.
 *
 * Importante: el dominio lanza excepciones de dominio (AfectadoException),
 * y ESTA clase las convierte a respuestas HTTP. El dominio no sabe nada de HTTP.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja el caso de afectado no encontrado → 404
     */
    @ExceptionHandler(AfectadoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleNoEncontrado(AfectadoNoEncontradoException ex) {
        return crearRespuestaError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Maneja violaciones de reglas de negocio del dominio → 422 Unprocessable Entity
     * (422 es más apropiado que 400 para errores de lógica de negocio)
     */
    @ExceptionHandler(AfectadoException.class)
    public ResponseEntity<Map<String, Object>> handleDomainException(AfectadoException ex) {
        return crearRespuestaError(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    /**
     * Maneja errores de argumento inválido (ej: nivel de riesgo desconocido) → 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return crearRespuestaError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Maneja errores de validación de Jakarta (@NotBlank, @Min, etc.) → 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidacion(MethodArgumentNotValidException ex) {
        String errores = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return crearRespuestaError(HttpStatus.BAD_REQUEST, "Validación fallida: " + errores);
    }

    private ResponseEntity<Map<String, Object>> crearRespuestaError(HttpStatus status, String mensaje) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("mensaje", mensaje);
        return ResponseEntity.status(status).body(body);
    }
}
