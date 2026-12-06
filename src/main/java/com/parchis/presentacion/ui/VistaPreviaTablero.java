package com.parchis.presentacion.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.HierarchyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Vista previa en vivo del tablero de Parchís dibujada con Graphics2D.
 * Refleja fichas por casa (3..6), casillas seguras doradas por ala (1..5) y dado de salida (1..6):
 * la salida de cada color se mueve a la casilla N de su ala, igual que en la partida.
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
        double s = Presentacion.estilo.Escalador.factorDe(this); // crece con la ventana
        g.setFont(Tema.etiqueta().deriveFont((float) (Tema.etiqueta().getSize2D() * s)));
        g.setColor(Tema.TEXTO_CLARO);
        g.drawString("Vista previa del tablero", (int) (22 * s), (int) (34 * s));
        int dado = (int) Math.round(36 * s);
        IconosJuego.dibujarDado(g, w - (int) (22 * s) - dado, (int) (16 * s), dado, dadoSalida, Tema.DORADO_HOVER, Tema.TEXTO_OSC);

        // Área cuadrada del mini tablero
        int tamTablero = (int) Math.min(w - 48 * s, h - 118 * s);
        int tx = (w - tamTablero) / 2;
        int ty = (int) (64 * s);

        dibujarTablero(g, tx, ty, tamTablero);

        // Pie informativo
        String pie = fichas + " fichas · " + seguras + " seguras por ala · sale con " + dadoSalida;
        g.setFont(Tema.ayuda().deriveFont((float) (Tema.ayuda().getSize2D() * s)));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Tema.DORADO_HOVER);
        g.drawString(pie, (w - fm.stringWidth(pie)) / 2, h - (int) (22 * s));

        g.dispose();
    }

    // ==================================================================
    // Mini tablero con la misma geometría que el tablero de la partida:
    // 21 unidades, brazos de 3 columnas x 8 filas, casillas 1..68.
    // ==================================================================

    private static final int UNIDADES = 21;
    /** Brazos: 0 arriba (rojo), 1 derecha (azul), 2 abajo (amarillo), 3 izquierda (verde). */
    private static final Color[] COLOR_BRAZO = {Tema.ROJO, Tema.AZUL, Tema.AMARILLO, Tema.VERDE};
    /** Casilla central exterior de cada brazo (entrada al pasillo de ese color). */
    private static final int[] CASILLA_ENTRADA = {34, 17, 68, 51};
    /** Inicio de ala (casilla - 1) de cada brazo: rojo 35..51, azul 18..34, amarillo 1..17, verde 52..68. */
    private static final int[] INICIO_ALA = {34, 17, 0, 51};
    /** Misma regla que el Dominio: la salida es la primera segura y luego estas posiciones del ala. */
    private static final int[] CANDIDATAS_SEGURAS_ALA = {12, 17, 1, 8, 5, 15, 10, 3};

    private double u;
    private double ox;
    private double oy;

    private void dibujarTablero(Graphics2D g, int x, int y, int s) {
        g.setColor(new Color(0x19, 0x08, 0x1F));
        g.fill(new RoundRectangle2D.Double(x, y, s, s, 16, 16));
        g.setColor(Tema.DORADO_OSC);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(new RoundRectangle2D.Double(x, y, s, s, 16, 16));

        double margen = s * 0.035;
        u = (s - 2 * margen) / UNIDADES;
        ox = x + margen;
        oy = y + margen;

        // Casas de las esquinas
        dibujarCasa(g, ox, oy, Tema.ROJO);
        dibujarCasa(g, ox + 14 * u, oy, Tema.AZUL);
        dibujarCasa(g, ox + 14 * u, oy + 14 * u, Tema.AMARILLO);
        dibujarCasa(g, ox, oy + 14 * u, Tema.VERDE);

        java.util.Set<Integer> casillasSeguras = calcularSeguras();
        for (int brazo = 0; brazo < 4; brazo++) {
            // Pasillo de llegada
            for (int k = 1; k <= 7; k++) {
                Shape p = celda(brazo, 1, k);
                Color c = COLOR_BRAZO[brazo];
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 150));
                g.fill(p);
                g.setColor(new Color(0, 0, 0, 90));
                g.setStroke(new BasicStroke(0.6f));
                g.draw(p);
            }
        }
        for (int n = 1; n <= 68; n++) {
            Shape c = casilla(n);
            int brazoSalida = brazoDeSalida(n);
            boolean segura = casillasSeguras.contains(n);
            if (brazoSalida >= 0) {
                Color col = COLOR_BRAZO[brazoSalida];
                int alpha = Math.round(205 + 50 * pulsoBrillo);
                g.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), alpha));
            } else if (segura) {
                int alpha = Math.round(190 + 65 * pulsoBrillo);
                g.setColor(new Color(Tema.DORADO_HOVER.getRed(), Tema.DORADO_HOVER.getGreen(),
                        Tema.DORADO_HOVER.getBlue(), alpha));
            } else {
                g.setColor(new Color(0x2F, 0x13, 0x38));
            }
            g.fill(c);
            g.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 70));
            g.setStroke(new BasicStroke(0.6f));
            g.draw(c);

            java.awt.geom.Rectangle2D b = c.getBounds2D();
            double r = u * 0.3;
            if (brazoSalida >= 0) {
                // Salida: círculo blanco con borde dorado
                g.setColor(new Color(255, 255, 255, 235));
                g.fill(new Ellipse2D.Double(b.getCenterX() - r, b.getCenterY() - r, 2 * r, 2 * r));
                g.setColor(Tema.DORADO_HOVER);
                g.setStroke(new BasicStroke(1.4f));
                g.draw(new Ellipse2D.Double(b.getCenterX() - r, b.getCenterY() - r, 2 * r, 2 * r));
            } else if (segura) {
                g.setColor(Tema.TEXTO_OSC);
                g.fill(estrella(b.getCenterX(), b.getCenterY(), r, r * 0.45));
            }
        }

        // Meta central
        for (int brazo = 0; brazo < 4; brazo++) {
            java.awt.geom.Path2D tri = new java.awt.geom.Path2D.Double();
            tri.moveTo(8, 8);
            tri.lineTo(13, 8);
            tri.lineTo(10.5, 10.5);
            tri.closePath();
            g.setColor(COLOR_BRAZO[brazo]);
            g.fill(enPixeles(tri, brazo));
        }
        double rm = u * 1.05;
        g.setColor(Tema.DORADO);
        g.fill(new Ellipse2D.Double(ox + 10.5 * u - rm, oy + 10.5 * u - rm, 2 * rm, 2 * rm));
        g.setColor(Tema.TEXTO_OSC);
        g.setFont(Tema.fuenteTitulo((float) (u * 0.62)));
        FontMetrics fm = g.getFontMetrics();
        String txt = "META";
        g.drawString(txt, (float) (ox + 10.5 * u - fm.stringWidth(txt) / 2.0),
                (float) (oy + 10.5 * u + fm.getAscent() / 2.8));
    }

    /** Brazo cuya salida es la casilla n, o -1 si no es salida. */
    private int brazoDeSalida(int n) {
        for (int brazo = 0; brazo < 4; brazo++) {
            if (INICIO_ALA[brazo] + dadoSalida == n) {
                return brazo;
            }
        }
        return -1;
    }

    private java.util.Set<Integer> calcularSeguras() {
        java.util.List<Integer> posiciones = new java.util.ArrayList<>();
        posiciones.add(dadoSalida);
        for (int candidata : CANDIDATAS_SEGURAS_ALA) {
            if (posiciones.size() >= seguras) {
                break;
            }
            if (!posiciones.contains(candidata)) {
                posiciones.add(candidata);
            }
        }
        java.util.Set<Integer> res = new java.util.HashSet<>();
        for (int ala = 0; ala < 4; ala++) {
            for (int p : posiciones) {
                res.add(ala * 17 + p);
            }
        }
        return res;
    }

    private void dibujarCasa(Graphics2D g, double x, double y, Color color) {
        double tam = 7 * u;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 210));
        g.fill(new RoundRectangle2D.Double(x + 2, y + 2, tam - 4, tam - 4, 12, 12));
        g.setColor(new Color(255, 255, 255, 225));
        double m = u * 1.2;
        g.fill(new RoundRectangle2D.Double(x + m, y + m, tam - 2 * m, tam - 2 * m, 10, 10));

        // Hasta 6 fichas en cuadrícula 2x2 o 3x2 dentro de la casa
        double innerX = x + m + 4;
        double innerY = y + m + 4;
        double innerW = tam - 2 * m - 8;
        double innerH = tam - 2 * m - 8;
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

    private Shape celda(int brazo, int col, int fila) {
        double ancho = 7.0 / 3.0;
        Shape enUnidades;
        if (fila < 7) {
            enUnidades = new java.awt.geom.Rectangle2D.Double(7 + col * ancho, fila, ancho, 1);
        } else {
            double anchoInterno = 5.0 / 3.0;
            java.awt.geom.Path2D p = new java.awt.geom.Path2D.Double();
            p.moveTo(7 + col * ancho, 7);
            p.lineTo(7 + (col + 1) * ancho, 7);
            p.lineTo(8 + (col + 1) * anchoInterno, 8);
            p.lineTo(8 + col * anchoInterno, 8);
            p.closePath();
            enUnidades = p;
        }
        return enPixeles(enUnidades, brazo);
    }

    private Shape enPixeles(Shape enUnidades, int brazo) {
        java.awt.geom.AffineTransform t = new java.awt.geom.AffineTransform();
        t.translate(ox, oy);
        t.scale(u, u);
        t.rotate(Math.toRadians(90 * brazo), UNIDADES / 2.0, UNIDADES / 2.0);
        return t.createTransformedShape(enUnidades);
    }

    private Shape casilla(int numero) {
        for (int brazo = 0; brazo < 4; brazo++) {
            int entrada = CASILLA_ENTRADA[brazo];
            for (int fila = 0; fila < 8; fila++) {
                if (numero == normalizar(entrada + 1 + fila)) {
                    return celda(brazo, 0, fila);
                }
                if (numero == normalizar(entrada - 1 - fila)) {
                    return celda(brazo, 2, fila);
                }
            }
            if (numero == entrada) {
                return celda(brazo, 1, 0);
            }
        }
        throw new IllegalArgumentException("Casilla inválida: " + numero);
    }

    private static int normalizar(int n) {
        return Math.floorMod(n - 1, 68) + 1;
    }

    private static Shape estrella(double cx, double cy, double rExt, double rInt) {
        java.awt.geom.Path2D p = new java.awt.geom.Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            double r = (i % 2 == 0) ? rExt : rInt;
            double px = cx + Math.cos(ang) * r;
            double py = cy + Math.sin(ang) * r;
            if (i == 0) {
                p.moveTo(px, py);
            } else {
                p.lineTo(px, py);
            }
        }
        p.closePath();
        return p;
    }
}
