package com.parchis.presentacion.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Selector numérico compacto [ - ] valor [ + ] con animación tipo rodillo (150 ms),
 * rebote en los límites y soporte para teclado y rueda del mouse.
 */
public class Stepper extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int DURACION_RODILLO_MS = 150;

    private final int min;
    private final int max;
    private int valor;
    private int valorAnterior;
    private int direccion = 1; // +1 sube, -1 baja
    private float progresoRodillo = 1f;
    private float faseRebote = 0f;
    private int dirRebote = 0;

    private boolean hoverMenos;
    private boolean hoverMas;
    private final Timer timerAnim;
    private final List<IntConsumer> oyentes = new ArrayList<>();

    public Stepper(int min, int max, int defecto) {
        this.min = min;
        this.max = max;
        this.valor = Math.max(min, Math.min(max, defecto));
        this.valorAnterior = this.valor;

        setOpaque(false);
        setFocusable(true);
        setPreferredSize(new Dimension(212, 44));
        setMinimumSize(new Dimension(190, 42));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        timerAnim = new Timer(16, e -> actualizarAnimacion());

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !isShowing()) {
                timerAnim.stop();
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                int x = e.getX();
                if (x < 46) {
                    decrementar();
                } else if (x > getWidth() - 46) {
                    incrementar();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverMenos = false;
                hoverMas = false;
                repaint();
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int x = e.getX();
                boolean m = x < 46;
                boolean p = x > getWidth() - 46;
                if (m != hoverMenos || p != hoverMas) {
                    hoverMenos = m;
                    hoverMas = p;
                    repaint();
                }
            }
        });

        addMouseWheelListener(e -> {
            if (!isEnabled()) {
                return;
            }
            if (e.getWheelRotation() < 0) {
                incrementar();
            } else {
                decrementar();
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isEnabled()) {
                    return;
                }
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_DOWN) {
                    decrementar();
                } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_UP) {
                    incrementar();
                }
            }
        });
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int nuevoValor) {
        int ajustado = Math.max(min, Math.min(max, nuevoValor));
        if (ajustado == this.valor) {
            return;
        }
        this.valorAnterior = this.valor;
        this.direccion = ajustado > this.valor ? 1 : -1;
        this.valor = ajustado;
        this.progresoRodillo = 0f;
        timerAnim.start();
        notificarCambio();
        repaint();
    }

    public void incrementar() {
        if (!isEnabled()) {
            return;
        }
        if (valor < max) {
            setValor(valor + 1);
        } else {
            iniciarRebote(1);
        }
    }

    public void decrementar() {
        if (!isEnabled()) {
            return;
        }
        if (valor > min) {
            setValor(valor - 1);
        } else {
            iniciarRebote(-1);
        }
    }

    public void agregarOyente(IntConsumer oyente) {
        if (oyente != null) {
            oyentes.add(oyente);
        }
    }

    private void iniciarRebote(int dir) {
        this.dirRebote = dir;
        this.faseRebote = 1f;
        timerAnim.start();
    }

    private void actualizarAnimacion() {
        boolean activo = false;
        if (progresoRodillo < 1f) {
            progresoRodillo = Math.min(1f, progresoRodillo + (16f / DURACION_RODILLO_MS));
            activo = true;
        }
        if (faseRebote > 0f) {
            faseRebote = Math.max(0f, faseRebote - 0.12f);
            activo = true;
        }
        if (!activo) {
            timerAnim.stop();
        }
        repaint();
    }

    private void notificarCambio() {
        for (IntConsumer o : oyentes) {
            o.accept(valor);
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int w = getWidth();
        int h = getHeight();
        int desplazamientoRebote = Math.round((float) Math.sin(faseRebote * Math.PI) * 5f * dirRebote);

        g.translate(desplazamientoRebote, 0);

        // Cápsula contenedora
        g.setColor(new Color(0x23, 0x0B, 0x2A, 220));
        g.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, h - 4, h - 4));
        g.setColor(isFocusOwner() ? Tema.DORADO_HOVER : new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 140));
        g.setStroke(new BasicStroke(isFocusOwner() ? 2.0f : 1.2f));
        g.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, h - 4, h - 4));

        // Botón [-]
        dibujarBotonCircular(g, 6, (h - 32) / 2, 32, "-", valor > min && isEnabled(), hoverMenos);

        // Botón [+]
        dibujarBotonCircular(g, w - 38, (h - 32) / 2, 32, "+", valor < max && isEnabled(), hoverMas);

        // Número central con animación tipo rodillo
        g.clipRect(44, 4, w - 88, h - 8);
        g.setFont(Tema.fuenteTitulo(24f));
        FontMetrics fm = g.getFontMetrics();
        int baseY = (h - fm.getHeight()) / 2 + fm.getAscent();

        if (progresoRodillo >= 1f) {
            dibujarNumeroCentrado(g, String.valueOf(valor), w, baseY, 1f);
        } else {
            float t = progresoRodillo;
            int dy = Math.round(22 * t * direccion);
            dibujarNumeroCentrado(g, String.valueOf(valorAnterior), w, baseY - dy, 1f - t);
            dibujarNumeroCentrado(g, String.valueOf(valor), w, baseY + Math.round(22 * (1f - t) * direccion), t);
        }

        g.dispose();
    }

    private void dibujarNumeroCentrado(Graphics2D g, String txt, int w, int y, float alpha) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Tema.TEXTO_CLARO);
        g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, y);
        g2.dispose();
    }

    private void dibujarBotonCircular(Graphics2D g, int x, int y, int tam, String signo, boolean activo, boolean hover) {
        Graphics2D g2 = (Graphics2D) g.create();
        if (!activo) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        }
        g2.setColor(hover && activo ? Tema.DORADO_HOVER : Tema.DORADO);
        g2.fill(new Ellipse2D.Double(x, y, tam, tam));
        g2.setFont(Tema.fuenteTexto(20f, true));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Tema.TEXTO_OSC);
        int tx = x + (tam - fm.stringWidth(signo)) / 2;
        int ty = y + (tam - fm.getHeight()) / 2 + fm.getAscent() - 1;
        g2.drawString(signo, tx, ty);
        g2.dispose();
    }
}
