package com.oliverteam.mirakuru.infrastructure.rest.controller;

import com.oliverteam.mirakuru.application.dto.ActualizarAfectadoComando;
import com.oliverteam.mirakuru.application.dto.AfectadoRespuesta;
import com.oliverteam.mirakuru.application.dto.RegistrarAfectadoComando;
import com.oliverteam.mirakuru.application.usecases.AfectadoServicioAplicacion;
import com.oliverteam.mirakuru.infrastructure.rest.dto.ActualizarAfectadoRequest;
import com.oliverteam.mirakuru.infrastructure.rest.dto.RegistrarAfectadoRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST — Adaptador Primario de la Arquitectura Hexagonal.
 *
 * Este es el punto de entrada HTTP al sistema. Su responsabilidad es:
 * 1. Recibir peticiones HTTP.
 * 2. Validar el formato de los datos de entrada.
 * 3. Convertir los DTOs REST en comandos de aplicación.
 * 4. Delegar al servicio de aplicación.
 * 5. Devolver la respuesta HTTP apropiada.
 *
 * LO QUE NO HACE:
 * - No implementa lógica de negocio (eso es el dominio).
 * - No accede directamente a la base de datos.
 * - No conoce detalles de JPA ni de cómo se almacena la información.
 *
 * Principio SRP: solo se ocupa de traducir HTTP ↔ comandos de aplicación.
 * Principio DIP: depende de AfectadoServicioAplicacion (no de implementaciones concretas).
 */
@RestController
@RequestMapping("/api/afectados")
public class AfectadoController {

    private final AfectadoServicioAplicacion servicioAplicacion;

    public AfectadoController(AfectadoServicioAplicacion servicioAplicacion) {
        this.servicioAplicacion = servicioAplicacion;
    }

    /**
     * POST /api/afectados
     * Registra un nuevo individuo afectado por Mirakuru.
     * Retorna 201 Created con la información del afectado registrado.
     */
    @PostMapping
    public ResponseEntity<AfectadoRespuesta> registrarAfectado(
            @Valid @RequestBody RegistrarAfectadoRequest request) {

        // Convierte el DTO REST al comando de aplicación
        RegistrarAfectadoComando comando = new RegistrarAfectadoComando(
                request.nombre(),
                request.alias(),
                request.edadAproximada(),
                request.nivelRiesgo(),
                request.sector(),
                request.ciudad(),
                request.latitud(),
                request.longitud(),
                request.descripcionFisica(),
                request.dosisEstimadas()
        );

        AfectadoRespuesta respuesta = servicioAplicacion.registrarAfectado(comando);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    /**
     * GET /api/afectados/{id}
     * Consulta la información de un afectado específico por su ID.
     * Retorna 200 OK o 404 si no existe (manejado por el GlobalExceptionHandler).
     */
    @GetMapping("/{id}")
    public ResponseEntity<AfectadoRespuesta> consultarAfectado(@PathVariable String id) {
        AfectadoRespuesta respuesta = servicioAplicacion.consultarAfectado(id);
        return ResponseEntity.ok(respuesta);
    }

    /**
     * GET /api/afectados
     * Obtiene el listado completo de afectados registrados.
     * Retorna 200 OK con lista (puede ser vacía si no hay registros).
     */
    @GetMapping
    public ResponseEntity<List<AfectadoRespuesta>> consultarTodos() {
        List<AfectadoRespuesta> respuesta = servicioAplicacion.consultarTodos();
        return ResponseEntity.ok(respuesta);
    }

    /**
     * PUT /api/afectados/{id}
     * Actualiza la información de un afectado existente.
     * Retorna 200 OK con la información actualizada o 404 si no existe.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AfectadoRespuesta> actualizarAfectado(
            @PathVariable String id,
            @Valid @RequestBody ActualizarAfectadoRequest request) {

        ActualizarAfectadoComando comando = new ActualizarAfectadoComando(
                request.nombre(),
                request.alias(),
                request.edadAproximada(),
                request.nivelRiesgo(),
                request.sector(),
                request.ciudad(),
                request.latitud(),
                request.longitud(),
                request.descripcionFisica(),
                request.dosisEstimadas()
        );

        AfectadoRespuesta respuesta = servicioAplicacion.actualizarAfectado(id, comando);
        return ResponseEntity.ok(respuesta);
    }

    /**
     * GET /api/afectados/amenazas-activas
     * Endpoint adicional: retorna solo las amenazas vigentes (ACTIVO o DESAPARECIDO).
     * Útil para el equipo en campo para saber qué objetivos siguen activos.
     */
    @GetMapping("/amenazas-activas")
    public ResponseEntity<List<AfectadoRespuesta>> consultarAmenazasActivas() {
        List<AfectadoRespuesta> respuesta = servicioAplicacion.consultarAmenazasActivas();
        return ResponseEntity.ok(respuesta);
    }
}
