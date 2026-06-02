package com.oliverteam.mirakuru.domain.exceptions;

/**
 * Excepción de dominio para violaciones de reglas de negocio relacionadas con Afectados.
 *
 * En DDD, las excepciones del dominio comunican que se intentó violar una invariante
 * o una regla de negocio. No son errores técnicos, sino condiciones del dominio.
 *
 * Principio SRP: esta excepción solo cubre el bounded context de afectados.
 */
public class AfectadoException extends RuntimeException {

    public AfectadoException(String mensaje) {
        super(mensaje);
    }

    public AfectadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
