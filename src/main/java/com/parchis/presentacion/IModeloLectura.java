package com.parchis.presentacion;

import com.parchis.dominio.ConfiguracionPartida;

/**
 * Interfaz de solo lectura para que la Vista consulte el estado de ModeloPresentacion.
 */
public interface IModeloLectura {

    String getPantallaActual();

    String getMensajeError();

    ConfiguracionPartida getConfiguracionActiva();

    int getPuertoActivo();

    boolean isErrorRed();
}
