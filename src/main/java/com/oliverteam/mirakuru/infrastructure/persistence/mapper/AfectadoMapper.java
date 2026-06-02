package com.oliverteam.mirakuru.infrastructure.persistence.mapper;

import com.oliverteam.mirakuru.domain.model.Afectado;
import com.oliverteam.mirakuru.domain.valueobjects.AfectadoId;
import com.oliverteam.mirakuru.domain.valueobjects.EstadoAfectado;
import com.oliverteam.mirakuru.domain.valueobjects.NivelRiesgo;
import com.oliverteam.mirakuru.domain.valueobjects.Ubicacion;
import com.oliverteam.mirakuru.infrastructure.persistence.entity.AfectadoEntidad;
import org.springframework.stereotype.Component;

/**
 * Mapper de infraestructura: convierte entre la entidad de dominio y la entidad JPA.
 *
 * Por qué es necesario este mapper:
 * - La entidad JPA (AfectadoEntidad) tiene anotaciones de persistencia.
 * - La entidad de dominio (Afectado) tiene lógica de negocio y es inmutable.
 * - Si usáramos la misma clase para ambos, violaríamos SRP y acoplaríamos
 *   el dominio a JPA, rompiendo la Arquitectura Hexagonal.
 *
 * Principio SRP: este componente solo hace conversión de datos, nada más.
 */
@Component
public class AfectadoMapper {

    /**
     * Convierte la entidad JPA a entidad de dominio.
     * Usa el método reconstruir() del dominio para evitar validaciones de creación.
     */
    public Afectado toDominio(AfectadoEntidad entidad) {
        AfectadoId id = new AfectadoId(entidad.getId());

        NivelRiesgo nivelRiesgo = NivelRiesgo.valueOf(entidad.getNivelRiesgo());
        EstadoAfectado estado = EstadoAfectado.valueOf(entidad.getEstado());

        Ubicacion ubicacion = new Ubicacion(
                entidad.getSector(),
                entidad.getCiudad(),
                entidad.getLatitud(),
                entidad.getLongitud()
        );

        return Afectado.reconstruir(
                id,
                entidad.getNombre(),
                entidad.getAlias(),
                entidad.getEdadAproximada(),
                nivelRiesgo,
                estado,
                ubicacion,
                entidad.getDescripcionFisica(),
                entidad.getDosisEstimadas(),
                entidad.getFechaDeteccion(),
                entidad.getFechaUltimaActualizacion()
        );
    }

    /**
     * Convierte la entidad de dominio a entidad JPA.
     * Aplana los Value Objects a columnas simples.
     */
    public AfectadoEntidad toEntidad(Afectado dominio) {
        AfectadoEntidad entidad = new AfectadoEntidad();
        entidad.setId(dominio.getId().getValor());
        entidad.setNombre(dominio.getNombre());
        entidad.setAlias(dominio.getAlias());
        entidad.setEdadAproximada(dominio.getEdadAproximada());
        entidad.setNivelRiesgo(dominio.getNivelRiesgo().name());
        entidad.setEstado(dominio.getEstado().name());
        entidad.setSector(dominio.getUltimaUbicacionConocida().getSector());
        entidad.setCiudad(dominio.getUltimaUbicacionConocida().getCiudad());
        entidad.setLatitud(dominio.getUltimaUbicacionConocida().getLatitud());
        entidad.setLongitud(dominio.getUltimaUbicacionConocida().getLongitud());
        entidad.setDescripcionFisica(dominio.getDescripcionFisica());
        entidad.setDosisEstimadas(dominio.getDosisEstimadas());
        entidad.setFechaDeteccion(dominio.getFechaDeteccion());
        entidad.setFechaUltimaActualizacion(dominio.getFechaUltimaActualizacion());
        return entidad;
    }
}
