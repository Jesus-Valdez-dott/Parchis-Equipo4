package Presentacion;

import Presentacion.estilo.Escalador;
import Presentacion.estilo.Estilo;
import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ContainerEvent;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Ventana del juego. Muestra una pantalla a la vez con mostrar(pantalla).
 * No decide a qué pantalla ir: eso lo hace la lógica de cada CU.
 *
 * Al agrandar la ventana, el contenido de la pantalla crece con ella
 * (ver Escalador).
 *
 * @author Equipo 4
 */
public class VentanaParchis extends JFrame {

    private static final long serialVersionUID = 1L;

    private double escala = 1.0;

    public VentanaParchis(String titulo) {
        super(titulo);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Estilo.FONDO);
        setMinimumSize(new Dimension(640, 400));
        setSize(1216, 714); // 1200 x 675 de contenido + bordes de la ventana
        setLocationRelativeTo(null);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reescalar();
            }
        });
        // Lo que una pantalla agrega después (avisos, filas nuevas) también se escala.
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == ContainerEvent.COMPONENT_ADDED && escala != 1.0) {
                Component hijo = ((ContainerEvent) e).getChild();
                if (SwingUtilities.getWindowAncestor(hijo) == this) {
                    Escalador.aplicar(hijo, escala);
                }
            }
        }, AWTEvent.CONTAINER_EVENT_MASK);
    }

    /** Cambia la pantalla que se ve. */
    public void mostrar(JComponent pantalla) {
        setContentPane(pantalla);
        Escalador.aplicar(pantalla, escala);
        revalidate();
        repaint();
    }

    private void reescalar() {
        Container contenido = getContentPane();
        java.awt.Insets bordes = getInsets(); // el contenido aún puede tener el tamaño anterior
        double nueva = Escalador.factorPara(getWidth() - bordes.left - bordes.right,
                getHeight() - bordes.top - bordes.bottom);
        if (Math.abs(nueva - escala) < 0.01) {
            return;
        }
        escala = nueva;
        Escalador.aplicar(contenido, escala);
        contenido.revalidate();
        contenido.repaint();
    }
}
