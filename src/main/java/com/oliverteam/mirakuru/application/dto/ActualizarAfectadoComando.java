package com.oliverteam.mirakuru.application.dto;

/**
 * Comando para actualizar la información de un afectado existente.
 *
 * Nótese que el ID no está en el comando: es un parámetro del caso de uso,
 * no parte del payload. Esto refleja mejor la semántica REST
 * (el ID va en la URL, no en el body).
 */
public record ActualizarAfectadoComando(
        String nombre,
        String alias,
        int edadAproximada,
        String nivelRiesgo,
        String sector,
        String ciudad,
        double latitud,
        double longitud,
        String descripcionFisica,
        int dosisEstimadas
) {}
