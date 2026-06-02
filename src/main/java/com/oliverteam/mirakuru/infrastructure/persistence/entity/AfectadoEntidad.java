package com.oliverteam.mirakuru.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad JPA para persistencia de Afectados.
 *
 * IMPORTANTE: Esta clase es un detalle de INFRAESTRUCTURA.
 * NO es la entidad de dominio Afectado. Son dos cosas distintas:
 * - AfectadoEntidad: sabe cómo mapear a la base de datos.
 * - Afectado (dominio): sabe las reglas de negocio.
 *
 * Esta separación sigue el principio de Arquitectura Hexagonal:
 * el dominio no debe "contaminarse" con anotaciones @Entity, @Column, etc.
 * Si el día de mañana Felicity decide usar MongoDB o Cassandra, solo
 * cambia esta clase y el mapper, nunca el dominio.
 *
 * Principio SRP: esta clase solo sabe persistir, no tiene lógica de negocio.
 */
@Entity
@Table(name = "afectados")
public class AfectadoEntidad {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "alias")
    private String alias;

    @Column(name = "edad_aproximada")
    private int edadAproximada;

    @Column(name = "nivel_riesgo", nullable = false)
    private String nivelRiesgo;

    @Column(name = "estado", nullable = false)
    private String estado;

    // Campos de Ubicacion aplanados (Embedded Value Pattern)
    @Column(name = "sector")
    private String sector;

    @Column(name = "ciudad")
    private String ciudad;

    @Column(name = "latitud")
    private double latitud;

    @Column(name = "longitud")
    private double longitud;

    @Column(name = "descripcion_fisica", length = 500)
    private String descripcionFisica;

    @Column(name = "dosis_estimadas")
    private int dosisEstimadas;

    @Column(name = "fecha_deteccion")
    private LocalDateTime fechaDeteccion;

    @Column(name = "fecha_ultima_actualizacion")
    private LocalDateTime fechaUltimaActualizacion;

    // Constructor vacío requerido por JPA
    public AfectadoEntidad() {}

    // Getters y setters — no hay lógica de negocio aquí
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public int getEdadAproximada() { return edadAproximada; }
    public void setEdadAproximada(int edadAproximada) { this.edadAproximada = edadAproximada; }

    public String getNivelRiesgo() { return nivelRiesgo; }
    public void setNivelRiesgo(String nivelRiesgo) { this.nivelRiesgo = nivelRiesgo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public String getDescripcionFisica() { return descripcionFisica; }
    public void setDescripcionFisica(String descripcionFisica) { this.descripcionFisica = descripcionFisica; }

    public int getDosisEstimadas() { return dosisEstimadas; }
    public void setDosisEstimadas(int dosisEstimadas) { this.dosisEstimadas = dosisEstimadas; }

    public LocalDateTime getFechaDeteccion() { return fechaDeteccion; }
    public void setFechaDeteccion(LocalDateTime fechaDeteccion) { this.fechaDeteccion = fechaDeteccion; }

    public LocalDateTime getFechaUltimaActualizacion() { return fechaUltimaActualizacion; }
    public void setFechaUltimaActualizacion(LocalDateTime v) { this.fechaUltimaActualizacion = v; }
}
