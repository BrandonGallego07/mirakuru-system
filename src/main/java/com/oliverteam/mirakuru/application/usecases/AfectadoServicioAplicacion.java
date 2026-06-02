package com.oliverteam.mirakuru.application.usecases;

import com.oliverteam.mirakuru.application.dto.ActualizarAfectadoComando;
import com.oliverteam.mirakuru.application.dto.AfectadoRespuesta;
import com.oliverteam.mirakuru.application.dto.RegistrarAfectadoComando;
import com.oliverteam.mirakuru.domain.exceptions.AfectadoNoEncontradoException;
import com.oliverteam.mirakuru.domain.model.Afectado;
import com.oliverteam.mirakuru.domain.ports.AfectadoRepositorioPuerto;
import com.oliverteam.mirakuru.domain.valueobjects.AfectadoId;
import com.oliverteam.mirakuru.domain.valueobjects.NivelRiesgo;
import com.oliverteam.mirakuru.domain.valueobjects.Ubicacion;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de Aplicación — Casos de Uso del sistema.
 *
 * En Arquitectura Hexagonal, este es el PUERTO DE ENTRADA (Inbound Port).
 * Orquesta el flujo entre la capa de presentación (REST) y el dominio.
 *
 * Responsabilidades:
 * 1. Recibir comandos/queries de la capa REST.
 * 2. Transformar DTOs en objetos de dominio.
 * 3. Delegar la lógica de negocio al dominio (entidades y servicios de dominio).
 * 4. Persistir via el puerto de repositorio.
 * 5. Retornar DTOs de respuesta.
 *
 * Lo que NO hace este servicio:
 * - No implementa reglas de negocio (eso es del dominio).
 * - No sabe nada de HTTP, JSON, o bases de datos.
 *
 * Principio DIP: depende del puerto (interfaz), no de la implementación JPA.
 * Principio SRP: solo orquesta casos de uso de afectados.
 */
@Service
public class AfectadoServicioAplicacion {

    private final AfectadoRepositorioPuerto repositorio;

    /**
     * Inyección por constructor — mejor práctica para testabilidad.
     * Si inyectamos la interfaz (puerto), podemos sustituir la implementación
     * en tests sin tocar el servicio.
     */
    public AfectadoServicioAplicacion(AfectadoRepositorioPuerto repositorio) {
        this.repositorio = repositorio;
    }

    // =========================================================================
    // CASO DE USO: Registrar un afectado
    // =========================================================================

    public AfectadoRespuesta registrarAfectado(RegistrarAfectadoComando comando) {
        NivelRiesgo nivelRiesgo = parsearNivelRiesgo(comando.nivelRiesgo());

        Ubicacion ubicacion = new Ubicacion(
                comando.sector(),
                comando.ciudad(),
                comando.latitud(),
                comando.longitud()
        );

        // Delega la creación al factory method del dominio — respeta la encapsulación
        Afectado nuevo = Afectado.registrar(
                comando.nombre(),
                comando.alias(),
                comando.edadAproximada(),
                nivelRiesgo,
                ubicacion,
                comando.descripcionFisica(),
                comando.dosisEstimadas()
        );

        Afectado guardado = repositorio.guardar(nuevo);
        return mapearARespuesta(guardado);
    }

    // =========================================================================
    // CASO DE USO: Consultar un afectado por ID
    // =========================================================================

    public AfectadoRespuesta consultarAfectado(String id) {
        AfectadoId afectadoId = new AfectadoId(id);

        Afectado afectado = repositorio.buscarPorId(afectadoId)
                .orElseThrow(() -> new AfectadoNoEncontradoException(id));

        return mapearARespuesta(afectado);
    }

    // =========================================================================
    // CASO DE USO: Consultar todos los afectados
    // =========================================================================

    public List<AfectadoRespuesta> consultarTodos() {
        return repositorio.buscarTodos()
                .stream()
                .map(this::mapearARespuesta)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // CASO DE USO: Actualizar información de un afectado
    // =========================================================================

    public AfectadoRespuesta actualizarAfectado(String id, ActualizarAfectadoComando comando) {
        AfectadoId afectadoId = new AfectadoId(id);

        Afectado afectado = repositorio.buscarPorId(afectadoId)
                .orElseThrow(() -> new AfectadoNoEncontradoException(id));

        // Actualizar información básica via comportamiento de dominio
        afectado.actualizarInformacion(
                comando.nombre(),
                comando.alias(),
                comando.edadAproximada(),
                comando.descripcionFisica(),
                comando.dosisEstimadas()
        );

        // Actualizar ubicación si viene en el comando
        Ubicacion nuevaUbicacion = new Ubicacion(
                comando.sector(),
                comando.ciudad(),
                comando.latitud(),
                comando.longitud()
        );
        afectado.actualizarUbicacion(nuevaUbicacion);

        // Escalar riesgo si el nuevo nivel es mayor
        NivelRiesgo nuevoNivel = parsearNivelRiesgo(comando.nivelRiesgo());
        if (nuevoNivel.esMayorOIgualQue(afectado.getNivelRiesgo())) {
            afectado.escalarRiesgo(nuevoNivel);
        }

        Afectado actualizado = repositorio.guardar(afectado);
        return mapearARespuesta(actualizado);
    }

    // =========================================================================
    // CASO DE USO: Consultar solo amenazas activas (endpoint adicional útil)
    // =========================================================================

    public List<AfectadoRespuesta> consultarAmenazasActivas() {
        return repositorio.buscarAmenazasActivas()
                .stream()
                .map(this::mapearARespuesta)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // MAPEO interno: dominio → DTO de respuesta
    // (Podría extraerse a un AfectadoMapper, pero para un parcial está limpio aquí)
    // =========================================================================

    private AfectadoRespuesta mapearARespuesta(Afectado a) {
        return new AfectadoRespuesta(
                a.getId().getValor(),
                a.getNombre(),
                a.getAlias(),
                a.getEdadAproximada(),
                a.getNivelRiesgo().name(),
                a.getNivelRiesgo().getDescripcion(),
                a.getEstado().name(),
                a.getEstado().getDescripcion(),
                a.getUltimaUbicacionConocida().getSector(),
                a.getUltimaUbicacionConocida().getCiudad(),
                a.getUltimaUbicacionConocida().getLatitud(),
                a.getUltimaUbicacionConocida().getLongitud(),
                a.getDescripcionFisica(),
                a.getDosisEstimadas(),
                a.esPrioritario(),
                a.getFechaDeteccion(),
                a.getFechaUltimaActualizacion()
        );
    }

    private NivelRiesgo parsearNivelRiesgo(String nivel) {
        try {
            return NivelRiesgo.valueOf(nivel.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Nivel de riesgo inválido: '" + nivel + "'. Valores válidos: BAJO, MEDIO, ALTO, CRITICO"
            );
        }
    }
}
