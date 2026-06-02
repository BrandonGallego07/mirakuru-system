package com.oliverteam.mirakuru.domain.model;

import com.oliverteam.mirakuru.domain.valueobjects.AfectadoId;
import com.oliverteam.mirakuru.domain.valueobjects.EstadoAfectado;
import com.oliverteam.mirakuru.domain.valueobjects.NivelRiesgo;
import com.oliverteam.mirakuru.domain.valueobjects.Ubicacion;
import com.oliverteam.mirakuru.domain.exceptions.AfectadoException;

import java.time.LocalDateTime;

/**
 * Entidad principal del dominio: Afectado por el suero Mirakuru.
 *
 * Es el AGGREGATE ROOT del bounded context de rastreo de amenazas.
 * Toda modificación al estado de un afectado DEBE pasar por esta clase,
 * garantizando que las invariantes del dominio siempre se cumplan.
 *
 * Principios DDD aplicados:
 * - Entidad con identidad propia (AfectadoId).
 * - Aggregate Root: es el punto de entrada único para modificar el agregado.
 * - Encapsula las reglas de negocio del dominio.
 * - Los Value Objects (NivelRiesgo, Ubicacion, EstadoAfectado) son inmutables.
 *
 * Principios SOLID aplicados:
 * - SRP: solo modela la lógica de negocio de un afectado, nada de infraestructura.
 * - OCP: se pueden agregar comportamientos sin modificar la entidad base.
 */
public class Afectado {

    private final AfectadoId id;
    private String nombre;
    private String alias;
    private int edadAproximada;
    private NivelRiesgo nivelRiesgo;
    private EstadoAfectado estado;
    private Ubicacion ultimaUbicacionConocida;
    private String descripcionFisica;
    private int dosisEstimadas;           // Cuántas dosis de Mirakuru se estima que recibió
    private LocalDateTime fechaDeteccion;
    private LocalDateTime fechaUltimaActualizacion;

    /**
     * Constructor privado. La creación de un afectado pasa por el factory method
     * para garantizar que el objeto nace en un estado válido.
     */
    private Afectado(AfectadoId id, String nombre, String alias, int edadAproximada,
                     NivelRiesgo nivelRiesgo, Ubicacion ubicacion, String descripcionFisica,
                     int dosisEstimadas) {
        this.id = id;
        this.nombre = nombre;
        this.alias = alias;
        this.edadAproximada = edadAproximada;
        this.nivelRiesgo = nivelRiesgo;
        this.estado = EstadoAfectado.ACTIVO; // Todo afectado registrado empieza ACTIVO
        this.ultimaUbicacionConocida = ubicacion;
        this.descripcionFisica = descripcionFisica;
        this.dosisEstimadas = dosisEstimadas;
        this.fechaDeteccion = LocalDateTime.now();
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }

    /**
     * Factory Method del dominio para registrar un nuevo afectado.
     * Centraliza la validación de invariantes al momento de la creación.
     *
     * Esto sigue el principio de que el dominio es responsable de su propia consistencia.
     */
    public static Afectado registrar(String nombre, String alias, int edadAproximada,
                                      NivelRiesgo nivelRiesgo, Ubicacion ubicacion,
                                      String descripcionFisica, int dosisEstimadas) {
        validarDatosBasicos(nombre, edadAproximada, dosisEstimadas);

        AfectadoId id = AfectadoId.nuevo();
        return new Afectado(id, nombre, alias, edadAproximada, nivelRiesgo,
                            ubicacion, descripcionFisica, dosisEstimadas);
    }

    /**
     * Reconstruye un afectado desde persistencia (usado por el mapper de infraestructura).
     * Diferente al factory method de creación: no genera nuevo ID, no pisa la fecha.
     */
    public static Afectado reconstruir(AfectadoId id, String nombre, String alias,
                                        int edadAproximada, NivelRiesgo nivelRiesgo,
                                        EstadoAfectado estado, Ubicacion ubicacion,
                                        String descripcionFisica, int dosisEstimadas,
                                        LocalDateTime fechaDeteccion, LocalDateTime fechaUltimaActualizacion) {
        Afectado a = new Afectado(id, nombre, alias, edadAproximada, nivelRiesgo,
                                   ubicacion, descripcionFisica, dosisEstimadas);
        a.estado = estado;
        a.fechaDeteccion = fechaDeteccion;
        a.fechaUltimaActualizacion = fechaUltimaActualizacion;
        return a;
    }

