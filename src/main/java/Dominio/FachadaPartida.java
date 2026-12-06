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
    private String mensajeEvento;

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
        this.mensajeEvento = null;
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
        this.mensajeEvento = null;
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
            mensajeEvento = lanzarYRegistrar(idJugador);
        } else if (MOVER_FICHA.equals(tipoAccion)) {
            if (!juego.puedeMover(idJugador, idFicha)
                    || !reglasMovimiento.esMovimientoValido(juego, idFicha)) {
                return ResultadoAccion.rechazado("La ficha no puede moverse ahora", version);
            }
            mensajeEvento = moverYAplicarReglas(idJugador, idFicha);
        } else if (SOLICITAR_INICIO.equals(tipoAccion)) {
            String motivo = procesarSolicitudInicio(idJugador);   // CU Iniciar partida (SD-02)
            if (motivo != null) {
                return ResultadoAccion.rechazado(motivo, version);
            }
            mensajeEvento = nombreJugador(idJugador) + " propuso iniciar la partida.";
        } else if (CONFIRMAR_INICIO.equals(tipoAccion)) {
            String motivo = procesarConfirmacionInicio(idJugador); // CU Iniciar partida (SD-03)
            if (motivo != null) {
                return ResultadoAccion.rechazado(motivo, version);
            }
            mensajeEvento = "EN_CURSO".equals(juego.obtenerEstadoJuego())
                    ? "Todos confirmaron. ¡Que empiece la partida!"
                    : nombreJugador(idJugador) + " confirmó para iniciar.";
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
    public synchronized String obtenerMensajeEvento() {
        return mensajeEvento;
    }

    @Override
    public synchronized boolean registrarJugador(Jugador jugador) {
        if (!juego.agregarJugador(jugador)) {
            return false;
        }
        mensajeEvento = null;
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
        boolean enCurso = "EN_CURSO".equals(juego.obtenerEstadoJuego());
        if (!juego.retirarJugadorDesconectado(idJugador)) {
            return false;
        }
        mensajeEvento = null;
        if (enCurso) {
            mensajeEvento = nombreJugador(idJugador) + " abandonó la partida.";
            if ("FINALIZADO".equals(juego.obtenerEstadoJuego())) {
                mensajeEvento += " " + nombreJugador(juego.getIdGanador()) + " gana por ser el único jugador.";
            }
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
        mensajeEvento = null;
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
        mensajeEvento = null;
        version++;
    }

    // ==================================================================
    // CU EJECUTAR TURNO (lógica de reglas)
    // ==================================================================

    /** Lanza el dado y registra el resultado del turno. */
    private String lanzarYRegistrar(String idJugador) {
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
            return nombreJugador(idJugador) + " sacó tres 6 seguidos: pierde el turno"
                    + (idUltimaFicha == null ? "." : " y su última ficha vuelve a la base.");
        } else {
            resolverContinuacion();
        }
        if (!idJugador.equals(juego.obtenerJugadorActual())) {
            return nombreJugador(idJugador) + " sacó " + valor
                    + " y no tenía movimientos posibles. Pasa el turno.";
        }
        if (valor == 6) {
            return nombreJugador(idJugador) + " sacó 6. ¡Vuelve a tirar!";
        }
        return nombreJugador(idJugador) + " sacó " + valor + ".";
    }

    /**
     * Aviso cuando la ficha se pasa de la meta: avanza hasta el centro y
     * regresa los pasos que sobran, así que puede quedar adelante, atrás
     * o en la misma casilla.
     */
    private static String textoRebote(String jugador, String tipoAccion, int pasos, int cambio) {
        String uso = AccionPendiente.BONO_CAPTURA.equals(tipoAccion) ? "usó su bono de captura (20)"
                : AccionPendiente.BONO_META.equals(tipoAccion) ? "usó su bono de meta (10)"
                : "usó su " + pasos;
        String resultado;
        if (cambio == 0) {
            resultado = "quedó en la misma casilla";
        } else if (cambio > 0) {
            resultado = "avanzó " + cambio + (cambio == 1 ? " casilla" : " casillas");
        } else {
            resultado = "retrocedió " + (-cambio) + (cambio == -1 ? " casilla" : " casillas");
        }
        return jugador + " " + uso + ", rebotó en la meta y " + resultado + ".";
    }

    /** Mueve una ficha y aplica las reglas correspondientes. */
    private String moverYAplicarReglas(String idJugador, String idFicha) {
        Turno turno = juego.getTurno();
        Tablero tablero = juego.getTablero();

        AccionPendiente accion = turno.obtenerAccionActual();
        String tipoAccion = accion != null ? accion.getTipo() : AccionPendiente.DADO;
        int pasos = accion != null ? accion.getPasos() : 0;
        int destino = reglasMovimiento.calcularDestino(juego, idFicha);
        boolean saleDeBase = reglasMovimiento.esSalida(juego, idFicha);
        boolean llegaMeta = reglasMovimiento.esLlegadaExacta(juego, idFicha, destino);
        Ficha ficha = tablero.obtenerFicha(idFicha);
        List<Ficha> fichasEnOrigen = ficha != null && ficha.getPosicion() >= 1 && ficha.getPosicion() <= 68
                ? tablero.obtenerFichasEnCasilla(ficha.getPosicion()) : List.of();
        boolean rompeBarrera = fichasEnOrigen.size() == 2
                && fichasEnOrigen.get(0).getColor() == fichasEnOrigen.get(1).getColor();
        int distanciaInicial = ficha != null ? ficha.getDistanciaRecorrida() : 0;
        boolean rebota = !saleDeBase && !llegaMeta && distanciaInicial + pasos > Ficha.DISTANCIA_TOTAL_META;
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

        List<String> eventos = new ArrayList<>();
        if (saleDeBase) {
            eventos.add(nombreJugador(idJugador) + " sacó una ficha de la base.");
        } else if (rebota) {
            eventos.add(textoRebote(nombreJugador(idJugador), tipoAccion, pasos, destino - distanciaInicial));
        } else if (AccionPendiente.BONO_CAPTURA.equals(tipoAccion)) {
            eventos.add(nombreJugador(idJugador) + " avanzó 20 casillas con su bono de captura.");
        } else if (AccionPendiente.BONO_META.equals(tipoAccion)) {
            eventos.add(nombreJugador(idJugador) + " avanzó 10 casillas con su bono de meta.");
        } else if (llegaMeta) {
            eventos.add(nombreJugador(idJugador) + " llegó a la meta.");
        } else {
            eventos.add(nombreJugador(idJugador) + " avanzó " + pasos + " casillas.");
        }
        if (idVictima != null) {
            eventos.add("Capturó a " + nombreJugador(duenoDeFicha(idVictima))
                    + " y obtiene 20 casillas extra.");
        }
        if (llegaMeta) {
            eventos.add("Obtiene 10 casillas extra para otra ficha.");
        }
        if (rompeBarrera) {
            eventos.add("Abrió su barrera.");
        }

        if (juego.comprobarVictoria(idJugador)) {
            juego.finalizar(idJugador);
            eventos.add(nombreJugador(idJugador) + " completó todas sus fichas. ¡Ganó la partida!");
        } else {
            resolverContinuacion();
        }
        return String.join(" ", eventos);
    }

    private String nombreJugador(String idJugador) {
        Jugador jugador = juego.buscarJugador(idJugador);
        return jugador != null ? jugador.getNombre() : idJugador;
    }

    private static String duenoDeFicha(String idFicha) {
        int separador = idFicha.lastIndexOf("_F");
        return separador > 0 ? idFicha.substring(0, separador) : idFicha;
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
    public synchronized int obtenerNumeroSalida() {
        return juego.getTablero().getNumeroSalida();
    }

    @Override
    public synchronized List<Integer> obtenerCasillasSeguras() {
        return juego.getTablero().obtenerCasillasSeguras();
    }

    @Override
    public synchronized Map<String, Integer> obtenerCasillasSalida() {
        Map<String, Integer> salidas = new java.util.LinkedHashMap<>();
        for (Map.Entry<ColorJugador, Integer> e : juego.getTablero().obtenerCasillasDeSalida().entrySet()) {
            salidas.put(e.getKey().name(), e.getValue());
        }
        return salidas;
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
