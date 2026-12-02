package Infraestructura;

/**
 * Solicitud de un jugador para entrar a una partida identificada por su ID.
 */
public final class MensajeSolicitudUnion extends MensajeRed {

    private static final long serialVersionUID = 1L;

    private final String idPartida;
    private final String idJugador;
    private final String nombreJugador;
    private final String idAvatar;

    public MensajeSolicitudUnion(String idPartida, String idJugador) {
        this(idPartida, idJugador, idJugador, "avatar1");
    }

    public MensajeSolicitudUnion(String idPartida, String idJugador,
            String nombreJugador, String idAvatar) {
        super(idJugador, "SOLICITUD_UNION");
        this.idPartida = idPartida;
        this.idJugador = idJugador;
        this.nombreJugador = nombreJugador;
        this.idAvatar = idAvatar;
    }

    public String getIdPartida() { return idPartida; }
    public String getIdJugador() { return idJugador; }
    public String getNombreJugador() { return nombreJugador; }
    public String getIdAvatar() { return idAvatar; }
}