    // =========================================================================
    // COMPORTAMIENTOS DEL DOMINIO
    // Las reglas de negocio viven aquí, NO en los servicios ni en los controladores
    // =========================================================================

    /**
     * Regla de negocio: aumentar el nivel de riesgo.
     * No se puede bajar el nivel directamente; para eso existe neutralizar().
     * Esto previene que alguien clasifique mal un CRÍTICO como BAJO.
     */
    public void escalarRiesgo(NivelRiesgo nuevoNivel) {
        if (!nuevoNivel.esMayorOIgualQue(this.nivelRiesgo)) {
            throw new AfectadoException(
                "No se puede escalar a un nivel menor. Nivel actual: " + this.nivelRiesgo +
                ". Nivel propuesto: " + nuevoNivel
            );
        }
        this.nivelRiesgo = nuevoNivel;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }

    /**
     * Regla de negocio: actualizar la ubicación conocida.
     * Solo tiene sentido si el afectado sigue siendo una amenaza vigente.
     */
    public void actualizarUbicacion(Ubicacion nuevaUbicacion) {
        if (!this.estado.esAmenazaVigente()) {
            throw new AfectadoException(
                "No se puede actualizar la ubicación de un afectado en estado: " + this.estado.getEtiqueta()
            );
        }
        this.ultimaUbicacionConocida = nuevaUbicacion;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }

    /**
     * Regla de negocio: neutralizar al afectado.
     * Solo se puede neutralizar si estaba ACTIVO o DESAPARECIDO.
     */
    public void neutralizar() {
        if (!this.estado.esAmenazaVigente()) {
            throw new AfectadoException(
                "El afectado ya fue neutralizado o no es una amenaza activa. Estado: " + this.estado.getEtiqueta()
            );
        }
        this.estado = EstadoAfectado.NEUTRALIZADO;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }

    /**
     * Regla de negocio: marcar como desaparecido.
     */
    public void marcarComoDesaparecido() {
        if (this.estado != EstadoAfectado.ACTIVO) {
            throw new AfectadoException(
                "Solo se puede marcar como desaparecido un afectado ACTIVO. Estado actual: " + this.estado.getEtiqueta()
            );
        }
        this.estado = EstadoAfectado.DESAPARECIDO;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }

    /**
     * Actualiza la información general del afectado.
     * Se usa para correcciones de datos de campo.
     */
    public void actualizarInformacion(String nombre, String alias, int edadAproximada,
                                       String descripcionFisica, int dosisEstimadas) {
        validarDatosBasicos(nombre, edadAproximada, dosisEstimadas);
        this.nombre = nombre;
        this.alias = alias;
        this.edadAproximada = edadAproximada;
        this.descripcionFisica = descripcionFisica;
        this.dosisEstimadas = dosisEstimadas;
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }

    // =========================================================================
    // VALIDACIONES INTERNAS
    // =========================================================================

    private static void validarDatosBasicos(String nombre, int edad, int dosis) {
        if (nombre == null || nombre.isBlank()) {
            throw new AfectadoException("El nombre del afectado no puede estar vacío");
        }
        if (edad < 0 || edad > 120) {
            throw new AfectadoException("La edad estimada no es válida: " + edad);
        }
        if (dosis < 0) {
            throw new AfectadoException("Las dosis estimadas no pueden ser negativas");
        }
    }

    // =========================================================================
    // GETTERS (solo lectura — inmutabilidad hacia afuera)
    // =========================================================================

    public AfectadoId getId() { return id; }
    public String getNombre() { return nombre; }
    public String getAlias() { return alias; }
    public int getEdadAproximada() { return edadAproximada; }
    public NivelRiesgo getNivelRiesgo() { return nivelRiesgo; }
    public EstadoAfectado getEstado() { return estado; }
    public Ubicacion getUltimaUbicacionConocida() { return ultimaUbicacionConocida; }
    public String getDescripcionFisica() { return descripcionFisica; }
    public int getDosisEstimadas() { return dosisEstimadas; }
    public LocalDateTime getFechaDeteccion() { return fechaDeteccion; }
    public LocalDateTime getFechaUltimaActualizacion() { return fechaUltimaActualizacion; }

    /**
     * Utilidad de dominio: ¿es esta una amenaza prioritaria?
     * Regla de negocio: prioritario = ALTO o CRÍTICO y sigue siendo una amenaza vigente.
     */
    public boolean esPrioritario() {
        return this.nivelRiesgo.esMayorOIgualQue(NivelRiesgo.ALTO) && this.estado.esAmenazaVigente();
    }
}
