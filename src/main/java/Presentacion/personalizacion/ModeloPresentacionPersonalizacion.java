package Presentacion.personalizacion;

import Aplicacion.dto.AvatarDTO;
import Aplicacion.dto.ColorDTO;
import Aplicacion.dto.ConfiguracionPersonalizacionDTO;
import Aplicacion.dto.PerfilDTO;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * model del MVC de Personalizar Jugador. Guarda el borrador editable del
 * perfil mientras el jugador navega entre Nombre, Avatar y Color, y es el
 * sujeto del patron Observer. No importa Swing ni Dominio.
 *
 * Cada cambio limpia los errores anteriores, salvo establecerErrores, para que
 * un aviso de validacion se muestre una sola vez.
 */
public class ModeloPresentacionPersonalizacion implements IModeloLectura {

    /** Jugadores en la pantalla Color: 0 = el jugador local, 1 a 3 = contrincantes. */
    public static final int CANTIDAD_RIVALES = 3;
    private static final int RANURAS_COLOR = 1 + CANTIDAD_RIVALES;

    private String nombre = "";
    private String idAvatar;
    private String idColorPropio;
    private final List<String> idsColoresRivales = new ArrayList<>(Collections.<String>nCopies(CANTIDAD_RIVALES, null));
    private List<AvatarDTO> avatares = Collections.emptyList();
    private List<ColorDTO> colores = Collections.emptyList();
    private List<String> errores = Collections.emptyList();
    private EstadoPantalla estado = EstadoPantalla.EDITANDO;
    private SeccionPersonalizacion seccion = SeccionPersonalizacion.NOMBRE;
    private int posicionColorActiva = 0;
    private final List<IObservadorPersonalizacion> observadores = new CopyOnWriteArrayList<>();

    // ==================================================================
    // OBSERVER
    // ==================================================================

    @Override
    public void agregarObservador(IObservadorPersonalizacion observador) {
        observadores.add(Objects.requireNonNull(observador, "observador"));
    }

    @Override
    public void quitarObservador(IObservadorPersonalizacion observador) {
        observadores.remove(observador);
    }

    /** Avisa a los observadores fuera del bloqueo, para que la vista no corra dentro de la seccion critica. */
    protected void notificarCambio() {
        for (IObservadorPersonalizacion o : observadores) {
            o.actualizar();
        }
    }

    private void modificar(Runnable cambio) {
        synchronized (this) {
            cambio.run();
        }
        notificarCambio();
    }

    // ==================================================================
    // Escritura (la usa el controlador)
    // ==================================================================

    /** Carga el perfil a editar y los catalogos; reinicia la pantalla en Nombre. */
    public void cargarConfiguracion(ConfiguracionPersonalizacionDTO configuracion) {
        Objects.requireNonNull(configuracion, "configuracion");
        modificar(() -> {
            PerfilDTO perfil = configuracion.getPerfil();
            nombre = perfil.getNombre() == null ? "" : perfil.getNombre();
            idAvatar = perfil.getIdAvatar();
            idColorPropio = perfil.getIdColorPropio();
            for (int i = 0; i < CANTIDAD_RIVALES; i++) {
                idsColoresRivales.set(i, i < perfil.getIdsColoresRivales().size()
                        ? perfil.getIdsColoresRivales().get(i) : null);
            }
            avatares = configuracion.getAvatares();
            colores = configuracion.getColores();
            errores = Collections.emptyList();
            estado = EstadoPantalla.EDITANDO;
            seccion = SeccionPersonalizacion.NOMBRE;
            posicionColorActiva = 0;
        });
    }

    public void establecerSeccion(SeccionPersonalizacion nueva) {
        Objects.requireNonNull(nueva, "seccion");
        boolean cambio;
        synchronized (this) {
            cambio = nueva != seccion;
            if (cambio) {
                seccion = nueva;
                errores = Collections.emptyList();
                if (nueva == SeccionPersonalizacion.COLOR) {
                    posicionColorActiva = 0;   // al entrar a Color se empieza por "1" (tu color)
                }
            }
        }
        if (cambio) {
            notificarCambio();
        }
    }

    public void establecerNombre(String nuevo) {
        modificar(() -> {
            nombre = nuevo == null ? "" : nuevo;
            errores = Collections.emptyList();
        });
    }

    public void establecerAvatar(String id) {
        modificar(() -> {
            idAvatar = id;
            errores = Collections.emptyList();
        });
    }

    public void establecerColorPropio(String id) {
        modificar(() -> {
            idColorPropio = id;
            errores = Collections.emptyList();
        });
    }

    /** @param posicion 0 a 2 (contrincante 1 a 3) */
    public void establecerColorRival(int posicion, String id) {
        if (posicion < 0 || posicion >= CANTIDAD_RIVALES) {
            throw new IndexOutOfBoundsException("posicion de rival fuera de rango: " + posicion);
        }
        modificar(() -> {
            idsColoresRivales.set(posicion, id);
            errores = Collections.emptyList();
        });
    }

    /**
     * Asigna el color al jugador activo (1 = tu, 2 a 4 = contrincantes) y pasa
     * al siguiente de forma circular. Asi cada clic en la pantalla Color
     * reparte un color sin necesitar controles adicionales.
     */
    public void asignarColorActivo(String id) {
        modificar(() -> {
            if (posicionColorActiva == 0) {
                idColorPropio = id;
            } else {
                idsColoresRivales.set(posicionColorActiva - 1, id);
            }
            posicionColorActiva = (posicionColorActiva + 1) % RANURAS_COLOR;
            errores = Collections.emptyList();
        });
    }

    public void establecerErrores(List<String> nuevos) {
        modificar(() -> errores = new ArrayList<>(nuevos == null ? Collections.<String>emptyList() : nuevos));
    }

    public void marcarGuardado() {
        modificar(() -> {
            estado = EstadoPantalla.GUARDADO;
            errores = Collections.emptyList();
        });
    }

    public void marcarCancelado() {
        modificar(() -> {
            estado = EstadoPantalla.CANCELADO;
            errores = Collections.emptyList();
        });
    }

    // ==================================================================
    // Lectura
    // ==================================================================

    /** Borrador actual como DTO, listo para enviarlo a Aplicacion. */
    public synchronized PerfilDTO obtenerBorrador() {
        return new PerfilDTO(nombre, idAvatar, idColorPropio, idsColoresRivales);
    }

    @Override
    public synchronized DatosVistaPersonalizacion obtenerDatosVista() {
        return new DatosVistaPersonalizacion(nombre, idAvatar, idColorPropio, idsColoresRivales,
                avatares, colores, errores, estado, seccion, posicionColorActiva);
    }
}
