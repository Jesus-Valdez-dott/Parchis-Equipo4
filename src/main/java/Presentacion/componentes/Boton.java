package Presentacion.componentes;

import Presentacion.estilo.Estilo;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/**
 * Botón redondeado del storyboard (tan, verde, rojo, azul...).
 * Es un JButton normal: la lógica se conecta con addActionListener().
 *
 * @author Equipo 4
 */
public class Boton extends JButton implements Escalable {

    private static final long serialVersionUID = 1L;

    /** Radio especial: extremos totalmente redondos (forma de píldora). */
    public static final int PILDORA = -1;

    private Color fondo;
    private Color colorTexto;
    private final int radioDiseno;
    private final float tamanoLetra;
    private final boolean negrita;
    private Color brillo;       // halo alrededor del botón (null = sin halo)
    private double escala = 1;

    public Boton(String texto, Color fondo, Color colorTexto, int radioDiseno, float tamanoLetra, boolean negrita) {
        super(texto);
        this.fondo = fondo;
        this.colorTexto = colorTexto;
        this.radioDiseno = radioDiseno;
        this.tamanoLetra = tamanoLetra;
        this.negrita = negrita;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Botón tan con texto oscuro (los de la pantalla de inicio y personalización). */
    public static Boton tan(String texto, int radio, float tamanoLetra) {
        return new Boton(texto, Estilo.TAN, Estilo.TEXTO_OSCURO, radio, tamanoLetra, false);
    }

    public static Boton verde(String texto, int radio, float tamanoLetra, boolean negrita) {
        return new Boton(texto, Estilo.VERDE, Color.BLACK, radio, tamanoLetra, negrita);
    }

    public static Boton rojo(String texto, int radio, float tamanoLetra, boolean negrita) {
        return new Boton(texto, Estilo.ROJO, Color.BLACK, radio, tamanoLetra, negrita);
    }

    public void setBrillo(Color brillo) {
        this.brillo = brillo;
        repaint();
    }

    public void setFondo(Color fondo) {
        this.fondo = fondo;
        repaint();
    }

    public void setColorTexto(Color colorTexto) {
        this.colorTexto = colorTexto;
        repaint();
    }

    @Override
    public void escalar(double escala) {
        this.escala = escala;
        float t = (float) (tamanoLetra * escala);
        setFont(negrita ? Estilo.fuenteNegrita(t) : Estilo.fuenteTexto(t));
    }

    /**
     * Estilo "Noche de Parchís": las acciones principales (antes verde, azul o tan)
     * se pintan como el botón dorado de Inicio; las de cancelar/rechazar o sin
     * seleccionar (antes rojo u oscuro) como el botón de contorno dorado.
     */
    private boolean esPrincipal() {
        return fondo != null && (fondo.equals(Estilo.VERDE) || fondo.equals(Estilo.AZUL)
                || fondo.equals(Estilo.TAN) || fondo.equals(Estilo.DORADO) || fondo.equals(Estilo.DORADO_CLARO));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Estilo.suavizar(g);
        if (!isEnabled()) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }
        boolean principal = esPrincipal();
        boolean presionado = getModel().isPressed() && isEnabled();
        boolean encima = getModel().isRollover() && isEnabled();
        double margen = Math.max(3, 4 * escala);
        double bisel = principal ? Math.max(2, 3 * escala) : 0;
        double desp = presionado ? bisel * 0.6 : 0;
        double w = getWidth() - 2 * margen;
        double h = getHeight() - 2 * margen - bisel;
        double r = radioDiseno == PILDORA ? h : Math.min(h, Math.max(radioDiseno * 2 * escala, h * 0.7));

        if (brillo != null && isEnabled()) {
            for (int i = 3; i >= 1; i--) {
                g.setColor(new Color(Estilo.DORADO.getRed(), Estilo.DORADO.getGreen(), Estilo.DORADO.getBlue(), 28));
                double e = margen * i / 3.0;
                g.fill(new RoundRectangle2D.Double(margen - e, margen - e, w + 2 * e, h + bisel + 2 * e, r + e, r + e));
            }
        }

        RoundRectangle2D forma = new RoundRectangle2D.Double(margen, margen + desp, w, h, r, r);
        Color colorLetra;
        if (principal) {
            g.setColor(new Color(0, 0, 0, 90));
            g.fill(new RoundRectangle2D.Double(margen, margen + bisel + 1, w, h, r, r));
            g.setColor(presionado ? Estilo.DORADO_OSCURO.darker() : Estilo.DORADO_OSCURO);
            g.fill(new RoundRectangle2D.Double(margen, margen + bisel, w, h, r, r));
            Color arriba = presionado ? Estilo.DORADO : encima ? new Color(0xFF, 0xDB, 0x9B) : Estilo.DORADO_CLARO;
            Color abajo = presionado ? Estilo.DORADO_OSCURO : Estilo.DORADO;
            g.setPaint(new java.awt.GradientPaint(0, (float) forma.getY(), arriba,
                    0, (float) (forma.getY() + h), abajo));
            g.fill(forma);
            g.setColor(new Color(255, 255, 255, 70));
            g.setStroke(new BasicStroke(1.1f));
            g.draw(forma);
            colorLetra = Estilo.TEXTO_SOBRE_DORADO;
        } else {
            g.setColor(presionado ? new Color(0xE9, 0xAE, 0x5E, 65)
                    : encima ? new Color(0xE9, 0xAE, 0x5E, 38) : new Color(0x26, 0x0E, 0x2E, 150));
            g.fill(forma);
            g.setColor(encima ? Estilo.DORADO_CLARO : Estilo.DORADO);
            g.setStroke(new BasicStroke((float) Math.max(1.5, 2 * escala)));
            g.draw(forma);
            colorLetra = Estilo.CREMA;
        }

        String t = getText();
        Font f = Estilo.paraTexto(getFont(), t);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        g.setColor(colorLetra);
        g.drawString(t, (float) ((getWidth() - fm.stringWidth(t)) / 2.0),
                (float) (forma.getY() + (h - fm.getHeight()) / 2.0 + fm.getAscent()));
        g.dispose();
    }

    private static Color aclarar(Color c) {
        return new Color(Math.min(255, c.getRed() + 18), Math.min(255, c.getGreen() + 18), Math.min(255, c.getBlue() + 18));
    }
}
