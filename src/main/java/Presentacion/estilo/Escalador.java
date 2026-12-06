package Presentacion.estilo;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Agranda el contenido de una pantalla cuando la ventana crece: escala las
 * fuentes, los tamaños fijados y los márgenes vacíos de cada componente.
 *
 * Los valores originales se guardan en cada componente la primera vez, así el
 * escalado nunca se acumula. Si la pantalla cambia un valor por su cuenta
 * (por ejemplo, otra fuente), ese pasa a ser el nuevo original.
 *
 * @author Equipo 4
 */
public final class Escalador {

    /** Tamaño de contenido para el que se diseñaron las pantallas. */
    public static final int ANCHO_BASE = 1200;
    public static final int ALTO_BASE = 675;
    private static final double ESCALA_MAXIMA = 2.0;

    private static final String ORIGINAL = "escalador.original.";
    private static final String APLICADO = "escalador.aplicado.";
    private static final String FACTOR = "escalador.factor";

    private Escalador() {
    }

    /** Factor para un área de contenido: 1 en el tamaño base, mayor si es más grande. */
    public static double factorPara(int ancho, int alto) {
        double f = Math.min(ancho / (double) ANCHO_BASE, alto / (double) ALTO_BASE);
        return Math.max(1.0, Math.min(ESCALA_MAXIMA, f));
    }

    /** Escala todo el árbol de componentes al factor indicado. */
    public static void aplicar(Component raiz, double factor) {
        if (raiz instanceof JComponent) {
            escalar((JComponent) raiz, factor);
        }
        if (raiz instanceof Container) {
            for (Component hijo : ((Container) raiz).getComponents()) {
                aplicar(hijo, factor);
            }
        }
    }

    /**
     * Factor aplicado al componente (1 si no se ha escalado). Sirve a los
     * componentes que dibujan a mano para agrandar también lo que pintan.
     */
    public static double factorDe(JComponent c) {
        Object f = c.getClientProperty(FACTOR);
        return f instanceof Double ? (Double) f : 1.0;
    }

    private static void escalar(JComponent c, double f) {
        c.putClientProperty(FACTOR, f);
        Font fuente = c.getFont();
        if (fuente != null) {
            Font original = original(c, "fuente", fuente);
            Font escalada = original.deriveFont((float) (original.getSize2D() * f));
            guardarAplicado(c, "fuente", escalada);
            c.setFont(escalada);
        }
        if (c.isPreferredSizeSet()) {
            Dimension original = original(c, "preferido", c.getPreferredSize());
            Dimension d = escalar(original, f);
            guardarAplicado(c, "preferido", d);
            c.setPreferredSize(d);
        }
        if (c.isMinimumSizeSet()) {
            Dimension original = original(c, "minimo", c.getMinimumSize());
            Dimension d = escalar(original, f);
            guardarAplicado(c, "minimo", d);
            c.setMinimumSize(d);
        }
        if (c.isMaximumSizeSet()) {
            Dimension original = original(c, "maximo", c.getMaximumSize());
            Dimension d = escalar(original, f);
            guardarAplicado(c, "maximo", d);
            c.setMaximumSize(d);
        }
        Border borde = c.getBorder();
        if (borde != null && tieneMargenVacio(borde)) {
            Border original = original(c, "borde", borde);
            Border b = escalar(original, f);
            guardarAplicado(c, "borde", b);
            c.setBorder(b);
        }
    }

    /**
     * Devuelve el valor original guardado. Si el valor actual no es el último que
     * puso el escalador, la pantalla lo cambió: ese es el nuevo original.
     */
    @SuppressWarnings("unchecked")
    private static <T> T original(JComponent c, String clave, T actual) {
        Object aplicado = c.getClientProperty(APLICADO + clave);
        Object guardado = c.getClientProperty(ORIGINAL + clave);
        if (guardado == null || aplicado == null || !aplicado.equals(actual)) {
            c.putClientProperty(ORIGINAL + clave, actual);
            return actual;
        }
        return (T) guardado;
    }

    private static void guardarAplicado(JComponent c, String clave, Object valor) {
        c.putClientProperty(APLICADO + clave, valor);
    }

    private static Dimension escalar(Dimension d, double f) {
        return new Dimension(escalarLado(d.width, f), escalarLado(d.height, f));
    }

    /** Los máximos "sin límite" (Short.MAX_VALUE o más) se dejan igual. */
    private static int escalarLado(int v, double f) {
        if (v >= Short.MAX_VALUE) {
            return v;
        }
        return (int) Math.round(v * f);
    }

    private static boolean tieneMargenVacio(Border b) {
        if (b instanceof CompoundBorder) {
            CompoundBorder cb = (CompoundBorder) b;
            return tieneMargenVacio(cb.getOutsideBorder()) || tieneMargenVacio(cb.getInsideBorder());
        }
        return b instanceof EmptyBorder && !(b instanceof MatteBorder);
    }

    private static Border escalar(Border b, double f) {
        if (b instanceof CompoundBorder) {
            CompoundBorder cb = (CompoundBorder) b;
            return new CompoundBorder(escalar(cb.getOutsideBorder(), f), escalar(cb.getInsideBorder(), f));
        }
        if (b instanceof EmptyBorder && !(b instanceof MatteBorder)) {
            Insets i = ((EmptyBorder) b).getBorderInsets();
            return new EmptyBorder((int) Math.round(i.top * f), (int) Math.round(i.left * f),
                    (int) Math.round(i.bottom * f), (int) Math.round(i.right * f));
        }
        return b;
    }
}
