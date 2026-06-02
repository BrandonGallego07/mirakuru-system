package com.oliverteam.mirakuru.infrastructure.rest.dto;

import jakarta.validation.constraints.*;

/**
 * DTO de entrada para actualización via PUT.
 * Similar al de registro, pero semánticamente diferente:
 * aquí se espera que el recurso ya exista.
 */
public record ActualizarAfectadoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombre,

        String alias,

        @Min(0) @Max(120)
        int edadAproximada,

        @NotBlank(message = "El nivel de riesgo es obligatorio")
        String nivelRiesgo,

        @NotBlank(message = "El sector es obligatorio")
        String sector,

        @NotBlank(message = "La ciudad es obligatoria")
        String ciudad,

        @DecimalMin("-90.0") @DecimalMax("90.0")
        double latitud,

        @DecimalMin("-180.0") @DecimalMax("180.0")
        double longitud,

        @Size(max = 500)
        String descripcionFisica,

        @Min(0)
        int dosisEstimadas
) {}
