package com.oliverteam.mirakuru.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object que representa el identificador único de un Afectado.
 *
 * En DDD, la identidad de una entidad se modela explícitamente.
 * Usar un UUID tipado en vez de un Long/String genérico tiene varias ventajas:
 * - Mayor expresividad semántica: AfectadoId vs Long (¿qué Long exactamente?)
 * - Protege contra errores de mezclar IDs de distintas entidades.
 * - La generación del ID vive en el dominio, no en infraestructura.
 *
 * Principio aplicado: DIP - el dominio no depende de cómo la infraestructura genera IDs.
 */
public class AfectadoId {

    private final String valor;

    public AfectadoId(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El ID del afectado no puede ser vacío");
        }
        this.valor = valor;
    }

    /**
     * Factory method para crear un nuevo ID único.
     * Encapsula la estrategia de generación dentro del Value Object.
     */
    public static AfectadoId nuevo() {
        return new AfectadoId(UUID.randomUUID().toString());
    }

    public String getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AfectadoId)) return false;
        AfectadoId that = (AfectadoId) o;
        return Objects.equals(valor, that.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return valor;
    }
}
