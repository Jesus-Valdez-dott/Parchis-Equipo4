package Presentacion;

/**
 * Conserva los datos de conexión y el resultado que presenta la pantalla.
 */
public final class ModeloUnirsePartida {

    private String ip;
    private int puerto;
    private boolean conectado;
    private String mensajeResultado;
    private String idAvatarJugador;

    public synchronized void guardarDatosConexion(String ip, int puerto) {
        this.ip = ip;
        this.puerto = puerto;
        this.mensajeResultado = null;
    }

    public synchronized String getIp() {
        return ip;
    }

    public synchronized int getPuerto() {
        return puerto;
    }

    public synchronized boolean isConectado() {
        return conectado;
    }

    public synchronized String getMensajeResultado() {
        return mensajeResultado;
    }

    public synchronized void actualizarConexion(boolean conectado) {
        this.conectado = conectado;
    }

    public synchronized void actualizarResultado(String resultado) {
        this.mensajeResultado = resultado;
    }

    public synchronized String obtenerResultado() {
        return mensajeResultado;
    }

    public synchronized String getIdAvatarJugador() {
        return idAvatarJugador;
    }

    public synchronized void seleccionarAvatarJugador(String idAvatar) {
        this.idAvatarJugador = idAvatar;
    }
}
