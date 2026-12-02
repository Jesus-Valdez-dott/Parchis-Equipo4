package Aplicacion.dto;

import java.util.Objects;

/** Color de la paleta, listo para mostrarse en la vista. {@code valor} es RGB (0xRRGGBB). Inmutable. */
public final class ColorDTO {

    private final String id;
    private final String nombre;
    private final int valor;

    public ColorDTO(String id, String nombre, int valor) {
        this.id = id;
        this.nombre = nombre;
        this.valor = valor;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof ColorDTO)) {
            return false;
        }
        ColorDTO c = (ColorDTO) otro;
        return valor == c.valor && Objects.equals(id, c.id) && Objects.equals(nombre, c.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, valor);
    }
}
