package com.parchis.dominio;

/**
 * Excepción de dominio lanzada cuando un parámetro de configuración
 * se encuentra fuera del rango permitido.
 */
public class ExcepcionParametroInvalido extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ExcepcionParametroInvalido(String motivo) {
        super(motivo);
    }
}
