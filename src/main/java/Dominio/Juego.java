package Dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Entidad raíz de la partida.
 *
 * "opciones" son las fichas que el jugador en turno puede mover con la acción
 * actual; las calcula ReglasMovimiento y se guardan con guardarOpciones().
 * obtenerFichasMovibles() las devuelve.
 *
 * @author Jesús
 */
public class Juego {

    public static final int MIN_JUGADORES = 2;
    public static final int MAX_JUGADORES = 4;

    private final String idPartida;
    private EstadoJuego estado;
    private final LinkedList<Jugador> ordenTurnos;
    private final List<Jugador> jugadores;
    private final Turno turno;
    private final Tablero tablero;
    private List<String> opciones;
    private int indiceJugadorActual;
    private int numeroSalida;   // número del dado para sacar ficha (configurable, por defecto 5)
    private final int numeroFichasPorJugador;
    private String idGanador;
    private final int capacidadJugadores;
    private SolicitudInicio solicitudInicio;   // solo existe mientras se espera el inicio
    private final Set<String> abandonados = new HashSet<>();   // salieron a media partida

    public Juego(String idPartida) {
        this(idPartida, 4, 4, 3);
    }

    public Juego(String idPartida, int capacidadJugadores) {
        this(idPartida, capacidadJugadores, 4, 3);
    }

    public Juego(String idPartida, int capacidadJugadores, int numeroFichasPorJugador,
            int numCasillasSegurasPorAla) {
        if (capacidadJugadores < 2 || capacidadJugadores > 4) {
            throw new IllegalArgumentException("La partida debe admitir de 2 a 4 jugadores");
        }
        if (numeroFichasPorJugador < 3 || numeroFichasPorJugador > 6) {
            throw new IllegalArgumentException("Cada jugador debe tener entre 3 y 6 fichas");
        }
        this.idPartida = idPartida;
        this.capacidadJugadores = capacidadJugadores;
        this.numeroFichasPorJugador = numeroFichasPorJugador;
        this.estado = EstadoJuego.CONFIGURACION;
        this.ordenTurnos = new LinkedList<>();
        this.jugadores = new ArrayList<>();
        this.turno = new Turno();
        this.tablero = new Tablero(numCasillasSegurasPorAla);
        this.opciones = new ArrayList<>();
        this.indiceJugadorActual = 0;
        this.numeroSalida = 5;
    }

    // ------------------------------------------------------------------
    // Validaciones
    // ------------------------------------------------------------------

    public boolean puedeLanzar(String idJugador) {
        return estado == EstadoJuego.EN_CURSO
                && esJugadorActual(idJugador)
                && Turno.ESPERANDO_LANZAMIENTO.equals(turno.getFase());
    }

    public boolean puedeMover(String idJugador, String idFicha) {
        return estado == EstadoJuego.EN_CURSO
                && esJugadorActual(idJugador)
                && Turno.ESPERANDO_MOVIMIENTO.equals(turno.getFase())
                && opciones.contains(idFicha);
    }

    public void guardarOpciones(List<String> opciones) {
        this.opciones = new ArrayList<>(opciones);
    }

    public boolean comprobarVictoria(String idJugador) {
        Jugador jugador = buscarJugador(idJugador);
        return jugador != null && jugador.tieneTodasLasFichasEnMeta();
    }

    public void finalizar(String idJugador) {
        this.estado = EstadoJuego.FINALIZADO;
        this.idGanador = idJugador;
        this.opciones.clear();
        this.turno.cancelarTurno();
    }

