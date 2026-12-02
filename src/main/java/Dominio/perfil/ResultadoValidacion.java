package Dominio.perfil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resultado de validar un perfil. Los datos invalidos son un caso esperado,
 * no una excepcion: se informan todos los errores a la vez.
 */
public final class ResultadoValidacion {

    private final List<String> errores;

    private ResultadoValidacion(List<String> errores) {
        this.errores = Collections.unmodifiableList(new ArrayList<>(errores));
    }

    public static ResultadoValidacion exitoso() {
        return new ResultadoValidacion(Collections.<String>emptyList());
    }

    /** Si la lista es nula o vacia, el resultado es exitoso. */
    public static ResultadoValidacion conErrores(List<String> errores) {
        if (errores == null || errores.isEmpty()) {
            return exitoso();
        }
        return new ResultadoValidacion(errores);
    }

    public boolean esValido() {
        return errores.isEmpty();
    }

    public List<String> getErrores() {
        return errores;
    }
}
