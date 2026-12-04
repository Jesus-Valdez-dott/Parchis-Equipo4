package Presentacion;

import Presentacion.componentes.Boton;
import Presentacion.componentes.Etiqueta;
import Presentacion.componentes.PanelDiseno;
import Presentacion.componentes.TituloDorado;
import Presentacion.estilo.Estilo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/**
 * Base de las tres pantallas de personalización (Nombre, Avatar, Color):
 * barra lateral con sus botones, título y botones Cancelar / Guardar.
 * SIN lógica.
 *
 * @author Equipo 4
 */
public abstract class PantallaPersonalizacion extends PanelDiseno {

    private static final long serialVersionUID = 1L;

    private final Boton nombre = Boton.tan("Nombre", 6, 14);
    private final Boton avatar = Boton.tan("Avatar", 6, 14);
    private final Boton color = Boton.tan("Color", 6, 14);
    private final Boton cancelar = new Boton("Cancelar", Estilo.ROJO, new Color(0x40, 0x00, 0x00), 3, 10, false);
    private final Boton guardar = new Boton("Guardar", Estilo.VERDE, new Color(0x00, 0x30, 0x10), 3, 10, false);

    protected PantallaPersonalizacion(String titulo, float tamanoTitulo) {
        agregar(new TituloDorado("MI PERFIL", 24), 20, 54, 166, 48);
        agregar(new Etiqueta("AJUSTES DE JUGADOR", Etiqueta.Tipo.NEGRITA, 9.5f,
                Estilo.DORADO_CLARO), 25, 115, 156, 20);
        agregar(nombre, 31, 169, 144, 58);
        agregar(avatar, 31, 265, 144, 58);
        agregar(color, 31, 361, 144, 58);
        agregar(new TituloDorado(titulo, tamanoTitulo), 440, 0, 500, 110);
        agregar(new Etiqueta("Así te verán los demás en la partida",
                Etiqueta.Tipo.TEXTO, 13, new Color(0xD5, 0xC8, 0xDE)),
                405, 96, 596, 22);
        configurarSeccion(nombre, "NOMBRE".equalsIgnoreCase(titulo));
        configurarSeccion(avatar, "AVATAR".equalsIgnoreCase(titulo));
        configurarSeccion(color, "COLOR".equalsIgnoreCase(titulo));
        cancelar.setBrillo(Estilo.ROJO);
        guardar.setBrillo(Estilo.VERDE_LISTO);
        agregar(cancelar, 574, 623, 118, 42);
        agregar(guardar, 712, 623, 118, 42);
    }

    private static void configurarSeccion(Boton boton, boolean seleccionada) {
        boton.setFondo(seleccionada ? Estilo.DORADO : new Color(0x36, 0x1A, 0x42));
        boton.setColorTexto(seleccionada ? Estilo.TEXTO_OSCURO : Estilo.CREMA);
        boton.setBrillo(seleccionada ? Estilo.DORADO_CLARO : null);
    }

    @Override
    protected void pintarFondo(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x39, 0x10, 0x4A),
                ANCHO, ALTO, Estilo.FONDO));
        g.fillRect(0, 0, ANCHO, ALTO);

        g.setColor(new Color(0xFF, 0xE0, 0x7A, 18));
        g.setStroke(new BasicStroke(1.4f));
        g.drawOval(-190, 365, 420, 420);
        g.drawOval(-150, 405, 340, 340);
        g.drawOval(1030, -185, 390, 390);
        g.drawOval(1070, -145, 310, 310);

        g.setColor(new Color(0x12, 0x07, 0x1B, 205));
        g.fill(new RoundRectangle2D.Double(12, 20, 184, 636, 28, 28));
        g.setColor(new Color(0xDE, 0xA5, 0x53, 105));
        g.draw(new RoundRectangle2D.Double(12.5, 20.5, 183, 635, 28, 28));

        g.setPaint(new GradientPaint(218, 125, new Color(0x17, 0x0A, 0x21, 215),
                1180, 615, new Color(0x0D, 0x05, 0x18, 185)));
        g.fill(new RoundRectangle2D.Double(218, 125, 964, 487, 32, 32));
        g.setColor(new Color(0xDE, 0xA5, 0x53, 82));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(218.5, 125.5, 963, 486, 32, 32));

        g.setColor(new Color(0xFF, 0xE0, 0x7A, 48));
        for (int i = 0; i < 13; i++) {
            double x = 263 + i * 53;
            double y = 144 + (i % 3) * 8;
            g.fill(new Ellipse2D.Double(x, y, 3, 3));
        }
    }

    public JButton getBotonNombre() { return nombre; }
    public JButton getBotonAvatar() { return avatar; }
    public JButton getBotonColor() { return color; }
    public JButton getBotonCancelar() { return cancelar; }
    public JButton getBotonGuardar() { return guardar; }
}
