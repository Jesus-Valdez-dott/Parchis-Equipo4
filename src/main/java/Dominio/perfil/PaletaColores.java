package Dominio.perfil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Paleta fija de 12 colores. Replica, en el mismo orden y con los mismos valores
 * RGB, Presentacion.estilo.Estilo.PALETA_JUGADOR (pantalla "Color" del
 * Storyboard), de modo que la posicion i de la vista corresponde a la posicion i
 * de esta paleta. Los primeros cuatro se usan como valores iniciales.
 */
public class PaletaColores {

    private final List<ColorFicha> colores;

    public PaletaColores() {
        List<ColorFicha> lista = new ArrayList<>();
        lista.add(new ColorFicha("rojo", "Rojo", 0xD8252B));
        lista.add(new ColorFicha("naranja", "Naranja", 0xF07C01));
        lista.add(new ColorFicha("amarillo", "Amarillo", 0xF1CA25));
        lista.add(new ColorFicha("lima", "Lima", 0x99CF31));
        lista.add(new ColorFicha("turquesa", "Turquesa", 0x29B497));
        lista.add(new ColorFicha("celeste", "Celeste", 0x54AFDE));
        lista.add(new ColorFicha("azul", "Azul", 0x484CB0));
        lista.add(new ColorFicha("morado", "Morado", 0x7D3CB2));
        lista.add(new ColorFicha("magenta", "Magenta", 0xB12399));
        lista.add(new ColorFicha("cafe", "Caf\u00e9", 0x603C24));
        lista.add(new ColorFicha("verde", "Verde oscuro", 0x053002));
        lista.add(new ColorFicha("negro", "Negro", 0x000000));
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
