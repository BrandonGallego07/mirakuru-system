package com.oliverteam.mirakuru.infrastructure.persistence.repository;

import com.oliverteam.mirakuru.infrastructure.persistence.entity.AfectadoEntidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring Data JPA — detalle de infraestructura.
 *
 * Esta interfaz es un ADAPTADOR de Spring que implementa la persistencia.
 * El dominio NUNCA ve esta interfaz directamente; solo ve AfectadoRepositorioPuerto.
 *
 * El adaptador real (AfectadoRepositorioAdaptador) usa esta interfaz
 * y la envuelve para cumplir el contrato del puerto de dominio.
 */
@Repository
public interface AfectadoJpaRepository extends JpaRepository<AfectadoEntidad, String> {

    /**
     * Busca afectados cuyo estado indique que son amenazas vigentes.
     * Los estados 'ACTIVO' y 'DESAPARECIDO' son amenazas vigentes.
     */
    @Query("SELECT a FROM AfectadoEntidad a WHERE a.estado IN ('ACTIVO', 'DESAPARECIDO')")
    List<AfectadoEntidad> findAmenazasActivas();

    /**
     * Filtra por nivel de riesgo específico.
     */
    List<AfectadoEntidad> findByNivelRiesgo(String nivelRiesgo);
}
