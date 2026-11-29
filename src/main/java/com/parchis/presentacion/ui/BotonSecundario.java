package com.parchis.presentacion.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.KeyStroke;

/**
 * Botón secundario con contorno dorado de 2 px y fondo translúcido en hover.
 */
public class BotonSecundario extends JButton {

    private static final long serialVersionUID = 1L;

    private boolean hover;

    public BotonSecundario(String texto) {
        super(texto);
        setFont(Tema.boton());
        setForeground(Tema.DORADO_HOVER);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(220, 56));
        setMinimumSize(new Dimension(150, 46));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "pressed");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, true), "released");

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int w = getWidth();
        int h = getHeight();
        if (!isEnabled()) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.40f));
        }

        int pad = 4;
        int alto = h - 8;
        int arc = Math.min(alto, 52);

        if (getModel().isPressed() && isEnabled()) {
            g.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 65));
            g.fill(new RoundRectangle2D.Double(pad, pad, w - 2.0 * pad, alto, arc, arc));
        } else if (hover && isEnabled()) {
            g.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 38)); // 15%
            g.fill(new RoundRectangle2D.Double(pad, pad, w - 2.0 * pad, alto, arc, arc));
        }

        g.setColor(hover && isEnabled() ? Tema.DORADO_HOVER : Tema.DORADO);
        g.setStroke(new BasicStroke(2.0f));
        g.draw(new RoundRectangle2D.Double(pad, pad, w - 2.0 * pad, alto, arc, arc));

        if (isFocusOwner()) {
            g.setColor(Tema.TEXTO_CLARO);
            g.setStroke(new BasicStroke(2.0f));
            g.draw(new RoundRectangle2D.Double(pad - 3, pad - 3, w - 2.0 * pad + 6, alto + 6, arc + 6, arc + 6));
        }

        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Tema.TEXTO_CLARO);
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = pad + (alto - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(getText(), tx, ty);

        g.dispose();
    }
}
