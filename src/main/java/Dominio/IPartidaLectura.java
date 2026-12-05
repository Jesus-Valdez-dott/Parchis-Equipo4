package Dominio;

import Dominio.perfil.Avatar;
import Dominio.perfil.ColorFicha;
import Dominio.perfil.PerfilJugador;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Consultas de solo lectura sobre la partida. La capa de Aplicación las usa
 * para armar la instantánea (estado completo) que se difunde a los peers.
 *
 * @author Jesús
 */
public interface IPartidaLectura {

    int obtenerValorDado();

    String obtenerJugadorActual();

    List<String> obtenerFichasMovibles();

    /**
     * Posición de cada ficha: idFicha -> posición.
     * -1 = en base, 1..68 = número de casilla del tablero,
     * 69..75 = casilla 1..7 de su pasillo, 76 = meta.
     */
    Map<String, Integer> obtenerPosiciones();

    /** Color de cada jugador: idJugador -> nombre del color (ROJO, AZUL, VERDE, AMARILLO). */
    Map<String, String> obtenerColoresJugadores();

    /** Nombre de cada jugador: idJugador -> nombre. */
    Map<String, String> obtenerNombresJugadores();

    /** Avatar de cada jugador: idJugador -> número de avatar (0..11). */
    Map<String, Integer> obtenerAvataresJugadores();

    String obtenerEstadoJuego();

    /** idJugador de quien pidió iniciar la partida, o null si nadie lo ha pedido. */
    String obtenerSolicitanteInicio();

    /** Ids de quienes ya confirmaron el inicio (incluye al solicitante). */
    List<String> obtenerJugadoresConfirmados();

    /** idJugador del ganador, o null si la partida no ha terminado. */
    String obtenerGanador();

    int obtenerCasillasSegurasPorAla();

    /** Número del dado con el que se saca ficha de la base (CU Configurar partida). */
    int obtenerNumeroSalida();

    /** Casillas seguras del perímetro (1..68), incluidas las salidas. */
    List<Integer> obtenerCasillasSeguras();

    /** Casilla de salida de cada color (nombre del color -> casilla 1..68). */
    Map<String, Integer> obtenerCasillasSalida();

    /** Clasificación final: idJugador -> casillas restantes, de menor a mayor. */
    Map<String, Integer> obtenerTablaPosicionesFinales();

    // Personalizar Jugador
    //---------------------------
    /** Perfil ya guardado en esta sesión; vacío si el jugador aún no personaliza. */
    Optional<PerfilJugador> obtenerPerfilJugador();

    /** Perfil a mostrar al abrir la personalización: el guardado o uno inicial. */
    PerfilJugador obtenerPerfilParaEdicion();

    /** Catálogo de avatares disponibles. */
    List<Avatar> obtenerAvatares();

    /** Paleta de colores disponibles. */
    List<ColorFicha> obtenerColores();
}
