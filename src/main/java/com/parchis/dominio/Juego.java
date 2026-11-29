package com.parchis.dominio;

import java.util.UUID;

/**
 * Entidad raíz de una partida configurada en la capa de Dominio.
 */
public class Juego {

    private final String idPartida;
    private EstadoJuego estado = EstadoJuego.EN_ESPERA;
    private int versionEstado = 1;
    private final ConfiguracionPartida configuracion;
    private Tablero tablero;

    public Juego(ConfiguracionPartida config) {
        this.idPartida = "PARTIDA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.estado = EstadoJuego.EN_ESPERA;
        this.versionEstado = 1;
        this.configuracion = config;
        inicializarTablero();
    }

    public final void inicializarTablero() {
        this.tablero = new Tablero(configuracion.getNumCasillasSegurasPorAla());
    }

    public String getIdPartida() {
        return idPartida;
    }

    public EstadoJuego getEstado() {
        return estado;
    }

    public int getVersionEstado() {
        return versionEstado;
    }

    public ConfiguracionPartida getConfiguracion() {
        return configuracion;
    }

    public Tablero getTablero() {
        return tablero;
    }
}
