package com.parchis.dominio;

/**
 * Implementación de la fachada de Dominio para configurar y revertir la partida.
 */
public class FachadaPartida implements IFachadaPartida {

    private Juego juego;

    @Override
    public ConfiguracionPartida crearPartidaConfigurada(int fichas, int seguras, int dadoSalida) {
        ConfiguracionPartida config = new ConfiguracionPartida(fichas, seguras, dadoSalida);
        this.juego = new Juego(config);
        return config;
    }

    @Override
    public void revertirCreacionPartida() {
        this.juego = null;
    }

    public Juego getJuego() {
        return juego;
    }
}
