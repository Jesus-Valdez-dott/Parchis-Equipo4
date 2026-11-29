package Presentacion;

import Presentacion.componentes.Boton;
import Presentacion.componentes.Etiqueta;
import Presentacion.componentes.PanelDiseno;
import Presentacion.componentes.SelectorNumerico;
import Presentacion.componentes.TituloDorado;
import Presentacion.estilo.Estilo;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Pantalla para configurar una partida (storyboard: "Pantalla para configurar una partida").
 * Integrada con CU-01: los selectores "-" y "+" permiten ajustar los parámetros y el puerto TCP.
 *
 * Agregado al storyboard: botón "← Volver" (como el del Lobby) para poder regresar.
 *
 * @author Equipo 4
 */
public class PantallaConfiguracionPartida extends PanelDiseno {

    private static final long serialVersionUID = 1L;

    private final Boton volver = new Boton("← Volver", Estilo.TAN, Color.WHITE, 5, 10.5f, false);
    private final SelectorNumerico fichasPorJugador = new SelectorNumerico("NÚMERO DE FICHAS POR JUGADOR", 4);
    private final SelectorNumerico casillasSeguras = new SelectorNumerico("CASILLAS SEGURAS POR ALA", 3);
    private final SelectorNumerico numeroSalida = new SelectorNumerico("NÚMERO PARA SALIR DEL CÍRCULO", 5);
    private final JTextField campoPuerto = new JTextField("5000");
    private final Boton crearPartida = new Boton("Crear partida", Estilo.VERDE, new Color(0x10, 0x20, 0x10), 4, 11, false);

    public PantallaConfiguracionPartida() {
        agregar(volver, 58, 31, 72, 24);
        agregar(new TituloDorado("CONFIGURACIÓN\nDE LA PARTIDA", 50), 380, 22, 440, 140);
        agregar(fichasPorJugador, 301, 251, 597, 66);
        agregar(casillasSeguras, 301, 328, 597, 66);
        agregar(numeroSalida, 301, 406, 597, 66);

        conectarSelector(fichasPorJugador, 1, 8);
        conectarSelector(casillasSeguras, 0, 7);
        conectarSelector(numeroSalida, 0, 8);

        agregar(new Etiqueta("Puerto TCP:", Etiqueta.Tipo.TEXTO, 12, Estilo.TEXTO_GRIS, SwingConstants.RIGHT), 460, 496, 110, 28);
        campoPuerto.setHorizontalAlignment(SwingConstants.CENTER);
        campoPuerto.setFont(Estilo.fuenteNegrita(13f));
        campoPuerto.setForeground(Color.WHITE);
        campoPuerto.setBackground(new Color(0x38, 0x18, 0x3C));
        campoPuerto.setCaretColor(Color.WHITE);
        campoPuerto.setBorder(BorderFactory.createLineBorder(Estilo.DORADO, 1));
        agregar(campoPuerto, 580, 496, 90, 28);

        agregar(crearPartida, 1077, 600, 85, 41);
    }

    private static void conectarSelector(SelectorNumerico selector, int min, int max) {
        selector.getBotonMenos().addActionListener(e -> {
            int actual = selector.getValor();
            if (actual > min) {
                selector.setValor(actual - 1);
            }
        });
        selector.getBotonMas().addActionListener(e -> {
            int actual = selector.getValor();
            if (actual < max) {
                selector.setValor(actual + 1);
            }
        });
    }

    public int getPuertoTcp() {
        return Integer.parseInt(campoPuerto.getText().trim());
    }

    public JButton getBotonVolver() { return volver; }
    public JButton getBotonCrearPartida() { return crearPartida; }
    public SelectorNumerico getSelectorFichasPorJugador() { return fichasPorJugador; }
    public SelectorNumerico getSelectorCasillasSeguras() { return casillasSeguras; }
    public SelectorNumerico getSelectorNumeroSalida() { return numeroSalida; }
}
