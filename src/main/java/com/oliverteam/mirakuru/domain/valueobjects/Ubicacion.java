package com.oliverteam.mirakuru.domain.valueobjects;

import java.util.Objects;

/**
 * Objeto de Valor que representa la ubicación geográfica de un afectado.
 *
 * Por qué es un Value Object:
 * - No necesita identidad propia. Dos ubicaciones con las mismas coordenadas
 *   son la misma ubicación.
 * - Es inmutable: si cambia la ubicación, se crea una nueva instancia.
 * - Encapsula la validación de los datos de ubicación.
 *
 * Principio SRP: esta clase solo sabe sobre ubicación, nada más.
 */
public class Ubicacion {

    private final String sector;
    private final String ciudad;
    private final double latitud;
    private final double longitud;

    public Ubicacion(String sector, String ciudad, double latitud, double longitud) {
        validar(sector, ciudad, latitud, longitud);
        this.sector = sector;
        this.ciudad = ciudad;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    private void validar(String sector, String ciudad, double latitud, double longitud) {
        if (sector == null || sector.isBlank()) {
            throw new IllegalArgumentException("El sector no puede estar vacío");
        }
        if (ciudad == null || ciudad.isBlank()) {
            throw new IllegalArgumentException("La ciudad no puede estar vacía");
        }
        if (latitud < -90 || latitud > 90) {
            throw new IllegalArgumentException("Latitud inválida: " + latitud);
        }
        if (longitud < -180 || longitud > 180) {
            throw new IllegalArgumentException("Longitud inválida: " + longitud);
        }
    }

    public String getSector() { return sector; }
    public String getCiudad() { return ciudad; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }

    /**
     * Value Objects se comparan por valor, no por referencia.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ubicacion)) return false;
        Ubicacion u = (Ubicacion) o;
        return Double.compare(u.latitud, latitud) == 0
                && Double.compare(u.longitud, longitud) == 0
                && Objects.equals(sector, u.sector)
                && Objects.equals(ciudad, u.ciudad);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sector, ciudad, latitud, longitud);
    }

    @Override
    public String toString() {
        return String.format("Sector: %s, Ciudad: %s [%.4f, %.4f]", sector, ciudad, latitud, longitud);
    }
}
