package com.parchis.infraestructura;

/**
 * Interfaz de acceso a la capa de Infraestructura de red TCP.
 */
public interface IGestorRed {

    boolean iniciarServidorHost(int puerto);

    void detenerServidorHost();
}
