package Dominio.perfil;

import java.util.Objects;

/**
 * Avatar disponible para el jugador. Objeto de valor inmutable: su identidad
 * es el identificador.
 */
public final class Avatar {

    private final String identificador;
    private final String rutaImagen;

    public Avatar(String identificador, String rutaImagen) {
        this.identificador = Objects.requireNonNull(identificador, "identificador");
        this.rutaImagen = Objects.requireNonNull(rutaImagen, "rutaImagen");
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Avatar)) {
            return false;
        }
        return identificador.equals(((Avatar) otro).identificador);
    }

    @Override
    public int hashCode() {
        return identificador.hashCode();
    }

    @Override
    public String toString() {
        return "Avatar[" + identificador + "]";
    }
}
