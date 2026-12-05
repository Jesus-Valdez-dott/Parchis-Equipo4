package com.parchis.presentacion.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.HierarchyEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Fondo animado "Noche de Parchís": gradiente radial, líneas doradas al 30% con
 * pulso luminoso cada 4 s, partículas doradas suaves y viñeta en las esquinas.
 */
public class PanelFondo extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int FPS_MS = 16; // ~60 fps

    private final Timer timerAnimacion;
    private float fasePulso = 0f; // 0..1 cada ~4 segundos
    private final List<Particula> particulas = new ArrayList<>();

    public PanelFondo() {
        setOpaque(true);
        setBackground(Tema.FONDO);
        inicializarParticulas();

        timerAnimacion = new Timer(FPS_MS, e -> {
            fasePulso = (fasePulso + (FPS_MS / 4000f)) % 1f;
            for (Particula p : particulas) {
                p.actualizar();
            }
            repaint();
        });

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    timerAnimacion.start();
                } else {
                    timerAnimacion.stop();
                }
            }
        });
    }

    private void inicializarParticulas() {
        Random rnd = new Random(42L);
        for (int i = 0; i < 22; i++) {
            particulas.add(new Particula(
                    rnd.nextFloat(),
                    rnd.nextFloat(),
                    1.5f + rnd.nextFloat() * 2.5f,
                    0.00018f + rnd.nextFloat() * 0.00028f,
                    0.12f + rnd.nextFloat() * 0.20f));
        }
    }

    public void detenerAnimacion() {
        timerAnimacion.stop();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            g.dispose();
            return;
        }

        // 1. Gradiente radial del fondo
        float radio = Math.max(w, h) * 0.72f;
        RadialGradientPaint gradFondo = new RadialGradientPaint(
                new Point2D.Float(w / 2f, h / 2f),
                radio,
                new float[]{0f, 1f},
                new Color[]{Tema.FONDO_CENTRO, Tema.FONDO});
        g.setPaint(gradFondo);
        g.fillRect(0, 0, w, h);

        // 2. Líneas doradas al 30% de opacidad (sin cruzar el centro de botones/logo)
        Graphics2D gLineas = (Graphics2D) g.create();
        double sx = w / 1280.0;
        double sy = h / 720.0;
        gLineas.scale(sx, sy);

        gLineas.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 76)); // 30%
        gLineas.setStroke(new BasicStroke(2.2f));
        dibujarLineasDecorativas(gLineas);

        // Pulso sutil que recorre el lienzo cada 4 s
        float xPulso = fasePulso * 1280f;
        GradientPaint brillo = new GradientPaint(
                xPulso - 140f, 0f, new Color(255, 235, 190, 0),
                xPulso, 360f, new Color(255, 235, 190, 75),
                true);
        gLineas.setPaint(brillo);
        gLineas.setStroke(new BasicStroke(3.0f));
        dibujarLineasDecorativas(gLineas);
        gLineas.dispose();

        // 3. Partículas doradas suaves flotando
        for (Particula p : particulas) {
            int alpha = (int) (p.alfa * 255);
            g.setColor(new Color(Tema.DORADO_HOVER.getRed(), Tema.DORADO_HOVER.getGreen(), Tema.DORADO_HOVER.getBlue(), alpha));
            double px = p.x * w;
            double py = p.y * h;
            g.fill(new Ellipse2D.Double(px, py, p.tam, p.tam));
        }

        // 4. Viñeta oscura en las esquinas
        RadialGradientPaint vineta = new RadialGradientPaint(
                new Point2D.Float(w / 2f, h / 2f),
                Math.max(w, h) * 0.78f,
                new float[]{0.55f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(10, 2, 14, 155)});
        g.setPaint(vineta);
        g.fillRect(0, 0, w, h);

        g.dispose();
    }

    /**
     * Pinta el fondo "Noche de Parchís" sin animación (gradiente, líneas doradas,
     * partículas fijas y viñeta). Lo usan las pantallas del equipo para verse igual
     * que Inicio y Configuración.
     */
    public static void pintarEscena(Graphics2D g0, int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(w / 2f, h / 2f), Math.max(w, h) * 0.72f,
                new float[]{0f, 1f}, new Color[]{Tema.FONDO_CENTRO, Tema.FONDO}));
        g.fillRect(0, 0, w, h);

        Graphics2D gLineas = (Graphics2D) g.create();
        gLineas.scale(w / 1280.0, h / 720.0);
        gLineas.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 60));
        gLineas.setStroke(new BasicStroke(2.2f));
        dibujarLineasDecorativas(gLineas);
        gLineas.dispose();

        Random rnd = new Random(42L);
        for (int i = 0; i < 22; i++) {
            float px = rnd.nextFloat() * w;
            float py = rnd.nextFloat() * h;
            float tam = 1.5f + rnd.nextFloat() * 2.5f;
            int alpha = (int) ((0.12f + rnd.nextFloat() * 0.20f) * 255);
            g.setColor(new Color(Tema.DORADO_HOVER.getRed(), Tema.DORADO_HOVER.getGreen(),
                    Tema.DORADO_HOVER.getBlue(), alpha));
            g.fill(new Ellipse2D.Double(px, py, tam, tam));
        }

        g.setPaint(new RadialGradientPaint(new Point2D.Float(w / 2f, h / 2f), Math.max(w, h) * 0.78f,
                new float[]{0.55f, 1f}, new Color[]{new Color(0, 0, 0, 0), new Color(10, 2, 14, 155)}));
        g.fillRect(0, 0, w, h);
        g.dispose();
    }

    private static void dibujarLineasDecorativas(Graphics2D g) {
        double[][] lineas = {
            {110, -5, 410, 175}, {-5, 90, 150, 185}, {-5, 575, 165, 470}, {40, 725, 410, 520},
            {1170, -5, 870, 175}, {1285, 90, 1130, 185}, {1285, 575, 1115, 470}, {1240, 725, 870, 520}
        };
        for (double[] l : lineas) {
            g.draw(new Line2D.Double(l[0], l[1], l[2], l[3]));
        }
        g.draw(pista(-10, 240, 220, 450, true));
        g.draw(pista(1290, 1040, 220, 450, false));
    }

    private static Path2D pista(double xBorde, double xCentroArco, double arriba, double abajo, boolean izquierda) {
        double r = (abajo - arriba) / 2.0;
        Path2D p = new Path2D.Double();
        p.moveTo(xBorde, arriba);
        p.lineTo(xCentroArco, arriba);
        p.append(new Arc2D.Double(xCentroArco - r, arriba, 2 * r, 2 * r, 90, izquierda ? -180 : 180, Arc2D.OPEN), true);
        p.lineTo(xBorde, abajo);
        return p;
    }

    private static class Particula {
        float x;
        float y;
        final float tam;
        final float velY;
        final float alfa;

        Particula(float x, float y, float tam, float velY, float alfa) {
            this.x = x;
            this.y = y;
            this.tam = tam;
            this.velY = velY;
            this.alfa = alfa;
        }

        void actualizar() {
            y -= velY;
            if (y < -0.02f) {
                y = 1.02f;
            }
        }
    }
}
