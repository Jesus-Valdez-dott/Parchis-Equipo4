package com.parchis.presentacion.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.HierarchyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Vista previa en vivo del tablero de Parchís dibujada con Graphics2D.
 * Refleja fichas por casa (3..6), casillas seguras doradas por ala (1..5) y dado de salida (1..6).
 */
public class VistaPreviaTablero extends JPanel {

    private static final long serialVersionUID = 1L;

    private int fichas = 4;
    private int seguras = 3;
    private int dadoSalida = 5;
    private float pulsoBrillo = 0f;
    private final Timer timerBrillo;

    public VistaPreviaTablero() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 420));
        setMinimumSize(new Dimension(280, 340));

        timerBrillo = new Timer(16, e -> {
            pulsoBrillo = Math.max(0f, pulsoBrillo - 0.05f);
            if (pulsoBrillo <= 0f) {
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !isShowing()) {
                timerBrillo.stop();
            }
        });
    }

    public void actualizarParametros(int fichas, int seguras, int dadoSalida) {
        this.fichas = fichas;
        this.seguras = seguras;
        this.dadoSalida = dadoSalida;
        this.pulsoBrillo = 1f;
        if (isShowing()) {
            timerBrillo.start();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int w = getWidth();
        int h = getHeight();

        // Tarjeta contenedora de la vista previa
        g.setColor(Tema.TARJETA_FONDO);
        g.fill(new RoundRectangle2D.Double(4, 4, w - 8, h - 8, Tema.RADIO_TARJETA, Tema.RADIO_TARJETA));
        g.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(),
                Math.round(115 + 110 * pulsoBrillo)));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(4, 4, w - 8, h - 8, Tema.RADIO_TARJETA, Tema.RADIO_TARJETA));

        // Título superior y dado de salida
        g.setFont(Tema.etiqueta());
        g.setColor(Tema.TEXTO_CLARO);
        g.drawString("Vista previa del tablero", 22, 34);
        IconosJuego.dibujarDado(g, w - 58, 16, 36, dadoSalida, Tema.DORADO_HOVER, Tema.TEXTO_OSC);

        // Área cuadrada del mini tablero
        int tamTablero = Math.min(w - 48, h - 118);
        int tx = (w - tamTablero) / 2;
        int ty = 64;

        dibujarTablero(g, tx, ty, tamTablero);

        // Pie informativo
        String pie = fichas + " fichas · " + seguras + " seguras por ala · sale con " + dadoSalida;
        g.setFont(Tema.ayuda());
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Tema.DORADO_HOVER);
        g.drawString(pie, (w - fm.stringWidth(pie)) / 2, h - 22);

        g.dispose();
    }

    private void dibujarTablero(Graphics2D g, int x, int y, int s) {
        // Fondo del tablero
        g.setColor(new Color(0x19, 0x08, 0x1F));
        g.fill(new RoundRectangle2D.Double(x, y, s, s, 16, 16));
        g.setColor(Tema.DORADO_OSC);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(new RoundRectangle2D.Double(x, y, s, s, 16, 16));

        double celda = s / 11.0;
        double casa = celda * 4.0;

        // 4 casas de colores en las esquinas
        dibujarCasa(g, x, y, casa, Tema.ROJO);
        dibujarCasa(g, x + s - casa, y, casa, Tema.AZUL);
        dibujarCasa(g, x, y + s - casa, casa, Tema.VERDE);
        dibujarCasa(g, x + s - casa, y + s - casa, casa, Tema.AMARILLO);

        // 4 brazos del tablero (3x4 celdas cada brazo) + casillas seguras doradas y salida de color
        dibujarBrazo(g, x + casa, y, celda, true, false, Tema.ROJO);                // Arriba (salida Roja)
        dibujarBrazo(g, x + casa, y + s - casa, celda, true, true, Tema.AMARILLO);   // Abajo (salida Amarilla)
        dibujarBrazo(g, x, y + casa, celda, false, false, Tema.VERDE);              // Izquierda (salida Verde)
        dibujarBrazo(g, x + s - casa, y + casa, celda, false, true, Tema.AZUL);     // Derecha (salida Azul)

        // Meta central
        double mx = x + casa;
        double my = y + casa;
        double ms = celda * 3.0;
        g.setColor(Tema.DORADO);
        g.fill(new RoundRectangle2D.Double(mx + 2, my + 2, ms - 4, ms - 4, 8, 8));
        g.setColor(Tema.TEXTO_OSC);
        g.setFont(Tema.fuenteTitulo((float) (celda * 0.65)));
        FontMetrics fm = g.getFontMetrics();
        String txt = "META";
        g.drawString(txt, (float) (mx + (ms - fm.stringWidth(txt)) / 2.0),
                (float) (my + (ms - fm.getHeight()) / 2.0 + fm.getAscent()));
    }

    private void dibujarCasa(Graphics2D g, double x, double y, double tam, Color color) {
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 210));
        g.fill(new RoundRectangle2D.Double(x + 4, y + 4, tam - 8, tam - 8, 12, 12));

        g.setColor(new Color(255, 255, 255, 225));
        g.fill(new RoundRectangle2D.Double(x + 12, y + 12, tam - 24, tam - 24, 10, 10));

        // Dibujar hasta 6 fichas en cuadrícula 3x2 dentro de la casa
        double innerX = x + 16;
        double innerY = y + 16;
        double innerW = tam - 32;
        double innerH = tam - 32;
        int cols = fichas <= 4 ? 2 : 3;
        int rows = 2;
        double r = Math.min(innerW / (cols * 1.4), innerH / (rows * 1.4));

        for (int i = 0; i < fichas; i++) {
            int col = i % cols;
            int row = i / cols;
            double cx = innerX + (col + 0.5) * (innerW / cols) - r / 2.0;
            double cy = innerY + (row + 0.5) * (innerH / rows) - r / 2.0;

            g.setColor(color);
            g.fill(new Ellipse2D.Double(cx, cy, r, r));
            g.setColor(new Color(0, 0, 0, 90));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new Ellipse2D.Double(cx, cy, r, r));
        }
    }

    private void dibujarBrazo(Graphics2D g, double x, double y, double celda, boolean vertical, boolean invertido, Color colorSalida) {
        int filas = vertical ? 4 : 3;
        int cols = vertical ? 3 : 4;
        // Índice 0 = casilla de salida del color correspondiente (siempre segura desde 1)
        int[][] segurasPos;
        if (vertical) {
            segurasPos = !invertido
                    ? new int[][]{{1, 0}, {0, 1}, {2, 2}, {3, 0}, {1, 2}}
                    : new int[][]{{2, 2}, {3, 1}, {1, 0}, {0, 2}, {2, 0}};
        } else {
            segurasPos = !invertido
                    ? new int[][]{{2, 1}, {1, 0}, {0, 2}, {2, 3}, {0, 1}}
                    : new int[][]{{0, 2}, {1, 3}, {2, 1}, {0, 0}, {2, 2}};
        }

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                double cx = x + c * celda;
                double cy = y + f * celda;
                boolean esPasilloCentral = vertical
                        ? (c == 1 && (!invertido ? f >= 1 : f <= 2))
                        : (f == 1 && (!invertido ? c >= 1 : c <= 2));

                boolean esSalida = (segurasPos[0][0] == f && segurasPos[0][1] == c);
                boolean esSegura = false;
                for (int k = 0; k < Math.min(seguras, segurasPos.length); k++) {
                    if (segurasPos[k][0] == f && segurasPos[k][1] == c) {
                        esSegura = true;
                        break;
                    }
                }

                if (esSalida) {
                    int alpha = Math.round(180 + 75 * pulsoBrillo);
                    g.setColor(new Color(colorSalida.getRed(), colorSalida.getGreen(), colorSalida.getBlue(), alpha));
                } else if (esSegura) {
                    int alpha = Math.round(190 + 65 * pulsoBrillo);
                    g.setColor(new Color(Tema.DORADO_HOVER.getRed(), Tema.DORADO_HOVER.getGreen(), Tema.DORADO_HOVER.getBlue(), alpha));
                } else if (esPasilloCentral) {
                    g.setColor(new Color(0x4E, 0x26, 0x5C));
                } else {
                    g.setColor(new Color(0x2F, 0x13, 0x38));
                }
                g.fill(new RoundRectangle2D.Double(cx + 1, cy + 1, celda - 2, celda - 2, 4, 4));

                if (esSalida) {
                    // Borde dorado + círculo blanco interior para distinguir la casilla de salida segura
                    g.setColor(Tema.DORADO_HOVER);
                    g.setStroke(new BasicStroke(1.6f));
                    g.draw(new RoundRectangle2D.Double(cx + 1, cy + 1, celda - 2, celda - 2, 4, 4));
                    double dot = celda * 0.36;
                    g.setColor(new Color(255, 255, 255, 220));
                    g.fill(new Ellipse2D.Double(cx + (celda - dot) / 2.0, cy + (celda - dot) / 2.0, dot, dot));
                } else {
                    g.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 60));
                    g.setStroke(new BasicStroke(0.8f));
                    g.draw(new RoundRectangle2D.Double(cx + 1, cy + 1, celda - 2, celda - 2, 4, 4));
                }
            }
        }
    }
}
