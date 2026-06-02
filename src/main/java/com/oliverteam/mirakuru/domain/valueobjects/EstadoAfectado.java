package com.oliverteam.mirakuru.domain.valueobjects;

/**
 * Objeto de Valor que representa el estado operacional de un afectado.
 *
 * Modelado como enum porque los estados son finitos y conocidos.
 * En DDD esto es un Value Object porque describe una característica
 * del afectado, no una identidad independiente.
 */
public enum EstadoAfectado {

    ACTIVO("Activo", "El individuo sigue siendo una amenaza activa en campo"),
    NEUTRALIZADO("Neutralizado", "El individuo fue contenido por el equipo"),
    EN_TRATAMIENTO("En tratamiento", "Recibiendo antídoto o atención médica"),
    DESAPARECIDO("Desaparecido", "Ubicación desconocida, requiere rastreo"),
    FALLECIDO("Fallecido", "Sin signos vitales confirmados por el equipo");

    private final String etiqueta;
    private final String descripcion;

    EstadoAfectado(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Regla de negocio: solo los ACTIVOS y DESAPARECIDOS son amenazas vigentes.
     */
    public boolean esAmenazaVigente() {
        return this == ACTIVO || this == DESAPARECIDO;
    }
}
