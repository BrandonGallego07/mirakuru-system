package com.oliverteam.mirakuru.domain.ports;

import com.oliverteam.mirakuru.domain.model.Afectado;
import com.oliverteam.mirakuru.domain.valueobjects.AfectadoId;
import com.oliverteam.mirakuru.domain.valueobjects.NivelRiesgo;

import java.util.List;
import java.util.Optional;

/**
 * PUERTO DE SALIDA (Outbound Port / Secondary Port) — Arquitectura Hexagonal.
 *
 * Esta interfaz es la definición de lo que el DOMINIO necesita del mundo exterior
 * para persistir y recuperar Afectados. El dominio define el contrato; la
 * infraestructura lo implementa.
 *
 * Por qué es fundamental en Arquitectura Hexagonal:
 * - El dominio nunca sabe si los datos vienen de SQL, MongoDB, un archivo o un microservicio.
 * - Si mañana Felicity decide cambiar de H2 a PostgreSQL, solo cambia el adaptador,
 *   no el dominio.
 *
 * Principio DIP (Dependency Inversion): el dominio depende de esta ABSTRACCIÓN,
 * no de una implementación concreta como JpaRepository.
 *
 * Principio ISP (Interface Segregation): esta interfaz solo expone lo que el
 * dominio necesita. No hereda de interfaces genéricas con métodos innecesarios.
 */
public interface AfectadoRepositorioPuerto {

    /**
     * Persiste un afectado nuevo o actualiza uno existente.
     */
    Afectado guardar(Afectado afectado);

    /**
     * Busca un afectado por su ID único.
     * Retorna Optional para obligar al llamador a manejar el caso de "no encontrado".
     */
    Optional<Afectado> buscarPorId(AfectadoId id);

    /**
     * Retorna todos los afectados registrados en el sistema.
     */
    List<Afectado> buscarTodos();

    /**
     * Retorna solo los afectados que siguen siendo amenazas activas.
     */
    List<Afectado> buscarAmenazasActivas();

    /**
     * Filtra afectados por nivel de riesgo.
     * Útil para priorizar misiones.
     */
    List<Afectado> buscarPorNivelRiesgo(NivelRiesgo nivel);

    /**
     * Verifica si existe un afectado con ese ID.
     */
    boolean existePorId(AfectadoId id);
}
