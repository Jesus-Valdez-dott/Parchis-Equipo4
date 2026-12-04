package Dominio;

import Dominio.perfil.ResultadoValidacion;
import java.util.List;

/**
 * Punto de entrada a la capa de Dominio (lo usa la capa de Aplicación).
 * Solo el Host la usa para modificar la partida: es el estado oficial.
 *
 * @author Jesús
 */
public interface IFachadaPartida extends IPartidaLectura {

    String LANZAR_DADO = "LANZAR_DADO";
    String MOVER_FICHA = "MOVER_FICHA";
    String SOLICITAR_INICIO = "SOLICITAR_INICIO";
    String CONFIRMAR_INICIO = "CONFIRMAR_INICIO";

    /**
     * Valida turno, versión y acción; si es válida, la aplica, incrementa la
     * versión y la regresa como aceptada.
     *
     * @param idJugador        jugador que pide la acción
     * @param tipoAccion       LANZAR_DADO, MOVER_FICHA, SOLICITAR_INICIO o CONFIRMAR_INICIO
     * @param idFicha          ficha a mover (null al lanzar)
     * @param versionSolicitud versión del estado que tenía el jugador al pedirla
     */
    ResultadoAccion procesarAccion(String idJugador, String tipoAccion, String idFicha, int versionSolicitud);

    /** Registra un jugador mientras la partida espera participantes. */
    boolean registrarJugador(Jugador jugador);

    /** Comprueba que la partida esté esperando jugadores y tenga lugares disponibles. */
    boolean verificarDisponibilidad();

    /** Registra al jugador indicado por la solicitud de unión. */
    void registrarJugador(String idJugador);

    /** Registra el nombre y el avatar elegidos en la solicitud de unión. */
    void registrarJugador(String idJugador, String nombre, String idAvatar);

    /** Retira del lobby a un jugador desconectado antes de iniciar la partida. */
    boolean retirarJugadorDesconectado(String idJugador);

    /** Inicia la partida si ya hay al menos dos jugadores registrados. */
    boolean iniciarPartida();

    int obtenerCantidadJugadores();

    int obtenerCapacidadJugadores();

    /** Versión del estado oficial; aumenta en 1 con cada acción aceptada. */
    int obtenerVersion();

    /** Mensaje de regla generado por la última acción aceptada. */
    String obtenerMensajeEvento();

    /**
     * Personalizar Jugador: valida y, solo si todo es correcto, reemplaza el
     * perfil guardado. Si hay errores, el perfil anterior se conserva.
     * Las consultas del perfil están en {@link IPartidaLectura}.
     */
    ResultadoValidacion guardarPerfilJugador(String nombre, String idAvatar,
            String idColorPropio, List<String> idsColoresRivales);
}
