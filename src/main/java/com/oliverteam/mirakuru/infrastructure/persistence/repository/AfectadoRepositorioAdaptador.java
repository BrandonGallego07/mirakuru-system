package com.oliverteam.mirakuru.infrastructure.persistence.repository;

import com.oliverteam.mirakuru.domain.model.Afectado;
import com.oliverteam.mirakuru.domain.ports.AfectadoRepositorioPuerto;
import com.oliverteam.mirakuru.domain.valueobjects.AfectadoId;
import com.oliverteam.mirakuru.domain.valueobjects.NivelRiesgo;
import com.oliverteam.mirakuru.infrastructure.persistence.entity.AfectadoEntidad;
import com.oliverteam.mirakuru.infrastructure.persistence.mapper.AfectadoMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Adaptador de Repositorio — implementación del puerto de salida usando JPA.
 *
 * Este es el ADAPTADOR SECUNDARIO de la Arquitectura Hexagonal.
 * Implementa el contrato definido por el dominio (AfectadoRepositorioPuerto)
 * usando la tecnología de infraestructura elegida (Spring Data JPA + H2).
 *
 * Flujo: Dominio → Puerto (interfaz) → Adaptador (esta clase) → JPA → BD
 *
 * Si Felicity decide cambiar a MongoDB mañana:
 * 1. Se crea AfectadoRepositorioMongoAdaptador implements AfectadoRepositorioPuerto
 * 2. Se cambia el @Bean en configuración
 * 3. El dominio y los casos de uso NO CAMBIAN NADA
 *
 * Así de poderosa es la Arquitectura Hexagonal.
 */
@Component
public class AfectadoRepositorioAdaptador implements AfectadoRepositorioPuerto {

    private final AfectadoJpaRepository jpaRepository;
    private final AfectadoMapper mapper;

    public AfectadoRepositorioAdaptador(AfectadoJpaRepository jpaRepository,
                                         AfectadoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Afectado guardar(Afectado afectado) {
        AfectadoEntidad entidad = mapper.toEntidad(afectado);
        AfectadoEntidad guardada = jpaRepository.save(entidad);
        return mapper.toDominio(guardada);
    }

    @Override
    public Optional<Afectado> buscarPorId(AfectadoId id) {
        return jpaRepository.findById(id.getValor())
                .map(mapper::toDominio);
    }

    @Override
    public List<Afectado> buscarTodos() {
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDominio)
                .collect(Collectors.toList());
    }

    @Override
    public List<Afectado> buscarAmenazasActivas() {
        return jpaRepository.findAmenazasActivas()
                .stream()
                .map(mapper::toDominio)
                .collect(Collectors.toList());
    }

    @Override
    public List<Afectado> buscarPorNivelRiesgo(NivelRiesgo nivel) {
        return jpaRepository.findByNivelRiesgo(nivel.name())
                .stream()
                .map(mapper::toDominio)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existePorId(AfectadoId id) {
        return jpaRepository.existsById(id.getValor());
    }
}
