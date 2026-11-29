package com.parchis.presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Pantalla 1 (INICIO) fiel al storyboard de CU-01.
 */
public class PantallaInicioPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final EstiloStoryboard.BotonRedondeado btnCrearPartida =
            new EstiloStoryboard.BotonRedondeado("Crear Partida", EstiloStoryboard.DORADO_BARRA, EstiloStoryboard.TEXTO_OSCURO, 64, 18, true);
    private final EstiloStoryboard.BotonRedondeado btnPersonalizar =
            new EstiloStoryboard.BotonRedondeado("Personalizar", EstiloStoryboard.DORADO_BARRA, EstiloStoryboard.TEXTO_OSCURO, 64, 18, false);
    private final EstiloStoryboard.BotonRedondeado btnUnirse =
            new EstiloStoryboard.BotonRedondeado("Unirse a Partida", EstiloStoryboard.DORADO_BARRA, EstiloStoryboard.TEXTO_OSCURO, 64, 18, false);
    private final JLabel lblAviso = new JLabel("", SwingConstants.CENTER);

    public PantallaInicioPanel(Runnable alCrearPartida) {
        setLayout(null);
        setBackground(EstiloStoryboard.FONDO);

        btnCrearPartida.setBounds(215, 315, 200, 80);
        btnPersonalizar.setBounds(540, 315, 200, 80);
        btnUnirse.setBounds(865, 315, 200, 80);

        btnCrearPartida.addActionListener(e -> {
            lblAviso.setText("");
            alCrearPartida.run();
        });

        btnPersonalizar.addActionListener(e -> mostrarAviso("Personalizar jugador pertenece al caso de uso CU-03."));
        btnUnirse.addActionListener(e -> mostrarAviso("Unirse a partida pertenece al caso de uso CU-02."));

        lblAviso.setBounds(340, 430, 600, 26);
        lblAviso.setFont(EstiloStoryboard.fuenteTexto(13, false));
        lblAviso.setForeground(EstiloStoryboard.DORADO_TITULO);

        add(btnCrearPartida);
        add(btnPersonalizar);
        add(btnUnirse);
        add(lblAviso);
    }

    private void mostrarAviso(String mensaje) {
        lblAviso.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Parchís P2P", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        EstiloStoryboard.suavizar(g);

        double sx = getWidth() / 1280.0;
        double sy = getHeight() / 720.0;
        g.scale(sx, sy);

        // Líneas doradas decorativas
        g.setColor(new Color(0xDE, 0xA5, 0x53, 55));
        g.setStroke(new BasicStroke(7f));
        dibujarLineas(g);
        g.setColor(EstiloStoryboard.DORADO_TITULO);
        g.setStroke(new BasicStroke(2.5f));
        dibujarLineas(g);

        // 4 fichas de colores sobre el título
        Color[] fichas = {
            EstiloStoryboard.FICHA_AZUL,
            EstiloStoryboard.FICHA_ROJA,
            EstiloStoryboard.FICHA_VERDE,
            EstiloStoryboard.FICHA_AMARILLA
        };
        int startX = 574;
        for (int i = 0; i < fichas.length; i++) {
            g.setColor(fichas[i]);
            g.fill(new Ellipse2D.Double(startX + i * 36, 48, 22, 22));
            g.setColor(new Color(255, 255, 255, 110));
            g.fill(new Ellipse2D.Double(startX + i * 36 + 5, 52, 7, 7));
        }

        // Título "Parchis!"
        g.setFont(EstiloStoryboard.fuenteTitulo(64));
        g.setColor(EstiloStoryboard.DORADO_TITULO);
        String titulo = "Parchis!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(titulo, (1280 - fm.stringWidth(titulo)) / 2, 138);

        g.dispose();
    }

    private void dibujarLineas(Graphics2D g) {
        double[][] lineas = {
            {160, -5, 520, 215}, {-5, 84, 182, 198}, {-5, 560, 176, 452}, {40, 725, 530, 435},
            {1120, -5, 760, 215}, {1285, 84, 1098, 198}, {1285, 560, 1104, 452}, {1240, 725, 750, 435},
            {430, -5, 555, 68}, {850, -5, 725, 68},
            {345, 725, 640, 530}, {640, 530, 935, 725}
        };
        for (double[] l : lineas) {
            g.draw(new Line2D.Double(l[0], l[1], l[2], l[3]));
        }
        g.draw(new Ellipse2D.Double(640 - 155, 355 - 155, 310, 310));
        g.draw(pista(-10, 338, 200, 450, true));
        g.draw(pista(-10, 334, 248, 405, true));
        g.draw(pista(1290, 942, 200, 450, false));
        g.draw(pista(1290, 946, 248, 405, false));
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
}
