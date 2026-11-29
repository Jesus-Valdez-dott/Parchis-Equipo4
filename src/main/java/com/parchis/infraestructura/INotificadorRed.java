package com.parchis.infraestructura;

/**
 * Callback para notificar errores de red desde Infraestructura hacia Aplicación.
 */
public interface INotificadorRed {

    void onErrorRed(String motivo);
}
