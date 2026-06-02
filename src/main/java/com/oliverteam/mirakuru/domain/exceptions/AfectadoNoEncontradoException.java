package com.oliverteam.mirakuru.domain.exceptions;

/**
 * Excepción lanzada cuando se busca un afectado que no existe en el sistema.
 *
 * Se modela aparte de AfectadoException porque semánticamente es diferente:
 * no es una violación de regla de negocio, sino un recurso no encontrado.
 * Esto permite que la capa REST la mapee a un 404 de forma limpia.
 */
public class AfectadoNoEncontradoException extends RuntimeException {

    public AfectadoNoEncontradoException(String id) {
        super("No se encontró ningún afectado con ID: " + id);
    }
}
