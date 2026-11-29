package com.parchis.infraestructura;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Servidor TCP del Host autoritativo que escucha conexiones entrantes
 * de hasta 3 peers clientes en un hilo daemon sin bloquear el EDT de Swing.
 */
public class ServidorTCP {

    private static final int MAX_PEERS = 3;

    private final int puerto;
    private ServerSocket serverSocket;
    private volatile boolean escuchando;
    private Thread hiloEscucha;
    private final List<Socket> peersConectados = new CopyOnWriteArrayList<>();

    public ServidorTCP(int puerto) {
        this.puerto = puerto;
    }

    public synchronized void iniciarEscucha() throws IOException {
        if (escuchando) {
            return;
        }
        this.serverSocket = new ServerSocket(puerto);
        this.escuchando = true;
        this.hiloEscucha = new Thread(this::bucleEscucha, "Parchis-Host-TCP-" + puerto);
        this.hiloEscucha.setDaemon(true);
        this.hiloEscucha.start();
    }

    private void bucleEscucha() {
        while (escuchando) {
            try {
                Socket cliente = serverSocket.accept();
                if (peersConectados.size() < MAX_PEERS) {
                    peersConectados.add(cliente);
                } else {
                    cliente.close();
                }
            } catch (SocketException e) {
                if (!escuchando) {
                    return;
                }
            } catch (IOException e) {
                if (!escuchando) {
                    return;
                }
            }
        }
    }

    public synchronized void cerrarSocket() {
        escuchando = false;
        for (Socket peer : peersConectados) {
            try {
                peer.close();
            } catch (IOException ignored) {
            }
        }
        peersConectados.clear();
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
        serverSocket = null;
    }

    public int getPuerto() {
        return puerto;
    }

    public boolean isEscuchando() {
        return escuchando;
    }
}
