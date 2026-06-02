package com.oliverteam.mirakuru.domain.services;

import com.oliverteam.mirakuru.domain.model.Afectado;
import com.oliverteam.mirakuru.domain.valueobjects.NivelRiesgo;

/**
 * Servicio de Dominio: lógica de negocio que NO pertenece naturalmente a una sola entidad.
 *
 * ¿Por qué es un servicio de dominio y no un método de Afectado?
 * - La clasificación del riesgo puede involucrar múltiples factores externos
 *   (inteligencia del campo, patrones de comportamiento, historial de dosis).
 * - Si pusiera toda esta lógica en Afectado, violaría SRP al mezclar
 *   el estado del afectado con algoritmos de clasificación.
 * - La lógica puede evolucionar independientemente de la entidad.
 *
 * Principios SOLID aplicados:
 * - SRP: solo se ocupa de clasificar el riesgo.
 * - OCP: se puede extender con nuevos criterios sin modificar la entidad Afectado.
 *
 * Nota: los servicios de dominio son stateless (sin estado propio).
 */
public class ClasificadorRiesgoServicio {

    /**
     * Clasifica el nivel de riesgo de un individuo basado en los criterios del dominio.
     *
     * Reglas de negocio:
     * - 3+ dosis = CRÍTICO siempre (el suero ha saturado el organismo)
     * - 2 dosis y ya fue visto como agresor = ALTO
     * - 1 dosis y comportamiento alterado = MEDIO
     * - Exposición indirecta o dosis mínima = BAJO
     *
     * @param dosisEstimadas cantidad de dosis de Mirakuru recibidas
     * @param comportamientoAgresor si se ha registrado comportamiento agresor
     * @param exposicionConfirmada si la exposición al suero está confirmada
     * @return el nivel de riesgo calculado por las reglas del dominio
     */
    public NivelRiesgo clasificar(int dosisEstimadas, boolean comportamientoAgresor,
                                   boolean exposicionConfirmada) {
        if (!exposicionConfirmada) {
            return NivelRiesgo.BAJO;
        }

        if (dosisEstimadas >= 3) {
            return NivelRiesgo.CRITICO;
        }

        if (dosisEstimadas == 2 && comportamientoAgresor) {
            return NivelRiesgo.ALTO;
        }

        if (dosisEstimadas == 2) {
            return NivelRiesgo.MEDIO;
        }

        if (dosisEstimadas == 1 && comportamientoAgresor) {
            return NivelRiesgo.MEDIO;
        }

        return NivelRiesgo.BAJO;
    }

    /**
     * Determina si un afectado debe ser objetivo de misión prioritaria.
     *
     * Regla de negocio: prioritario si es ALTO o CRÍTICO y sigue siendo amenaza.
     * Esta lógica también podría estar en Afectado.esPrioritario(),
     * pero al tenerla aquí se puede reutilizar con múltiples afectados sin
     * necesidad de instanciar la entidad completa.
     */
    public boolean esObjetivoPrioritario(Afectado afectado) {
        return afectado.esPrioritario();
    }
}
