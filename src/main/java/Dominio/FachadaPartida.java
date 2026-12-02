package Dominio;

import Dominio.perfil.Avatar;
import Dominio.perfil.CatalogoAvatares;
import Dominio.perfil.ColorFicha;
import Dominio.perfil.PaletaColores;
import Dominio.perfil.PerfilJugador;
import Dominio.perfil.ResultadoValidacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * «facade» de la capa de Dominio. En el Host mantiene el estado oficial,
 * valida las acciones que llegan de los jugadores y aplica las reglas.
 *
 * @author Jesús
 */
public class FachadaPartida implements IFachadaPartida {

    private final Juego juego;
    private final ReglasMovimiento reglasMovimiento;
    private final Dado dado;
    private int version;

    // Personalizar Jugador
    private final CatalogoAvatares catalogoAvatares;
    private final PaletaColores paletaColores;
    private PerfilJugador perfilGuardado;

    /**
     * Fachada previa a la partida: solo atiende Personalizar Jugador (perfil,
     * avatares y colores). No hay Juego ni Dado; usar los métodos de la
     * partida con esta instancia lanzaría NullPointerException.
     */
    public FachadaPartida() {
        this.juego = null;
        this.reglasMovimiento = new ReglasMovimiento();
        this.dado = null;
        this.version = 0;
        this.catalogoAvatares = new CatalogoAvatares();
        this.paletaColores = new PaletaColores();
    }

    public FachadaPartida(Juego juego) {
        this(juego, new Dado());
    }

    /** Permite inyectar un dado (útil para pruebas). */
    public FachadaPartida(Juego juego, Dado dado) {
        this.juego = juego;
        this.reglasMovimiento = new ReglasMovimiento();
        this.dado = dado;
        this.version = 0;
        this.catalogoAvatares = new CatalogoAvatares();
        this.paletaColores = new PaletaColores();
    }

    // ==================================================================
    // Procesamiento de acciones
    // ==================================================================

    @Override
    public synchronized ResultadoAccion procesarAccion(String idJugador, String tipoAccion,
            String idFicha, int versionSolicitud) {

        // Validar y aplicar bajo el mismo bloqueo evita mezclar acciones concurrentes.
        if (versionSolicitud != version) {
            // El cliente debe actualizar su estado antes de intentar otra acción.
            return ResultadoAccion.rechazado("Tu tablero no estaba actualizado; intenta de nuevo", version);
        }
        if (LANZAR_DADO.equals(tipoAccion)) {
            if (!juego.puedeLanzar(idJugador)) {
                return ResultadoAccion.rechazado("No se permite lanzar ahora", version);
            }
            lanzarYRegistrar();
        } else if (MOVER_FICHA.equals(tipoAccion)) {
            if (!juego.puedeMover(idJugador, idFicha)
                    || !reglasMovimiento.esMovimientoValido(juego, idFicha)) {
                return ResultadoAccion.rechazado("La ficha no puede moverse ahora", version);
            }
            moverYAplicarReglas(idJugador, idFicha);
        } else if (SOLICITAR_INICIO.equals(tipoAccion)) {
            String motivo = procesarSolicitudInicio(idJugador);   // CU Iniciar partida (SD-02)
            if (motivo != null) {
                return ResultadoAccion.rechazado(motivo, version);
            }
        } else if (CONFIRMAR_INICIO.equals(tipoAccion)) {
            String motivo = procesarConfirmacionInicio(idJugador); // CU Iniciar partida (SD-03)
            if (motivo != null) {
                return ResultadoAccion.rechazado(motivo, version);
            }
        } else {
            return ResultadoAccion.rechazado("Acción desconocida: " + tipoAccion, version);
        }

        version++;
        return ResultadoAccion.aceptado(version);
    }

    @Override
    public synchronized int obtenerVersion() {
        return version;
    }

    @Override
    public synchronized boolean registrarJugador(Jugador jugador) {
        if (!juego.agregarJugador(jugador)) {
            return false;
        }
        version++;
        return true;
    }

    @Override
    public synchronized boolean verificarDisponibilidad() {
        return "ESPERANDO_JUGADORES".equals(juego.obtenerEstadoJuego())
                && juego.getJugadores().size() < juego.getCapacidadJugadores();
    }

