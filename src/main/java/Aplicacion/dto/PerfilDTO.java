package Aplicacion.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Perfil del jugador tal como viaja entre Presentacion y Aplicacion.
 * Inmutable; solo contiene tipos simples (nada de Dominio). Un identificador
 * nulo significa "sin seleccionar".
 */
public final class PerfilDTO {

    private final String nombre;
    private final String idAvatar;
    private final String idColorPropio;
    private final List<String> idsColoresRivales;

    public PerfilDTO(String nombre, String idAvatar, String idColorPropio,
            List<String> idsColoresRivales) {
        this.nombre = nombre;
        this.idAvatar = idAvatar;
        this.idColorPropio = idColorPropio;
        List<String> copia = idsColoresRivales == null
                ? new ArrayList<String>() : new ArrayList<>(idsColoresRivales);
        this.idsColoresRivales = Collections.unmodifiableList(copia);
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

    public List<String> getIdsColoresRivales() {
        return idsColoresRivales;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof PerfilDTO)) {
            return false;
        }
        PerfilDTO p = (PerfilDTO) otro;
        return Objects.equals(nombre, p.nombre)
                && Objects.equals(idAvatar, p.idAvatar)
                && Objects.equals(idColorPropio, p.idColorPropio)
                && idsColoresRivales.equals(p.idsColoresRivales);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre, idAvatar, idColorPropio, idsColoresRivales);
    }

    @Override
    public String toString() {
        return "PerfilDTO[" + nombre + ", " + idAvatar + ", " + idColorPropio + ", "
                + idsColoresRivales + "]";
    }
}
