package com.parchis.dominio;

/**
 * Representa una casilla del perímetro del tablero de Parchís.
 */
public class Casilla {

    private final int numero;
    private final boolean esSegura;

    public Casilla(int numero, boolean esSegura) {
        this.numero = numero;
        this.esSegura = esSegura;
    }

    public int getNumero() {
        return numero;
    }

    public boolean isEsSegura() {
        return esSegura;
    }
}
