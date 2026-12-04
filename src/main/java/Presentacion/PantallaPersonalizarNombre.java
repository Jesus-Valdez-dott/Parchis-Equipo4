package Presentacion;

import Presentacion.componentes.CampoTextoPill;
import Presentacion.componentes.Etiqueta;
import Presentacion.componentes.Tarjeta;
import Presentacion.estilo.Estilo;
import java.awt.Color;
import javax.swing.JTextField;

/**
 * Pantalla para configurar el nombre (storyboard: "Pantalla para configurar el nombre").
 * SIN lógica.
 *
 * @author Equipo 4
 */
public class PantallaPersonalizarNombre extends PantallaPersonalizacion {

    private static final long serialVersionUID = 1L;

    private final CampoTextoPill campoNombre = new CampoTextoPill("", 24);

    public PantallaPersonalizarNombre() {
        super("NOMBRE", 70);
        Tarjeta marco = new Tarjeta(520, 190, Estilo.TAN, 20)
                .conBorde(Estilo.DORADO, false).conBrillo(Estilo.DORADO_OSCURO);
        marco.agregar(new Etiqueta("¿Cómo te llamamos?", Etiqueta.Tipo.NEGRITA, 23, Color.BLACK),
                24, 22, 472, 38);
        marco.agregar(new Etiqueta("Este nombre aparecerá en la sala y durante la partida",
                Etiqueta.Tipo.TEXTO, 12, new Color(0x4B, 0x35, 0x2A)),
                24, 61, 472, 24);
        marco.agregar(campoNombre, 30, 106, 460, 58);
        agregar(marco, 443, 244, 520, 190);
    }

    public JTextField getCampoNombre() { return campoNombre; }
}
