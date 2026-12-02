package Aplicacion;

import Dominio.IFachadaPartida;
import Infraestructura.IGestorRed;
import Infraestructura.INotificadorRed;
import Infraestructura.MensajeRed;
import Infraestructura.MensajeRespuestaUnion;
import Infraestructura.MensajeSolicitudUnion;
import java.io.IOException;

/**
 * Coordina la solicitud de unión entre el peer local, el Host y el dominio.
 */
public final class ControlUnirsePartida implements INotificadorRed {

    private final IGestorRed gestorRed;
    private final IFachadaPartida fachada;
    private final String idPartida;
    private final String idJugador;
    private final String nombreJugador;
    private volatile String idAvatar;
    private final INotificadorUnirsePartida notificadorPresentacion;
    private final INotificadorRed notificadorJuego;
    private final Runnable alRegistrarJugador;

    public ControlUnirsePartida(IGestorRed gestorRed, IFachadaPartida fachada,
            String idPartida, String idJugador,
            INotificadorUnirsePartida notificadorPresentacion,
            INotificadorRed notificadorJuego, Runnable alRegistrarJugador) {
        this(gestorRed, fachada, idPartida, idJugador, notificadorPresentacion,
                notificadorJuego, alRegistrarJugador, idJugador, "avatar1");
    }

    public ControlUnirsePartida(IGestorRed gestorRed, IFachadaPartida fachada,
            String idPartida, String idJugador,
            INotificadorUnirsePartida notificadorPresentacion,
            INotificadorRed notificadorJuego, Runnable alRegistrarJugador,
            String nombreJugador, String idAvatar) {
        this.gestorRed = gestorRed;
        this.fachada = fachada;
        this.idPartida = idPartida;
        this.idJugador = idJugador;
        this.nombreJugador = nombreJugador;
        this.idAvatar = idAvatar;
        this.notificadorPresentacion = notificadorPresentacion;
        this.notificadorJuego = notificadorJuego;
        this.alRegistrarJugador = alRegistrarJugador;
        gestorRed.setNotificador(this);
    }

    public void unirsePartida(String ip, int puerto) throws IOException {
        gestorRed.conectarAHost(ip, puerto);
        gestorRed.solicitarUnion(idPartida, idJugador, nombreJugador, idAvatar);
    }

    public void seleccionarAvatar(String nuevoIdAvatar) {
        if (nuevoIdAvatar == null || nuevoIdAvatar.isBlank()) {
            throw new IllegalArgumentException("El avatar seleccionado no es válido");
        }
        idAvatar = nuevoIdAvatar;
    }

    public synchronized void procesarSolicitudUnion(MensajeSolicitudUnion mensaje) {
        if (fachada == null) {
            throw new IllegalStateException("Solo el Host puede procesar solicitudes de unión");
        }

        boolean aceptada = false;
        String motivo = "La partida está llena o no disponible";
        if (idPartida.equals(mensaje.getIdPartida()) && fachada.verificarDisponibilidad()) {
            try {
                fachada.registrarJugador(mensaje.getIdJugador(),
                        mensaje.getNombreJugador(), mensaje.getIdAvatar());
                aceptada = true;
                motivo = null;
            } catch (IllegalArgumentException | IllegalStateException e) {
                motivo = e.getMessage();
            }
        }
        gestorRed.enviarRespuestaUnion(new MensajeRespuestaUnion(
                idJugador, mensaje.getIdMensaje(), aceptada, motivo));
        if (aceptada && alRegistrarJugador != null) {
            alRegistrarJugador.run();
        }
    }

    public void procesarRespuestaUnion(MensajeRespuestaUnion mensaje) {
        if (mensaje.isAceptada()) {
            actualizarConexion(true);
            if (notificadorPresentacion != null) {
                notificadorPresentacion.actualizarResultado("Te uniste a la partida correctamente.");
            }
        } else {
            actualizarConexion(false);
            if (notificadorPresentacion != null) {
                notificadorPresentacion.mostrarError(mensaje.getMotivo());
            }
            gestorRed.cerrarComunicacion();
        }
    }

    @Override
    public void mensajeRecibido(MensajeRed mensaje) {
        if (mensaje instanceof MensajeSolicitudUnion solicitud) {
            procesarSolicitudUnion(solicitud);
        } else if (mensaje instanceof MensajeRespuestaUnion respuesta) {
            procesarRespuestaUnion(respuesta);
        } else if (notificadorJuego != null) {
            notificadorJuego.mensajeRecibido(mensaje);
        } else {
            throw new IllegalStateException("Tipo de mensaje no admitido en la solicitud de unión");
        }
    }

    @Override
    public void conexionActualizada() {
        if (notificadorPresentacion != null && fachada == null) {
            notificadorPresentacion.actualizarConexion(true);
        }
        if (notificadorJuego != null) {
            notificadorJuego.conexionActualizada();
        }
    }

    @Override
    public void peerDesconectado(String idJugador) {
        if (fachada != null && notificadorJuego != null) {
            notificadorJuego.peerDesconectado(idJugador);
        }
    }

    @Override
    public void conexionPerdida(String motivo) {
        actualizarConexion(false);
        if (notificadorPresentacion != null) {
            notificadorPresentacion.mostrarError("Se perdió la conexión con el Host: " + motivo);
        }
        if (notificadorJuego != null) {
            notificadorJuego.conexionPerdida(motivo);
        }
    }

    private void actualizarConexion(boolean conectado) {
        if (notificadorPresentacion != null) {
            notificadorPresentacion.actualizarConexion(conectado);
        }
    }
}
