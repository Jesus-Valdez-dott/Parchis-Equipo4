package com.parchis.presentacion;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/**
 * Paleta de colores, tipografía y helpers de renderizado 2D del storyboard CU-01.
 */
public final class EstiloStoryboard {

    public static final Color FONDO = new Color(0x24, 0x08, 0x29);
    public static final Color DORADO_TITULO = new Color(0xF2, 0xBE, 0x79);
    public static final Color DORADO_BARRA = new Color(0xF5, 0xC7, 0x7E);
    public static final Color DORADO_HOVER = new Color(0xFA, 0xD7, 0x99);
    public static final Color TEXTO_OSCURO = new Color(0x24, 0x08, 0x29);
    public static final Color VERDE_CONFIRMAR = new Color(0x2E, 0xCC, 0x71);
    public static final Color ROJO_CANCELAR = new Color(0xD9, 0x38, 0x3A);
    public static final Color BORDE_MODAL_ERROR = new Color(0xE0, 0x3E, 0x52);
    public static final Color FONDO_MODAL = new Color(0x2B, 0x0B, 0x2F);
    public static final Color TARJETA_ESPERA = new Color(0x6C, 0x50, 0x4E, 170);
    public static final Color TARJETA_HOST = new Color(0xF5, 0xD6, 0x99);
    public static final Color TEXTO_GRIS = new Color(0xB8, 0xA8, 0xBC);

    public static final Color FICHA_AZUL = new Color(0x2E, 0x86, 0xDE);
    public static final Color FICHA_ROJA = new Color(0xE7, 0x4C, 0x3C);
    public static final Color FICHA_VERDE = new Color(0x2E, 0xCC, 0x71);
    public static final Color FICHA_AMARILLA = new Color(0xF1, 0xC4, 0x0F);

    private EstiloStoryboard() {
    }

    public static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static Font fuenteTitulo(float size) {
        return new Font("SansSerif", Font.BOLD, Math.round(size));
    }

    public static Font fuenteTexto(float size, boolean bold) {
        return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, Math.round(size));
    }

    /**
     * Botón redondeado con soporte opcional de halo dorado y estado deshabilitado.
     */
    public static class BotonRedondeado extends JButton {

        private static final long serialVersionUID = 1L;
        private final Color colorFondo;
        private final Color colorTexto;
        private final int radio;
        private final boolean haloDorado;

        public BotonRedondeado(String texto, Color colorFondo, Color colorTexto, int radio, float fontSize, boolean haloDorado) {
            super(texto);
            this.colorFondo = colorFondo;
            this.colorTexto = colorTexto;
            this.radio = radio;
            this.haloDorado = haloDorado;
            setFont(fuenteTexto(fontSize, true));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            suavizar(g);
            int w = getWidth();
            int h = getHeight();
            int r = Math.min(radio, Math.min(w, h));

            if (haloDorado && isEnabled()) {
                for (int i = 6; i >= 1; i--) {
                    g.setColor(new Color(0xF5, 0xC7, 0x7E, 20));
                    g.fill(new RoundRectangle2D.Double(6 - i, 6 - i, w - 12 + 2 * i, h - 12 + 2 * i, r + i, r + i));
                }
            }

            int pad = haloDorado ? 6 : 1;
            Color base = colorFondo;
            if (!isEnabled()) {
                base = new Color(colorFondo.getRed(), colorFondo.getGreen(), colorFondo.getBlue(), 105);
            } else if (getModel().isPressed()) {
                base = colorFondo.darker();
            } else if (getModel().isRollover()) {
                base = colorFondo.brighter();
            }

            g.setColor(base);
            g.fill(new RoundRectangle2D.Double(pad, pad, w - 2.0 * pad, h - 2.0 * pad, r, r));

            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(isEnabled() ? colorTexto : new Color(colorTexto.getRed(), colorTexto.getGreen(), colorTexto.getBlue(), 140));
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(getText(), tx, ty);
            g.dispose();
        }
    }
}
