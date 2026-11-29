package com.parchis.presentacion.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.KeyStroke;

/**
 * Botón píldora dorado con gradiente vertical, bisel 3D inferior y estados animados.
 */
public class BotonPrimario extends JButton {

    private static final long serialVersionUID = 1L;

    private final IconosJuego.Tipo icono;
    private boolean hover;

    public BotonPrimario(String texto) {
        this(texto, null);
    }

    public BotonPrimario(String texto, IconosJuego.Tipo icono) {
        super(texto);
        this.icono = icono;
        setFont(Tema.boton());
        setForeground(Tema.TEXTO_OSC);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(260, 64));
        setMinimumSize(new Dimension(170, 50));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Activar con Enter cuando tiene foco de teclado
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

        boolean presionado = getModel().isPressed() && isEnabled();
        int offsetY = presionado ? 2 : (hover && isEnabled() ? -2 : 0);

        int padX = 4;
        int padTop = 4 + offsetY;
        int altoCuerpo = h - 10;
        int arc = Math.min(altoCuerpo, 56);

        // Sombra suave inferior
        g.setColor(new Color(0, 0, 0, 95));
        g.fill(new RoundRectangle2D.Double(padX, 7, w - 2.0 * padX, altoCuerpo, arc, arc));

        // Bisel inferior más oscuro (efecto 3D)
        g.setColor(presionado ? Tema.DORADO_OSC.darker() : Tema.DORADO_OSC);
        g.fill(new RoundRectangle2D.Double(padX, padTop + 4, w - 2.0 * padX, altoCuerpo, arc, arc));

        // Cuerpo principal con gradiente vertical
        Color arriba = presionado ? Tema.DORADO : (hover && isEnabled() ? new Color(0xFF, 0xDB, 0x9B) : Tema.DORADO_HOVER);
        Color abajo = presionado ? Tema.DORADO_OSC : Tema.DORADO;
        g.setPaint(new GradientPaint(0, padTop, arriba, 0, padTop + altoCuerpo, abajo));
        g.fill(new RoundRectangle2D.Double(padX, padTop, w - 2.0 * padX, altoCuerpo, arc, arc));

        // Brillo superior sutil
        g.setColor(new Color(255, 255, 255, 70));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(padX + 1, padTop + 1, w - 2.0 * padX - 2, altoCuerpo - 2, arc, arc));

        // Anillo de foco dorado visible para navegación por teclado
        if (isFocusOwner()) {
            g.setColor(Tema.TEXTO_CLARO);
            g.setStroke(new BasicStroke(2.2f));
            g.draw(new RoundRectangle2D.Double(padX - 2, padTop - 2, w - 2.0 * padX + 4, altoCuerpo + 4, arc + 4, arc + 4));
        }

        // Texto e ícono opcional centrado
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        int anchoTexto = fm.stringWidth(getText());
        int tamIcono = (icono != null) ? 22 : 0;
        int sepIcono = (icono != null) ? 10 : 0;
        int anchoTotal = tamIcono + sepIcono + anchoTexto;
        int inicioX = (w - anchoTotal) / 2;

        if (icono != null) {
            IconosJuego.dibujar(g, icono, inicioX, padTop + (altoCuerpo - tamIcono) / 2, tamIcono, Tema.TEXTO_OSC);
        }

        g.setColor(Tema.TEXTO_OSC);
        int textX = inicioX + tamIcono + sepIcono;
        int textY = padTop + (altoCuerpo - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(getText(), textX, textY);

        g.dispose();
    }
}
