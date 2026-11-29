package com.parchis.dominio;

/**
 * Fachada de entrada a la capa de Dominio para el caso de uso CU-01.
 */
public interface IFachadaPartida {

    ConfiguracionPartida crearPartidaConfigurada(int fichas, int seguras, int dadoSalida);

    void revertirCreacionPartida();
}