    @Override
    public synchronized void registrarJugador(String idJugador) {
        if (idJugador == null || idJugador.isBlank()) {
            throw new IllegalArgumentException("La identidad del jugador no es válida");
        }
        if (!verificarDisponibilidad()) {
            throw new IllegalStateException("La partida está llena o ya comenzó");
        }
        String avatarDisponible = null;
        for (Avatar avatar : catalogoAvatares.obtenerTodos()) {
            boolean ocupado = false;
            for (Jugador jugador : juego.getJugadores()) {
                if (avatar.getIdentificador().equals(jugador.getAvatar())) {
                    ocupado = true;
                    break;
                }
            }
            if (!ocupado) {
                avatarDisponible = avatar.getIdentificador();
                break;
            }
        }
        if (avatarDisponible == null) {
            throw new IllegalStateException("No hay avatares disponibles en esta partida");
        }
        registrarJugador(idJugador,
                "Jugador " + (juego.getJugadores().size() + 1), avatarDisponible);
    }

    @Override
    public synchronized void registrarJugador(String idJugador, String nombre, String idAvatar) {
        if (idJugador == null || idJugador.isBlank()) {
            throw new IllegalArgumentException("La identidad del jugador no es válida");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador no es válido");
        }
        if (!catalogoAvatares.buscarPorId(idAvatar).isPresent()) {
            throw new IllegalArgumentException("El avatar seleccionado no existe");
        }
        if (!verificarDisponibilidad()) {
            throw new IllegalStateException("La partida está llena o ya comenzó");
        }
        for (Jugador jugador : juego.getJugadores()) {
            if (idAvatar.equals(jugador.getAvatar())) {
                throw new IllegalArgumentException(
                        "Ese avatar ya está ocupado en esta partida. Selecciona otro avatar.");
            }
        }
        java.util.Set<ColorJugador> ocupados = java.util.EnumSet.noneOf(ColorJugador.class);
        for (Jugador jugador : juego.getJugadores()) {
            ocupados.add(jugador.getColor());
        }
        for (ColorJugador color : ColorJugador.values()) {
            if (!ocupados.contains(color)) {
                if (!registrarJugador(new Jugador(
                        idJugador, nombre, idAvatar, color, juego.getNumeroFichasPorJugador()))) {
                    throw new IllegalStateException("No se pudo registrar al jugador");
                }
                return;
            }
        }
        throw new IllegalStateException("No hay colores disponibles para el jugador");
    }

    @Override
    public synchronized boolean retirarJugadorDesconectado(String idJugador) {
        if (!juego.retirarJugadorDesconectado(idJugador)) {
            return false;
        }
        version++;
        return true;
    }

    @Override
    public synchronized boolean iniciarPartida() {
        if (!"ESPERANDO_JUGADORES".equals(juego.obtenerEstadoJuego())
                || juego.getJugadores().size() < 2) {
            return false;
        }
        juego.iniciarPartida();
        version++;
        return true;
    }

    @Override
    public synchronized int obtenerCantidadJugadores() {
        return juego.getJugadores().size();
    }

    @Override
    public synchronized int obtenerCapacidadJugadores() {
        return juego.getCapacidadJugadores();
    }

    // ==================================================================
    // CU INICIAR PARTIDA
    // ==================================================================

    /** SD-02: valida y registra la solicitud. @return null si se aceptó; si no, el motivo. */
    private String procesarSolicitudInicio(String idJugador) {
        String motivo = juego.validarSolicitudInicio(idJugador);
        if (motivo == null) {
            juego.solicitarInicio(idJugador);
        }
        return motivo;
    }

    /** SD-03: valida y registra la confirmación (si es la última, la partida inicia). */
    private String procesarConfirmacionInicio(String idJugador) {
        String motivo = juego.validarConfirmacionInicio(idJugador);
        if (motivo == null) {
            juego.confirmarInicio(idJugador);
        }
        return motivo;
    }

