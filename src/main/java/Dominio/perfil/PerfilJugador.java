package Dominio.perfil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Perfil local del jugador: nombre, avatar, color propio y los colores con los
 * que vera a sus tres contrincantes. Inmutable; se valida con {@link #validar()}
 * y se reemplaza completo al guardar.
 */
public final class PerfilJugador {

    public static final int NOMBRE_MIN = 3;
    public static final int NOMBRE_MAX = 15;
    public static final int CANTIDAD_RIVALES = 3;

    /**
     * Letras (con acentos y enie), digitos y guion bajo. Los caracteres acentuados
     * van como escapes unicode para no depender de la codificacion del archivo.
     */
    public static final Pattern PATRON_NOMBRE = Pattern.compile(
            "^[A-Za-z0-9_\u00e1\u00e9\u00ed\u00f3\u00fa\u00fc\u00f1"
            + "\u00c1\u00c9\u00cd\u00d3\u00da\u00dc\u00d1]+$");

    private final String nombre;
    private final Avatar avatarElegido;
    private final ColorFicha colorPropio;
    private final List<ColorFicha> coloresRivales;

    public PerfilJugador(String nombre, Avatar avatarElegido, ColorFicha colorPropio,
            List<ColorFicha> coloresRivales) {
        this.nombre = nombre == null ? "" : nombre.trim();
        this.avatarElegido = avatarElegido;
        this.colorPropio = colorPropio;
        List<ColorFicha> copia = coloresRivales == null
                ? new ArrayList<ColorFicha>() : new ArrayList<>(coloresRivales);
        this.coloresRivales = Collections.unmodifiableList(copia);
    }

    /** Valida todas las reglas y acumula los errores. */
    public ResultadoValidacion validar() {
        List<String> errores = new ArrayList<>(validarNombre());
        if (avatarElegido == null) {
            errores.add("Debe seleccionar un avatar.");
        }
        errores.addAll(validarColoresDistintos());
        return ResultadoValidacion.conErrores(errores);
    }

    private List<String> validarNombre() {
        List<String> errores = new ArrayList<>();
        if (nombre.isEmpty()) {
            errores.add("El nombre es obligatorio.");
            return errores;
        }
        if (nombre.length() < NOMBRE_MIN || nombre.length() > NOMBRE_MAX) {
            errores.add("El nombre debe tener entre " + NOMBRE_MIN + " y " + NOMBRE_MAX
                    + " caracteres.");
        }
        if (!PATRON_NOMBRE.matcher(nombre).matches()) {
            errores.add("El nombre solo puede contener letras, n\u00fameros y guion bajo, sin espacios.");
        }
        return errores;
    }

    private List<String> validarColoresDistintos() {
        List<String> errores = new ArrayList<>();
        if (colorPropio == null) {
            errores.add("Debe seleccionar el color de sus fichas.");
        }
        boolean rivalesCompletos = coloresRivales.size() == CANTIDAD_RIVALES
                && !coloresRivales.contains(null);
        if (!rivalesCompletos) {
            errores.add("Debe seleccionar " + CANTIDAD_RIVALES + " colores para sus contrincantes.");
        }

        Set<String> vistos = new HashSet<>();
        boolean repetido = false;
        if (colorPropio != null) {
            vistos.add(colorPropio.getIdentificador());
        }
        for (ColorFicha color : coloresRivales) {
            if (color != null && !vistos.add(color.getIdentificador())) {
                repetido = true;
            }
        }
        if (repetido) {
            errores.add("Los colores no pueden repetirse entre su color y los de sus contrincantes.");
        }
        return errores;
    }

    public String getNombre() {
        return nombre;
    }

    public Avatar getAvatarElegido() {
        return avatarElegido;
    }

    public ColorFicha getColorPropio() {
        return colorPropio;
    }

    public List<ColorFicha> getColoresRivales() {
        return coloresRivales;
    }
}
