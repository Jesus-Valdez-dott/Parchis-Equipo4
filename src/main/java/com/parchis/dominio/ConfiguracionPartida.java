package com.parchis.dominio;

/**
 * Configuración validada de una partida de Parchís.
 */
public class ConfiguracionPartida {

    public static final int MIN_FICHAS = 3;
    public static final int MAX_FICHAS = 6;
    public static final int MIN_SEGURAS = 1;
    public static final int MAX_SEGURAS = 5;
    public static final int MIN_DADO_SALIDA = 1;
    public static final int MAX_DADO_SALIDA = 6;

    private int numFichasPorJugador = 4;
    private int numCasillasSegurasPorAla = 3;
    private int numDadoSalida = 5;

    public ConfiguracionPartida() {
    }

    public ConfiguracionPartida(int fichas, int seguras, int dadoSalida) {
        this.numFichasPorJugador = fichas;
        this.numCasillasSegurasPorAla = seguras;
        this.numDadoSalida = dadoSalida;
        if (!validarParametros()) {
            throw new ExcepcionParametroInvalido(construirMotivoError());
        }
    }

    public boolean validarParametros() {
        return numFichasPorJugador >= MIN_FICHAS && numFichasPorJugador <= MAX_FICHAS
                && numCasillasSegurasPorAla >= MIN_SEGURAS && numCasillasSegurasPorAla <= MAX_SEGURAS
                && numDadoSalida >= MIN_DADO_SALIDA && numDadoSalida <= MAX_DADO_SALIDA;
    }

    private String construirMotivoError() {
        if (numFichasPorJugador < MIN_FICHAS || numFichasPorJugador > MAX_FICHAS) {
            return "Parámetro fuera de rango: el número de fichas por jugador debe estar entre "
                    + MIN_FICHAS + " y " + MAX_FICHAS + ".";
        }
        if (numCasillasSegurasPorAla < MIN_SEGURAS || numCasillasSegurasPorAla > MAX_SEGURAS) {
            return "Parámetro fuera de rango: el número de casillas seguras por ala debe estar entre "
                    + MIN_SEGURAS + " y " + MAX_SEGURAS + ".";
        }
        return "Parámetro fuera de rango: el dado de salida debe estar entre "
                + MIN_DADO_SALIDA + " y " + MAX_DADO_SALIDA + ".";
    }

    public int getNumFichasPorJugador() {
        return numFichasPorJugador;
    }

    public int getNumCasillasSegurasPorAla() {
        return numCasillasSegurasPorAla;
    }

    public int getNumDadoSalida() {
        return numDadoSalida;
    }
}
