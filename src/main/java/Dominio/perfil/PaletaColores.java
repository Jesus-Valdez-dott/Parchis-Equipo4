package Dominio.perfil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Paleta fija de 12 colores. Los primeros cuatro (rojo, azul, verde, amarillo)
 * son los colores clasicos del Parchis y se usan como valores iniciales.
 */
public class PaletaColores {

    private final List<ColorFicha> colores;

    public PaletaColores() {
        List<ColorFicha> lista = new ArrayList<>();
        lista.add(new ColorFicha("rojo", "Rojo", 0xE53935));
        lista.add(new ColorFicha("azul", "Azul", 0x1E88E5));
        lista.add(new ColorFicha("verde", "Verde", 0x43A047));
        lista.add(new ColorFicha("amarillo", "Amarillo", 0xFDD835));
        lista.add(new ColorFicha("naranja", "Naranja", 0xFB8C00));
        lista.add(new ColorFicha("morado", "Morado", 0x8E24AA));
        lista.add(new ColorFicha("rosa", "Rosa", 0xEC407A));
        lista.add(new ColorFicha("turquesa", "Turquesa", 0x00ACC1));
        lista.add(new ColorFicha("cafe", "Caf\u00e9", 0x6D4C41));
        lista.add(new ColorFicha("gris", "Gris", 0x757575));
        lista.add(new ColorFicha("negro", "Negro", 0x212121));
        lista.add(new ColorFicha("blanco", "Blanco", 0xFAFAFA));
        this.colores = Collections.unmodifiableList(lista);
    }

    public List<ColorFicha> obtenerTodos() {
        return colores;
    }

    /** Devuelve los primeros {@code cantidad} colores, en el orden de la paleta. */
    public List<ColorFicha> obtenerPrimeros(int cantidad) {
        if (cantidad < 0 || cantidad > colores.size()) {
            throw new IllegalArgumentException(
                    "La cantidad debe estar entre 0 y " + colores.size() + ": " + cantidad);
        }
        return Collections.unmodifiableList(new ArrayList<>(colores.subList(0, cantidad)));
    }

    public Optional<ColorFicha> buscarPorId(String identificador) {
        if (identificador == null) {
            return Optional.empty();
        }
        for (ColorFicha color : colores) {
            if (color.getIdentificador().equals(identificador)) {
                return Optional.of(color);
            }
        }
        return Optional.empty();
    }
}
