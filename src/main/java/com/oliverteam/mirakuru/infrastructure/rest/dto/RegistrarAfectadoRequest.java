package com.oliverteam.mirakuru.infrastructure.rest.dto;

import jakarta.validation.constraints.*;

/**
 * DTO de entrada para la API REST.
 *
 * Separado del comando de aplicación por una razón:
 * - Este DTO tiene anotaciones de validación de Jakarta (@NotBlank, @Min, etc.)
 *   que son dependencias de infraestructura web.
 * - El comando de aplicación es limpio de infraestructura.
 * - Si en el futuro la API cambia su formato de entrada, solo cambia este DTO.
 */
public record RegistrarAfectadoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        String alias,

        @Min(value = 0, message = "La edad no puede ser negativa")
        @Max(value = 120, message = "La edad estimada no parece válida")
        int edadAproximada,

        @NotBlank(message = "El nivel de riesgo es obligatorio (BAJO, MEDIO, ALTO, CRITICO)")
        String nivelRiesgo,

        @NotBlank(message = "El sector es obligatorio")
        String sector,

        @NotBlank(message = "La ciudad es obligatoria")
        String ciudad,

        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
        double latitud,

        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
        double longitud,

        @Size(max = 500, message = "La descripción física no puede superar 500 caracteres")
        String descripcionFisica,

        @Min(value = 0, message = "Las dosis estimadas no pueden ser negativas")
        int dosisEstimadas
) {}
