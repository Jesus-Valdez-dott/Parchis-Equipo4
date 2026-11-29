package com.parchis.presentacion.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.HierarchyEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Aviso integrado (sin JOptionPane) con animación de entrada y shake en errores.
 */
public class BannerMensaje extends JPanel {

    private static final long serialVersionUID = 1L;

    public enum Tipo {
        ERROR(Tema.ERROR),
        EXITO(Tema.EXITO),
        INFO(Tema.INFO);

        final Color color;

        Tipo(Color color) {
            this.color = color;
        }
    }

    private Tipo tipoActual = Tipo.INFO;
    private final JLabel lblIcono = new JLabel();
    private final JLabel lblTexto = new JLabel();
    private final Timer timerAnim;
    private final Timer timerAutoOcultar;
    private float progresoEntrada = 1f;
    private float faseShake = 0f;

    public BannerMensaje() {
        setOpaque(false);
        setVisible(false);
        setLayout(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 12));
        setMaximumSize(new Dimension(1000, 52));

        lblIcono.setFont(Tema.fuenteTexto(18f, true));
        lblTexto.setFont(Tema.ayuda().deriveFont(14f));
        lblTexto.setForeground(Tema.TEXTO_CLARO);

        JButton btnCerrar = new JButton("✕");
        btnCerrar.setFont(Tema.fuenteTexto(14f, true));
        btnCerrar.setForeground(Tema.TEXTO_CLARO);
        btnCerrar.setContentAreaFilled(false);
        btnCerrar.setBorderPainted(false);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> ocultar());

        add(lblIcono, BorderLayout.WEST);
        add(lblTexto, BorderLayout.CENTER);
        add(btnCerrar, BorderLayout.EAST);

        timerAnim = new Timer(16, e -> {
            boolean activo = false;
            if (progresoEntrada < 1f) {
                progresoEntrada = Math.min(1f, progresoEntrada + 0.12f);
                activo = true;
            }
            if (faseShake > 0f) {
                faseShake = Math.max(0f, faseShake - 0.08f);
                activo = true;
            }
            if (!activo) {
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        timerAutoOcultar = new Timer(6000, e -> ocultar());
        timerAutoOcultar.setRepeats(false);

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !isShowing()) {
                timerAnim.stop();
                timerAutoOcultar.stop();
            }
        });
    }

    public void mostrar(Tipo tipo, String mensaje) {
        this.tipoActual = tipo;
        lblIcono.setForeground(tipo.color);
        lblIcono.setText(switch (tipo) {
            case ERROR -> "!";
            case EXITO -> "✓";
            case INFO -> "i";
        });
        lblTexto.setText("<html>" + escaparHtml(mensaje) + "</html>");

        progresoEntrada = 0f;
        faseShake = (tipo == Tipo.ERROR) ? 1f : 0f;
        setVisible(true);
        timerAnim.start();

        timerAutoOcultar.stop();
        if (tipo != Tipo.ERROR) {
            timerAutoOcultar.start();
        }
        revalidate();
        repaint();
    }

    public void ocultar() {
        timerAnim.stop();
        timerAutoOcultar.stop();
        setVisible(false);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int dx = Math.round((float) Math.sin(faseShake * Math.PI * 4) * 6f * faseShake);
        int dy = Math.round(-12f * (1f - progresoEntrada));
        g.translate(dx, dy);

        int w = getWidth();
        int h = getHeight();
        g.setColor(new Color(0x28, 0x0C, 0x2F, 235));
        g.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 14, 14));

        g.setColor(new Color(tipoActual.color.getRed(), tipoActual.color.getGreen(), tipoActual.color.getBlue(), 40));
        g.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 14, 14));

        g.setColor(tipoActual.color);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 14, 14));

        g.dispose();
        super.paintComponent(g0);
    }

    private static String escaparHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
