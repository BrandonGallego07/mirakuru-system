package com.oliverteam.mirakuru.application.dto;

/**
 * Comando para registrar un nuevo afectado.
 *
 * En CQRS (patrón aplicado parcialmente aquí), un "comando" es una intención
 * de modificar el estado del sistema. No es una entidad ni un Value Object del dominio:
 * es un DTO (Data Transfer Object) de la capa de aplicación.
 *
 * Separar comandos de entidades de dominio sigue el principio SRP:
 * - El comando solo carga los datos de entrada.
 * - La entidad Afectado solo carga el estado y comportamiento de dominio.
 */
public record RegistrarAfectadoComando(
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