    public void avanzarTurno() {
        if (ordenTurnos.isEmpty()) {
            return;
        }
        turno.cancelarTurno();
        opciones.clear();
        indiceJugadorActual = (indiceJugadorActual + 1) % ordenTurnos.size();
        turno.habilitarLanzamiento();
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public int obtenerValorDado() {
        return turno.getValorDado();
    }

    public String obtenerJugadorActual() {
        Jugador actual = obtenerJugadorEnTurno();
        return actual != null ? actual.getIdJugador() : null;
    }

    public List<String> obtenerFichasMovibles() {
        return new ArrayList<>(opciones);
    }

    /** idFicha -> posición (ver Ficha para la codificación). */
    public Map<String, Integer> obtenerPosiciones() {
        Map<String, Integer> posiciones = new LinkedHashMap<>();
        for (Jugador jugador : jugadores) {
            for (Ficha ficha : jugador.obtenerFichas()) {
                posiciones.put(ficha.getIdFicha(), ficha.getPosicion());
            }
        }
        return posiciones;
    }

    public Map<String, String> obtenerColoresJugadores() {
        Map<String, String> colores = new LinkedHashMap<>();
        for (Jugador jugador : jugadores) {
            colores.put(jugador.getIdJugador(), jugador.getColor().name());
        }
        return colores;
    }

    public Map<String, String> obtenerNombresJugadores() {
        Map<String, String> nombres = new LinkedHashMap<>();
        for (Jugador jugador : jugadores) {
            nombres.put(jugador.getIdJugador(), jugador.getNombre());
        }
        return nombres;
    }

    /** El avatar se guarda como texto ("avatar1".."avatar12"); aquí se pasa a número 0..11. */
    public Map<String, Integer> obtenerAvataresJugadores() {
        Map<String, Integer> avatares = new LinkedHashMap<>();
        for (Jugador jugador : jugadores) {
            int indice = 0;
            String a = jugador.getAvatar();
            if (a != null && a.matches("avatar\\d+")) {
                indice = Integer.parseInt(a.substring(6)) - 1;
            }
            avatares.put(jugador.getIdJugador(), indice);
        }
        return avatares;
    }

    public String obtenerEstadoJuego() {
        return estado.name();
    }

    /**
     * Tabla de posiciones final (CU Finalizar partida): idJugador -> casillas
     * faltantes, ordenada de menor a mayor (el ganador primero). Quienes
     * abandonaron la partida quedan al final.
     */
    public Map<String, Integer> calcularTablaPosiciones() {
        Map<String, Integer> puntajes = new LinkedHashMap<>();
        for (Jugador jugador : jugadores) {
            int faltantes = 0;
            for (Ficha ficha : jugador.obtenerFichas()) {
                faltantes += ficha.calcularCasillasFaltantes();
            }
            puntajes.put(jugador.getIdJugador(), faltantes);
        }
        List<Map.Entry<String, Integer>> lista = new ArrayList<>(puntajes.entrySet());
        Collections.sort(lista, (a, b) -> {
            boolean aSalio = abandonados.contains(a.getKey());
            boolean bSalio = abandonados.contains(b.getKey());
            if (aSalio != bSalio) {
                return aSalio ? 1 : -1;
            }
            return Integer.compare(a.getValue(), b.getValue());
        });
        Map<String, Integer> ordenado = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : lista) {
            ordenado.put(e.getKey(), e.getValue());
        }
        return ordenado;
    }

    // ------------------------------------------------------------------
    // CU Iniciar partida
    // ------------------------------------------------------------------

    public boolean agregarJugador(Jugador jugador) {
        if (jugador == null || jugador.getAvatar() == null
                || jugador.obtenerFichas().size() != numeroFichasPorJugador
                || jugadores.size() >= capacidadJugadores
                || (estado != EstadoJuego.CONFIGURACION && estado != EstadoJuego.ESPERANDO_JUGADORES)
                || buscarJugador(jugador.getIdJugador()) != null) {
            return false;
        }
        for (Jugador existente : jugadores) {
            if (existente.getColor() == jugador.getColor()
                    || existente.getAvatar().equals(jugador.getAvatar())) {
                return false;
            }
        }
        jugadores.add(jugador);
        tablero.registrarFichas(jugador.obtenerFichas());
        if (estado == EstadoJuego.CONFIGURACION) {
            estado = EstadoJuego.ESPERANDO_JUGADORES;
        }
        if (jugadores.size() == MAX_JUGADORES) {
            iniciarPartida();
        } else if (solicitudInicio != null) {
            solicitudInicio.reiniciarConfirmaciones();
        }
        return true;
    }

    /**
     * En el lobby quita al jugador de la sala. Con la partida en curso lo marca
     * como abandonado (ver abandonarPartida).
     */
    public boolean retirarJugadorDesconectado(String idJugador) {
        if (estado == EstadoJuego.EN_CURSO) {
            return abandonarPartida(idJugador);
        }
        if (estado != EstadoJuego.ESPERANDO_JUGADORES || idJugador == null) {
            return false;
        }
        Jugador jugador = buscarJugador(idJugador);
        if (jugador == null) {
            return false;
        }
        jugadores.remove(jugador);
        ordenTurnos.remove(jugador);
        tablero.retirarFichas(jugador.obtenerFichas());
        return true;
    }

    /**
     * El jugador sale a media partida: deja de tener turnos y sus fichas del
     * tablero regresan a su base para no estorbar. Sigue en la lista de jugadores
     * para la tabla de posiciones, donde queda al final. Si solo queda un
     * jugador, ese gana y la partida termina.
     */
    private boolean abandonarPartida(String idJugador) {
        Jugador jugador = buscarJugador(idJugador);
        int indice = ordenTurnos.indexOf(jugador);
        if (jugador == null || indice < 0) {
            return false;
        }
        boolean eraSuTurno = indice == indiceJugadorActual;
        ordenTurnos.remove(indice);
        abandonados.add(idJugador);
        for (Ficha ficha : jugador.obtenerFichas()) {
            if ("ACTIVA".equals(ficha.getEstado())) {
                tablero.capturarFicha(ficha.getIdFicha());
            }
        }

        if (ordenTurnos.size() == 1) {
            finalizar(ordenTurnos.get(0).getIdJugador());
            return true;
        }
        if (indice < indiceJugadorActual) {
            indiceJugadorActual--;          // el jugador en turno no cambia
        } else if (eraSuTurno) {
            // El turno pasa a quien seguía (ahora ocupa el mismo índice).
            turno.cancelarTurno();
            opciones.clear();
            indiceJugadorActual = indiceJugadorActual % ordenTurnos.size();
            turno.habilitarLanzamiento();
        }
        return true;
    }