    /**
     * SD-04: inscribe a un jugador. La firma definitiva la decide el CU Unirse a
     * partida; lo que importa para Iniciar partida es que pase por Juego.agregarJugador
     * (reinicio de confirmaciones / inicio automático con 4) y que suba la versión
     * para que el Host difunda el estado nuevo.
     */
    public synchronized void inscribirJugador(Jugador jugador) {
        juego.agregarJugador(jugador);
        version++;
    }

    // ==================================================================
    // CU EJECUTAR TURNO (lógica de reglas)
    // ==================================================================

    /** Lanza el dado y registra el resultado del turno. */
    private void lanzarYRegistrar() {
        Turno turno = juego.getTurno();
        int valor = dado.lanzar();
        turno.registrarTirada(valor);

        if (turno.esTercerSeis()) {
            // El tercer seis cancela el turno y devuelve la última ficha movida.
            String idUltimaFicha = turno.obtenerUltimaFicha();
            if (idUltimaFicha != null) {
                juego.getTablero().regresarUltimaFicha(idUltimaFicha);
            }
            turno.cancelarTurno();
            juego.avanzarTurno();
        } else {
            resolverContinuacion();
        }
    }

    /** Mueve una ficha y aplica las reglas correspondientes. */
    private void moverYAplicarReglas(String idJugador, String idFicha) {
        Turno turno = juego.getTurno();
        Tablero tablero = juego.getTablero();

        int destino = reglasMovimiento.calcularDestino(juego, idFicha);
        boolean saleDeBase = reglasMovimiento.esSalida(juego, idFicha);
        boolean llegaMeta = reglasMovimiento.esLlegadaExacta(juego, idFicha, destino);
        turno.consumirAccion();

        // Captura una ficha rival si corresponde.
        String idVictima = reglasMovimiento.obtenerFichaCapturable(juego, idFicha, destino);
        if (idVictima != null) {
            tablero.capturarFicha(idVictima);
            turno.agregarBonoCaptura(idFicha);
        }

        if (saleDeBase) {
            tablero.sacarFicha(idFicha);
        } else if (llegaMeta) {
            tablero.llevarAMeta(idFicha);
            turno.agregarBonoMeta(idFicha);
        } else {
            tablero.moverFicha(idFicha, destino);     // incluye rebote
        }
        turno.registrarMovimiento(idFicha);

        if (juego.comprobarVictoria(idJugador)) {
            juego.finalizar(idJugador);
        } else {
            resolverContinuacion();
        }
    }

    /** Resuelve las acciones restantes del turno. */
    private void resolverContinuacion() {
        Turno turno = juego.getTurno();

        // Consume acciones sin movimientos legales hasta encontrar una acción jugable.
        while (turno.hayAccionPendiente() && !Turno.ESPERANDO_MOVIMIENTO.equals(turno.getFase())) {
            List<String> opciones = reglasMovimiento.obtenerFichasMovibles(juego);
            juego.guardarOpciones(opciones);
            if (opciones.isEmpty()) {
                turno.consumirAccion(); // Se pierde esta acción si ninguna ficha puede usarla.
            } else {
                turno.esperarMovimiento();
            }
        }

        switch (turno.resolverContinuacion()) {
            case Turno.MOVER:
                break;                          // se espera la selección de ficha
            case Turno.REPETIR:
                juego.guardarOpciones(new ArrayList<>());
                turno.habilitarLanzamiento();   // sacó 6: vuelve a tirar
                break;
            default:
                juego.avanzarTurno();           // CAMBIAR
                break;
        }
    }

    // ==================================================================
    // CONSULTAS (IPartidaLectura)
    // ==================================================================

    @Override
    public synchronized int obtenerValorDado() {
        return juego.obtenerValorDado();
    }

    @Override
    public synchronized String obtenerJugadorActual() {
        return juego.obtenerJugadorActual();
    }

    @Override
    public synchronized List<String> obtenerFichasMovibles() {
        return juego.obtenerFichasMovibles();
    }

    @Override
    public synchronized Map<String, Integer> obtenerPosiciones() {
        return juego.obtenerPosiciones();
    }

    @Override
    public synchronized Map<String, String> obtenerColoresJugadores() {
        return juego.obtenerColoresJugadores();
    }

