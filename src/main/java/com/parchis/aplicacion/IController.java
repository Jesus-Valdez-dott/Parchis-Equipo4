package com.parchis.aplicacion;

import com.parchis.dominio.ConfiguracionPartida;

/**
 * Contrato de entrada a la capa de Aplicación para configurar la partida.
 */
public interface IController {

    ConfiguracionPartida configurarNuevaPartida(int fichas, int seguras, int dadoSalida, int puerto);

    void cerrarSalaHost();
}
