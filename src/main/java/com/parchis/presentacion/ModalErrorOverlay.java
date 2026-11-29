package com.parchis.presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Overlay oscuro semitransparente con modal centrado para Pantallas 4 (DS-03) y 5 (DS-04).
 */
public class ModalErrorOverlay extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel lblTitulo = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblMensaje = new JLabel("", SwingConstants.CENTER);
    private final EstiloStoryboard.BotonRedondeado btnAccion =
            new EstiloStoryboard.BotonRedondeado("Aceptar", EstiloStoryboard.ROJO_CANCELAR, Color.WHITE, 14, 15, false);

    public ModalErrorOverlay(Runnable alCerrar) {
        setOpaque(false);
        setVisible(false);
        setLayout(new GridBagLayout());

        // Bloquea clics hacia el fondo mientras el modal está abierto
        addMouseListener(new MouseAdapter() {
        });

        JPanel tarjeta = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                EstiloStoryboard.suavizar(g);
                g.setColor(EstiloStoryboard.FONDO_MODAL);
                g.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, 22, 22));
                g.setColor(EstiloStoryboard.BORDE_MODAL_ERROR);
                g.setStroke(new BasicStroke(2.5f));
                g.draw(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, 22, 22));
                g.dispose();
            }
        };
        tarjeta.setOpaque(false);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        tarjeta.setPreferredSize(new java.awt.Dimension(460, 220));

        lblTitulo.setFont(EstiloStoryboard.fuenteTitulo(24));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(CENTER_ALIGNMENT);

        lblMensaje.setFont(EstiloStoryboard.fuenteTexto(14, false));
        lblMensaje.setForeground(new Color(0xEB, 0xDF, 0xEE));
        lblMensaje.setAlignmentX(CENTER_ALIGNMENT);

        btnAccion.setAlignmentX(CENTER_ALIGNMENT);
        btnAccion.setPreferredSize(new java.awt.Dimension(150, 40));
        btnAccion.setMaximumSize(new java.awt.Dimension(150, 40));
        btnAccion.addActionListener(e -> alCerrar.run());

        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createVerticalStrut(16));
        tarjeta.add(lblMensaje);
        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(btnAccion);

        add(tarjeta);
    }

    public void mostrar(String titulo, String mensaje, String textoBoton) {
        lblTitulo.setText(titulo);
        lblMensaje.setText("<html><div style='text-align:center; width:360px;'>" + escaparHtml(mensaje) + "</div></html>");
        btnAccion.setText(textoBoton);
        setVisible(true);
        revalidate();
        repaint();
    }

    public void ocultar() {
        setVisible(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
        super.paintComponent(g0);
    }

    private static String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
