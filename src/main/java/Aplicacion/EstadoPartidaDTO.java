package Aplicacion;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Instantánea (estado completo) de la partida. La arma el GestorJuego del Host
 * con lo que reporta el Dominio, viaja dentro de ConfirmacionAccion y cada peer
 * la entrega a su capa de Presentación. Es inmutable.
 *
 * @author Jesús
 */
public final class EstadoPartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int valorDado;
    private final String jugadorActual;
    private final List<String> fichasMovibles;
    private final Map<String, Integer> posiciones;
    private final Map<String, String> coloresJugadores;
    private final Map<String, String> nombresJugadores;
    private final Map<String, Integer> avataresJugadores;
    private final int casillasSegurasPorAla;
    private final Map<String, Integer> posicionesFinales;
    private final String estadoJuego;
    private final String ganador;
    private final String solicitanteInicio;
    private final List<String> jugadoresConfirmados;
    private final String mensajeEvento;
    // CU Configurar partida: dónde se pintan las salidas y las casillas seguras
    private final int numeroSalida;
    private final List<Integer> casillasSeguras;
    private final Map<String, Integer> casillasSalida;

    public EstadoPartidaDTO(int valorDado, String jugadorActual, List<String> fichasMovibles,
            Map<String, Integer> posiciones, Map<String, String> coloresJugadores,
            Map<String, String> nombresJugadores, Map<String, Integer> avataresJugadores,
            int casillasSegurasPorAla, Map<String, Integer> posicionesFinales,
            String estadoJuego, String ganador,
            String solicitanteInicio, List<String> jugadoresConfirmados) {
        this(valorDado, jugadorActual, fichasMovibles, posiciones, coloresJugadores,
                nombresJugadores, avataresJugadores, casillasSegurasPorAla, posicionesFinales,
                estadoJuego, ganador, solicitanteInicio, jugadoresConfirmados, null);
    }

    public EstadoPartidaDTO(int valorDado, String jugadorActual, List<String> fichasMovibles,
            Map<String, Integer> posiciones, Map<String, String> coloresJugadores,
            Map<String, String> nombresJugadores, Map<String, Integer> avataresJugadores,
            int casillasSegurasPorAla, Map<String, Integer> posicionesFinales,
            String estadoJuego, String ganador,
            String solicitanteInicio, List<String> jugadoresConfirmados, String mensajeEvento) {
        this(valorDado, jugadorActual, fichasMovibles, posiciones, coloresJugadores,
                nombresJugadores, avataresJugadores, casillasSegurasPorAla, posicionesFinales,
                estadoJuego, ganador, solicitanteInicio, jugadoresConfirmados, mensajeEvento,
                5, List.of(), Map.of());
    }

    public EstadoPartidaDTO(int valorDado, String jugadorActual, List<String> fichasMovibles,
            Map<String, Integer> posiciones, Map<String, String> coloresJugadores,
            Map<String, String> nombresJugadores, Map<String, Integer> avataresJugadores,
            int casillasSegurasPorAla, Map<String, Integer> posicionesFinales,
            String estadoJuego, String ganador,
            String solicitanteInicio, List<String> jugadoresConfirmados, String mensajeEvento,
            int numeroSalida, List<Integer> casillasSeguras, Map<String, Integer> casillasSalida) {
        this.numeroSalida = numeroSalida;
        this.casillasSeguras = Collections.unmodifiableList(new ArrayList<>(casillasSeguras));
        this.casillasSalida = Collections.unmodifiableMap(new LinkedHashMap<>(casillasSalida));
        this.valorDado = valorDado;
        this.jugadorActual = jugadorActual;
        this.fichasMovibles = Collections.unmodifiableList(new ArrayList<>(fichasMovibles));
        this.posiciones = Collections.unmodifiableMap(new LinkedHashMap<>(posiciones));
        this.coloresJugadores = Collections.unmodifiableMap(new LinkedHashMap<>(coloresJugadores));
        this.nombresJugadores = Collections.unmodifiableMap(new LinkedHashMap<>(nombresJugadores));
        this.avataresJugadores = Collections.unmodifiableMap(new LinkedHashMap<>(avataresJugadores));
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.posicionesFinales = Collections.unmodifiableMap(new LinkedHashMap<>(posicionesFinales));
        this.estadoJuego = estadoJuego;
        this.ganador = ganador;
        this.solicitanteInicio = solicitanteInicio;
        this.jugadoresConfirmados = Collections.unmodifiableList(new ArrayList<>(jugadoresConfirmados));
        this.mensajeEvento = mensajeEvento;
    }

    public int getValorDado() { return valorDado; }
    public String getJugadorActual() { return jugadorActual; }
    public List<String> getFichasMovibles() { return fichasMovibles; }
    public Map<String, Integer> getPosiciones() { return posiciones; }
    public Map<String, String> getColoresJugadores() { return coloresJugadores; }
    public Map<String, String> getNombresJugadores() { return nombresJugadores; }
    public Map<String, Integer> getAvataresJugadores() { return avataresJugadores; }
    public int getCasillasSegurasPorAla() { return casillasSegurasPorAla; }
    public int getNumeroSalida() { return numeroSalida; }
    public List<Integer> getCasillasSeguras() { return casillasSeguras; }
    public Map<String, Integer> getCasillasSalida() { return casillasSalida; }
    public Map<String, Integer> getPosicionesFinales() { return posicionesFinales; }
    public String getEstadoJuego() { return estadoJuego; }
    public String getGanador() { return ganador; }
    public String getSolicitanteInicio() { return solicitanteInicio; }
    public List<String> getJugadoresConfirmados() { return jugadoresConfirmados; }
    public String getMensajeEvento() { return mensajeEvento; }
}
