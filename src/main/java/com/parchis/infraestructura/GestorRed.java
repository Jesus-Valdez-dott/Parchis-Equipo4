package com.parchis.infraestructura;

import java.io.IOException;

/**
 * Coordina el servidor TCP del Host y notifica errores de red a Aplicación.
 */
public class GestorRed implements IGestorRed {

    private ServidorTCP servidorTCP;
    private INotificadorRed notificador;

    public GestorRed() {
    }

    public GestorRed(INotificadorRed notificador) {
        this.notificador = notificador;
    }

    public void setNotificador(INotificadorRed notificador) {
        this.notificador = notificador;
    }

    @Override
    public synchronized boolean iniciarServidorHost(int puerto) {
        detenerServidorHost();
        if (puerto < 1 || puerto > 65535) {
            notificarError("No se pudo abrir el puerto TCP " + puerto
                    + " (puerto inválido). La creación de la partida fue revertida.");
            return false;
        }
        ServidorTCP nuevoServidor = new ServidorTCP(puerto);
        try {
            nuevoServidor.iniciarEscucha();
            this.servidorTCP = nuevoServidor;
            return true;
        } catch (IOException | IllegalArgumentException e) {
            nuevoServidor.cerrarSocket();
            notificarError("No se pudo abrir el puerto TCP " + puerto
                    + " (puerto en uso). La creación de la partida fue revertida.");
            return false;
        }
    }

    @Override
    public synchronized void detenerServidorHost() {
        if (servidorTCP != null) {
            servidorTCP.cerrarSocket();
            servidorTCP = null;
        }
    }

    private void notificarError(String motivo) {
        if (notificador != null) {
            notificador.onErrorRed(motivo);
        }
    }
}