    public boolean abandonoPartida(String idJugador) {
        return abandonados.contains(idJugador);
    }

    public void iniciar() {
        iniciarPartida();
    }

    /** @return null si el jugador puede pedir el inicio; si no, el motivo. */
    public String validarSolicitudInicio(String idJugador) {
        if (estado != EstadoJuego.ESPERANDO_JUGADORES) {
            return "La partida ya inició";
        }
        if (buscarJugador(idJugador) == null) {
            return "No estás inscrito en la partida";
        }
        if (jugadores.size() < MIN_JUGADORES) {
            return "Se necesitan al menos " + MIN_JUGADORES + " jugadores para iniciar";
        }
        if (solicitudInicio != null) {
            return "Ya hay una solicitud para iniciar la partida";
        }
        return null;
    }

    public void solicitarInicio(String idJugador) {
        solicitudInicio = new SolicitudInicio(idJugador);
        iniciarSiTodosConfirmaron();
    }

    /** @return null si el jugador puede confirmar el inicio; si no, el motivo. */
    public String validarConfirmacionInicio(String idJugador) {
        if (estado != EstadoJuego.ESPERANDO_JUGADORES) {
            return "La partida ya inició";
        }
        if (buscarJugador(idJugador) == null) {
            return "No estás inscrito en la partida";
        }
        if (solicitudInicio == null) {
            return "Nadie ha pedido iniciar la partida";
        }
        if (solicitudInicio.haConfirmado(idJugador)) {
            return "Ya confirmaste el inicio";
        }
        return null;
    }

    public void confirmarInicio(String idJugador) {
        solicitudInicio.registrarConfirmacion(idJugador);
        iniciarSiTodosConfirmaron();
    }

    private void iniciarSiTodosConfirmaron() {
        if (solicitudInicio != null && solicitudInicio.todosConfirmaron(idsInscritos())) {
            iniciarPartida();
        }
    }

    /** Pasa la partida a EN_CURSO; el primero en tirar es el Host (el primero en entrar). */
    public void iniciarPartida() {
        if (estado != EstadoJuego.ESPERANDO_JUGADORES || jugadores.size() < MIN_JUGADORES) {
            return;
        }
        asignarTurnosPorOrdenDeEntrada();
        estado = EstadoJuego.EN_CURSO;
        solicitudInicio = null;
        indiceJugadorActual = 0;
        turno.habilitarLanzamiento();
    }

    /** Decisión del equipo: los turnos siguen el orden de inscripción (el Host primero). */
    private void asignarTurnosPorOrdenDeEntrada() {
        ordenTurnos.clear();
        ordenTurnos.addAll(jugadores);
    }

    public String obtenerSolicitanteInicio() {
        return solicitudInicio != null ? solicitudInicio.getIdSolicitante() : null;
    }

    /** Ids de quienes ya confirmaron, en el orden en que se inscribieron. */
    public List<String> obtenerJugadoresConfirmados() {
        List<String> confirmados = new ArrayList<>();
        if (solicitudInicio != null) {
            for (String id : idsInscritos()) {
                if (solicitudInicio.haConfirmado(id)) {
                    confirmados.add(id);
                }
            }
        }
        return confirmados;
    }

    private List<String> idsInscritos() {
        List<String> ids = new ArrayList<>();
        for (Jugador j : jugadores) {
            ids.add(j.getIdJugador());
        }
        return ids;
    }

    /** Configura el número de dado para salir y mueve las salidas del tablero a esa casilla. */
    public void setNumeroSalida(int numeroSalida) {
        tablero.configurarNumeroSalida(numeroSalida);
        this.numeroSalida = numeroSalida;
    }

    // ------------------------------------------------------------------
    // Auxiliares para ReglasMovimiento y la fachada
    // ------------------------------------------------------------------

    /** null mientras la partida no ha iniciado (todavía no hay orden de turnos). */
    public Jugador obtenerJugadorEnTurno() {
        if (indiceJugadorActual >= 0 && indiceJugadorActual < ordenTurnos.size()) {
            return ordenTurnos.get(indiceJugadorActual);
        }
        return null;
    }

    public Jugador buscarJugador(String idJugador) {
        for (Jugador j : jugadores) {
            if (j.getIdJugador().equals(idJugador)) {
                return j;
            }
        }
        return null;
    }

    private boolean esJugadorActual(String idJugador) {
        String actual = obtenerJugadorActual();
        return actual != null && actual.equals(idJugador);
    }

    public String getIdPartida() { return idPartida; }
    public Tablero getTablero() { return tablero; }
    public Turno getTurno() { return turno; }
    public List<Jugador> getJugadores() { return jugadores; }
    public int getNumeroSalida() { return numeroSalida; }
    public int getNumeroFichasPorJugador() { return numeroFichasPorJugador; }
    public String getIdGanador() { return idGanador; }
    public int getCapacidadJugadores() { return capacidadJugadores; }
    public List<Jugador> getOrdenTurnos() { return ordenTurnos; }
}
