package com.parchis.presentacion.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Íconos vectoriales dibujados con Graphics2D para botones, tarjetas e indicadores.
 */
public final class IconosJuego {

    public enum Tipo {
        CORONA,
        PUERTA,
        FICHA,
        ESCUDO,
        DADO,
        AJUSTES
    }

    private IconosJuego() {
    }

    public static void dibujar(Graphics2D g0, Tipo tipo, int x, int y, int tam, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.translate(x, y);
        double s = tam / 24.0;
        g.scale(s, s);
        g.setColor(color);
        g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (tipo) {
            case CORONA -> {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 18);
                p.lineTo(4, 7);
                p.lineTo(9, 12);
                p.lineTo(12, 5);
                p.lineTo(15, 12);
                p.lineTo(20, 7);
                p.lineTo(21, 18);
                p.closePath();
                g.fill(p);
                g.fill(new RoundRectangle2D.Double(3, 19.5, 18, 2.2, 2, 2));
            }
            case PUERTA -> {
                g.draw(new RoundRectangle2D.Double(4, 3, 12, 18, 3, 3));
                g.drawLine(14, 12, 21, 12);
                g.drawLine(18, 9, 21, 12);
                g.drawLine(18, 15, 21, 12);
            }
            case FICHA -> {
                g.fill(new Ellipse2D.Double(4, 4, 16, 16));
                g.setColor(new Color(255, 255, 255, 110));
                g.fill(new Ellipse2D.Double(8, 7.5, 5, 5));
            }
            case ESCUDO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5);
                p.lineTo(20, 5.5);
                p.lineTo(20, 12);
                p.curveTo(20, 16.8, 16.2, 20.2, 12, 22);
                p.curveTo(7.8, 20.2, 4, 16.8, 4, 12);
                p.lineTo(4, 5.5);
                p.closePath();
                g.draw(p);
                g.drawLine(9, 12, 11, 14);
                g.drawLine(11, 14, 16, 10);
            }
            case DADO -> dibujarDado(g, 2, 2, 20, 5, color, Tema.FONDO);
            case AJUSTES -> {
                g.draw(new Ellipse2D.Double(8, 8, 8, 8));
                for (int i = 0; i < 8; i++) {
                    double ang = i * Math.PI / 4.0;
                    int x1 = (int) Math.round(12 + Math.cos(ang) * 6.5);
                    int y1 = (int) Math.round(12 + Math.sin(ang) * 6.5);
                    int x2 = (int) Math.round(12 + Math.cos(ang) * 9.5);
                    int y2 = (int) Math.round(12 + Math.sin(ang) * 9.5);
                    g.drawLine(x1, y1, x2, y2);
                }
            }
        }
        g.dispose();
    }

    /**
     * Dibuja un dado con la cara real del valor (1..6).
     */
    public static void dibujarDado(Graphics2D g0, double x, double y, double tam, int valor, Color cuerpo, Color puntos) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.setColor(cuerpo);
        g.fill(new RoundRectangle2D.Double(x, y, tam, tam, tam * 0.25, tam * 0.25));
        g.setColor(Tema.DORADO_OSC);
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new RoundRectangle2D.Double(x, y, tam, tam, tam * 0.25, tam * 0.25));

        double r = tam * 0.14;
        double c = x + tam * 0.5 - r / 2.0;
        double l = x + tam * 0.26 - r / 2.0;
        double rgt = x + tam * 0.74 - r / 2.0;
        double t = y + tam * 0.26 - r / 2.0;
        double m = y + tam * 0.5 - r / 2.0;
        double b = y + tam * 0.74 - r / 2.0;

        g.setColor(puntos);
        int v = Math.max(1, Math.min(6, valor));
        if (v == 1 || v == 3 || v == 5) {
            g.fill(new Ellipse2D.Double(c, m, r, r));
        }
        if (v >= 2) {
            g.fill(new Ellipse2D.Double(l, t, r, r));
            g.fill(new Ellipse2D.Double(rgt, b, r, r));
        }
        if (v >= 4) {
            g.fill(new Ellipse2D.Double(rgt, t, r, r));
            g.fill(new Ellipse2D.Double(l, b, r, r));
        }
        if (v == 6) {
            g.fill(new Ellipse2D.Double(l, m, r, r));
            g.fill(new Ellipse2D.Double(rgt, m, r, r));
        }
        g.dispose();
    }
}
