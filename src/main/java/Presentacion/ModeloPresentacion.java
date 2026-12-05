package Presentacion;

import Aplicacion.EstadoPartidaDTO;
import Aplicacion.TipoAccion;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * «model» del MVC (capa de Presentación). Guarda la representación LOCAL del
 * estado de la partida (la última instantánea que confirmó el Host) y los
 * avisos para el jugador. Es el sujeto del patrón Observer.
 *
 * @author Jesús
 */
public class ModeloPresentacion {

    private final String miIdJugador;
    private EstadoPartidaDTO estado;   // null hasta que llega el primer estado del Host
    private int version = -1;
    private String aviso;
    private final List<ObservadorModelo> observadores = new CopyOnWriteArrayList<>();

    public ModeloPresentacion(String miIdJugador) {
        this.miIdJugador = miIdJugador;
    }

    // ==================================================================
    // OBSERVER
    // ==================================================================

    public void agregarObservador(ObservadorModelo observador) {
        observadores.add(observador);
    }

    public void eliminarObservador(ObservadorModelo observador) {
        observadores.remove(observador);
    }

    private void notificarCambio() {
        for (ObservadorModelo o : observadores) {
            o.notificarCambio();
        }
    }

    private void notificarAviso() {
        for (ObservadorModelo o : observadores) {
            o.notificarAviso();
        }
    }

    // ==================================================================
    // Validación local de acciones
    // ==================================================================

    /**
     * Validación local rápida, antes de molestar al Host.
     * @return null si la acción se puede pedir; si no, el motivo.
     */
    public synchronized String validarAccion(TipoAccion tipoAccion, String idFicha) {
        // Estas comprobaciones evitan peticiones inválidas, pero no sustituyen la validación del Host.
        if (estado == null) {
            return "Esperando el estado de la partida";
        }
        if (tipoAccion == TipoAccion.SOLICITAR_INICIO || tipoAccion == TipoAccion.CONFIRMAR_INICIO) {
            return validarAccionDeInicio(tipoAccion);
        }
        if (!"EN_CURSO".equals(estado.getEstadoJuego())) {
            return "La partida no está en curso";
        }
        if (!miIdJugador.equals(estado.getJugadorActual())) {
            return "No es tu turno";
        }
        if (tipoAccion == TipoAccion.LANZAR_DADO && !estado.getFichasMovibles().isEmpty()) {
            return "Primero elige qué ficha mover";
        }
        if (tipoAccion == TipoAccion.MOVER_FICHA && !estado.getFichasMovibles().contains(idFicha)) {
            return "Esa ficha no se puede mover";
        }
        return null;
    }

    /**
     * CU Iniciar partida: la misma validación que hará el Host, pero con la
     * copia local. Si dos peers compiten, el Host decide (SD-02).
     */
    private String validarAccionDeInicio(TipoAccion tipoAccion) {
        if (!"ESPERANDO_JUGADORES".equals(estado.getEstadoJuego())) {
            return "La partida ya inició";
        }
        if (!estado.getNombresJugadores().containsKey(miIdJugador)) {
            return "No estás inscrito en la partida";
        }
        if (tipoAccion == TipoAccion.SOLICITAR_INICIO) {
            if (estado.getNombresJugadores().size() < 2) {
                return "Se necesitan al menos 2 jugadores para iniciar";
            }
            if (estado.getSolicitanteInicio() != null) {
                return "Ya hay una solicitud para iniciar la partida";
            }
        } else {
            if (estado.getSolicitanteInicio() == null) {
                return "Nadie ha pedido iniciar la partida";
            }
            if (estado.getJugadoresConfirmados().contains(miIdJugador)) {
                return "Ya confirmaste el inicio";
            }
        }
        return null;
    }

    // ==================================================================
    // Actualización del estado y avisos
    // ==================================================================

    /** Reemplaza la representación local y avisa a la vista. */
    public void reemplazarEstado(EstadoPartidaDTO instantanea, int version) {
        synchronized (this) {
            this.estado = instantanea;
            this.version = version;
            this.aviso = null;
        }
        // Notifica fuera del bloqueo para que la vista no se ejecute dentro de la sección crítica.
        notificarCambio();
    }

    /** Guarda el aviso, conserva el estado y avisa a la vista. */
    public void registrarAviso(String motivo) {
        synchronized (this) {
            this.aviso = motivo;
        }
        notificarAviso();
    }

    /** Devuelve los datos que la vista va a dibujar. */
    public synchronized DatosVista obtenerDatosVista() {
        if (estado == null) {
            return new DatosVista(miIdJugador, false, 0, null, null, null, null,
                    null, null, 3, null, null, null, null, null, aviso, version, null);
        }
        return new DatosVista(miIdJugador, true, estado.getValorDado(), estado.getJugadorActual(),
                estado.getFichasMovibles(), estado.getPosiciones(), estado.getColoresJugadores(),
                estado.getNombresJugadores(), estado.getAvataresJugadores(),
                estado.getCasillasSegurasPorAla(),
                estado.getPosicionesFinales(),
                estado.getEstadoJuego(), estado.getGanador(),
                estado.getSolicitanteInicio(), estado.getJugadoresConfirmados(), aviso, version,
                estado.getMensajeEvento(), estado.getNumeroSalida(),
                estado.getCasillasSeguras(), estado.getCasillasSalida());
    }

    /** Estado del juego de la última instantánea (null si aún no llega). */
    public synchronized String getEstadoJuego() {
        return estado == null ? null : estado.getEstadoJuego();
    }

    public String getMiIdJugador() {
        return miIdJugador;
    }
}
