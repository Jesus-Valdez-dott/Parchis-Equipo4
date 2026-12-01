package Presentacion.personalizacion;

import Aplicacion.dto.AvatarDTO;
import Aplicacion.dto.ColorDTO;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Instantanea inmutable de lo que la vista necesita dibujar. La vista no puede
 * alterar el modelo ni ve sus metodos de escritura.
 */
public final class DatosVistaPersonalizacion {

    private final String nombre;
    private final String idAvatar;
    private final String idColorPropio;
    private final List<String> idsColoresRivales;
    private final List<AvatarDTO> avatares;
    private final List<ColorDTO> colores;
    private final List<String> errores;
    private final EstadoPantalla estado;
    private final SeccionPersonalizacion seccion;
    private final int posicionColorActiva;

    public DatosVistaPersonalizacion(String nombre, String idAvatar, String idColorPropio,
            List<String> idsColoresRivales, List<AvatarDTO> avatares, List<ColorDTO> colores,
            List<String> errores, EstadoPantalla estado, SeccionPersonalizacion seccion,
            int posicionColorActiva) {
        this.nombre = nombre;
        this.idAvatar = idAvatar;
        this.idColorPropio = idColorPropio;
        this.idsColoresRivales = copiaInmutable(idsColoresRivales);
        this.avatares = copiaInmutable(avatares);
        this.colores = copiaInmutable(colores);
        this.errores = copiaInmutable(errores);
        this.estado = estado;
        this.seccion = seccion;
        this.posicionColorActiva = posicionColorActiva;
    }

    private static <T> List<T> copiaInmutable(List<T> origen) {
        return Collections.unmodifiableList(origen == null ? new ArrayList<T>() : new ArrayList<>(origen));
    }

    public String getNombre() {
        return nombre;
    }

    public String getIdAvatar() {
        return idAvatar;
    }

    public String getIdColorPropio() {
        return idColorPropio;
    }

    /** Colores de los 3 contrincantes, en orden; un elemento nulo significa "sin seleccionar". */
    public List<String> getIdsColoresRivales() {
        return idsColoresRivales;
    }

    public List<AvatarDTO> getAvatares() {
        return avatares;
    }

    public List<ColorDTO> getColores() {
        return colores;
    }

    public List<String> getErrores() {
        return errores;
    }

    public EstadoPantalla getEstado() {
        return estado;
    }

    public SeccionPersonalizacion getSeccion() {
        return seccion;
    }

    /** Jugador (0 = tu, 1..3 = contrincantes) al que se asignara el proximo color elegido. */
    public int getPosicionColorActiva() {
        return posicionColorActiva;
    }

    /**
     * Marca que se dibuja sobre un color: numero(s) de jugador que lo tienen
     * (1 = tu, 2 a 4 = contrincantes). Si dos jugadores lo repiten, se juntan
     * los digitos (por ejemplo "13"). Cadena vacia si nadie lo eligio.
     */
    public String marcaDeColor(String idColor) {
        StringBuilder marca = new StringBuilder();
        if (idColor == null) {
            return "";
        }
        if (idColor.equals(idColorPropio)) {
            marca.append('1');
        }
        for (int i = 0; i < idsColoresRivales.size(); i++) {
            if (idColor.equals(idsColoresRivales.get(i))) {
                marca.append(i + 2);
            }
        }
        return marca.toString();
    }
}