    @Override
    public synchronized Map<String, String> obtenerNombresJugadores() {
        return juego.obtenerNombresJugadores();
    }

    @Override
    public synchronized Map<String, Integer> obtenerAvataresJugadores() {
        return juego.obtenerAvataresJugadores();
    }

    @Override
    public synchronized String obtenerEstadoJuego() {
        return juego.obtenerEstadoJuego();
    }

    @Override
    public synchronized String obtenerSolicitanteInicio() {
        return juego.obtenerSolicitanteInicio();
    }

    @Override
    public synchronized List<String> obtenerJugadoresConfirmados() {
        return juego.obtenerJugadoresConfirmados();
    }

    @Override
    public synchronized String obtenerGanador() {
        return juego.getIdGanador();
    }

    @Override
    public synchronized int obtenerCasillasSegurasPorAla() {
        return juego.getTablero().getNumCasillasSegurasPorAla();
    }

    @Override
    public synchronized Map<String, Integer> obtenerTablaPosicionesFinales() {
        return juego.calcularTablaPosiciones();
    }

    // ==================================================================
    // Personalizar Jugador
    // ==================================================================

    @Override
    public synchronized Optional<PerfilJugador> obtenerPerfilJugador() {
        return Optional.ofNullable(perfilGuardado);
    }

    @Override
    public synchronized PerfilJugador obtenerPerfilParaEdicion() {
        return perfilGuardado != null ? perfilGuardado : crearPerfilInicial();
    }

    @Override
    public List<Avatar> obtenerAvatares() {
        return catalogoAvatares.obtenerTodos();
    }

    @Override
    public List<ColorFicha> obtenerColores() {
        return paletaColores.obtenerTodos();
    }

    @Override
    public synchronized ResultadoValidacion guardarPerfilJugador(String nombre, String idAvatar,
            String idColorPropio, List<String> idsColoresRivales) {
        List<String> errores = new ArrayList<>();

        // Un id nulo significa "sin seleccionar" (lo reporta PerfilJugador.validar());
        // un id no nulo que no existe en el catálogo es un dato corrupto.
        Avatar avatar = null;
        if (idAvatar != null) {
            avatar = catalogoAvatares.buscarPorId(idAvatar).orElse(null);
            if (avatar == null) {
                errores.add("El avatar seleccionado no existe.");
            }
        }
        ColorFicha colorPropio = null;
        if (idColorPropio != null) {
            colorPropio = paletaColores.buscarPorId(idColorPropio).orElse(null);
            if (colorPropio == null) {
                errores.add("El color propio seleccionado no existe en la paleta.");
            }
        }
        Optional<List<ColorFicha>> rivales = resolverColores(idsColoresRivales);
        if (!rivales.isPresent()) {
            errores.add("Alguno de los colores de contrincantes no existe en la paleta.");
        }
        if (!errores.isEmpty()) {
            return ResultadoValidacion.conErrores(errores);
        }

        PerfilJugador candidato = new PerfilJugador(nombre, avatar, colorPropio, rivales.get());
        ResultadoValidacion resultado = candidato.validar();
        if (resultado.esValido()) {
            perfilGuardado = candidato;
        }
        return resultado;
    }

    private PerfilJugador crearPerfilInicial() {
        List<ColorFicha> iniciales = paletaColores.obtenerPrimeros(1 + PerfilJugador.CANTIDAD_RIVALES);
        return new PerfilJugador("", catalogoAvatares.obtenerPrimero(), iniciales.get(0),
                iniciales.subList(1, iniciales.size()));
    }

    /** Vacío si algún id no nulo no existe; un id nulo se conserva como null (sin seleccionar). */
    private Optional<List<ColorFicha>> resolverColores(List<String> ids) {
        List<ColorFicha> colores = new ArrayList<>();
        if (ids == null) {
            return Optional.of(colores);
        }
        for (String id : ids) {
            if (id == null) {
                colores.add(null);
                continue;
            }
            Optional<ColorFicha> color = paletaColores.buscarPorId(id);
            if (!color.isPresent()) {
                return Optional.empty();
            }
            colores.add(color.get());
        }
        return Optional.of(colores);
    }
}
