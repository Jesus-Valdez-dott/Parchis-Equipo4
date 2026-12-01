package Dominio.perfil;

import java.util.Objects;

/**
 * Color de la paleta. Objeto de valor inmutable: su identidad es el
 * identificador. {@code valor} es el color en formato RGB (0xRRGGBB), sin
 * depender de java.awt para mantener el Dominio libre de la interfaz grafica.
 */
public final class ColorFicha {

    private final String identificador;
    private final String nombre;
    private final int valor;

    public ColorFicha(String identificador, String nombre, int valor) {
        this.identificador = Objects.requireNonNull(identificador, "identificador");
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.valor = valor;
    }

    public String getIdentificador() {
        return identificador;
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
        if (!(otro instanceof ColorFicha)) {
            return false;
        }
        return identificador.equals(((ColorFicha) otro).identificador);
    }

    @Override
    public int hashCode() {
        return identificador.hashCode();
    }

    @Override
    public String toString() {
        return "ColorFicha[" + identificador + "]";
    }
}
