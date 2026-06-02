package com.oliverteam.mirakuru.domain.valueobjects;

/**
 * Objeto de Valor que representa el nivel de riesgo de un individuo afectado.
 *
 * Por qué es un Value Object y no una entidad:
 * - No tiene identidad propia, su valor ES su identidad.
 * - Es inmutable: el nivel no cambia, lo que cambia es la clasificación del afectado.
 * - Puede compararse por valor directamente.
 *
 * Principio SOLID aplicado: Open/Closed - si se necesita un nuevo nivel,
 * se agrega sin modificar la lógica existente de clasificación.
 */
public enum NivelRiesgo {

    BAJO("Bajo", "Comportamiento alterado leve, aún controlable sin confrontación directa"),
    MEDIO("Medio", "Agresividad moderada, requiere intervención táctica del equipo"),
    ALTO("Alto", "Fuerza aumentada severa, peligro inminente para civiles"),
    CRITICO("Crítico", "Mirakuru en fase terminal, amenaza masiva inmediata");

    private final String etiqueta;
    private final String descripcion;

    NivelRiesgo(String etiqueta, String descripcion) {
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
     * Determina si este nivel es mayor o igual que otro.
     * Útil para reglas de negocio como: "si el riesgo >= ALTO, priorizar misión".
     */
    public boolean esMayorOIgualQue(NivelRiesgo otro) {
        return this.ordinal() >= otro.ordinal();
    }
}
