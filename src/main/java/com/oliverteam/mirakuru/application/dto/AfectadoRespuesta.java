package com.oliverteam.mirakuru.application.dto;

import java.time.LocalDateTime;

/**
 * DTO de salida que representa la información de un afectado hacia el exterior.
 *
 * Principio DIP: las capas externas (REST, reportes) dependen de este DTO,
 * no de la entidad de dominio directamente. Así el dominio puede cambiar
 * internamente sin romper la API.
 *
 * Se usa record de Java para inmutabilidad y concisión — el estado de una
 * respuesta no debe mutar después de crearse.
 */
public record AfectadoRespuesta(
        String id,
        String nombre,
        String alias,
        int edadAproximada,
        String nivelRiesgo,
        String descripcionNivelRiesgo,
        String estado,
        String descripcionEstado,
        String sector,
        String ciudad,
        double latitud,
        double longitud,
        String descripcionFisica,
        int dosisEstimadas,
        boolean esPrioritario,
        LocalDateTime fechaDeteccion,
        LocalDateTime fechaUltimaActualizacion
) {}
