package Aplicacion.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Resultado de guardar el perfil: si fue valido y, si no, los mensajes de error. Inmutable. */
public final class ResultadoPersonalizacionDTO {

    private final boolean valido;
    private final List<String> errores;

    public ResultadoPersonalizacionDTO(boolean valido, List<String> errores) {
        this.valido = valido;
        this.errores = Collections.unmodifiableList(
                errores == null ? new ArrayList<String>() : new ArrayList<>(errores));
    }

    public boolean isValido() {
        return valido;
    }

    public List<String> getErrores() {
        return errores;
    }
}
