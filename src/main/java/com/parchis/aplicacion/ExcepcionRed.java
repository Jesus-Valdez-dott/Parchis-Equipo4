package com.parchis.aplicacion;

/**
 * Excepción de aplicación lanzada cuando falla la apertura del servidor TCP del Host.
 */
public class ExcepcionRed extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ExcepcionRed(String motivo) {
        super(motivo);
    }
}
