package com.parchis.presentacion.ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.HierarchyEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Indicador de carga no bloqueante con un dado giratorio y texto descriptivo.
 */
public class IndicadorCarga extends JPanel {

    private static final long serialVersionUID = 1L;

    private String texto = "Abriendo sala…";
    private double angulo;
    private final Timer timer;

    public IndicadorCarga() {
        setOpaque(false);
        setPreferredSize(new Dimension(260, 64));
        timer = new Timer(16, e -> {
            angulo = (angulo + 0.14) % (Math.PI * 2);
            repaint();
        });
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing() && isVisible()) {
                    timer.start();
                } else {
                    timer.stop();
                }
            }
        });
    }

    public void iniciar(String mensaje) {
        if (mensaje != null) {
            this.texto = mensaje;
        }
        setVisible(true);
        if (isShowing()) {
            timer.start();
        }
    }

    public void detener() {
        timer.stop();
        setVisible(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int w = getWidth();
        int h = getHeight();
        g.setColor(Tema.TARJETA_FONDO);
        g.fill(new RoundRectangle2D.Double(4, 4, w - 8, h - 10, 48, 48));
        g.setColor(Tema.DORADO);
        g.draw(new RoundRectangle2D.Double(4, 4, w - 8, h - 10, 48, 48));

        // Dado giratorio
        Graphics2D gDado = (Graphics2D) g.create();
        int cx = 42;
        int cy = h / 2 - 1;
        gDado.rotate(angulo, cx, cy);
        IconosJuego.dibujarDado(gDado, cx - 13, cy - 13, 26, 5, Tema.DORADO_HOVER, Tema.TEXTO_OSC);
        gDado.dispose();

        g.setFont(Tema.etiqueta());
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Tema.TEXTO_CLARO);
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent() - 1;
        g.drawString(texto, 68, ty);

        g.dispose();
    }
}
