package com.oliverteam.mirakuru;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación Mirakuru Tracking System.
 *
 * "No podemos seguir reaccionando. Necesitamos anticiparnos."
 *                                              — Felicity Smoak
 *
 * Arquitectura implementada:
 * ┌─────────────────────────────────────────────────────────┐
 * │                    INFRAESTRUCTURA                       │
 * │  ┌─────────────┐              ┌────────────────────┐    │
 * │  │ REST (HTTP) │              │  JPA / H2 (BD)     │    │
 * │  │  Controller │              │  Repositorio JPA   │    │
 * │  └──────┬──────┘              └────────┬───────────┘    │
 * │         │                              │                 │
 * │  ┌──────▼──────────────────────────────▼───────────┐   │
 * │  │              APLICACIÓN (Casos de Uso)           │   │
 * │  │         AfectadoServicioAplicacion               │   │
 * │  └──────────────────────┬───────────────────────────┘   │
 * │                         │                               │
 * │  ┌──────────────────────▼───────────────────────────┐   │
 * │  │                    DOMINIO                        │   │
 * │  │  Afectado | NivelRiesgo | Ubicacion | Puertos    │   │
 * │  └───────────────────────────────────────────────────┘   │
 * └─────────────────────────────────────────────────────────┘
 */
@SpringBootApplication
public class MirakuruSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(MirakuruSystemApplication.class, args);
    }
}
