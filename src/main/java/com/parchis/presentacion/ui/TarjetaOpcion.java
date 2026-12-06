package com.parchis.presentacion.ui;

import Presentacion.estilo.Escalador;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tarjeta translúcida reutilizable para una opción de configuración:
 * ícono a la izquierda, título y ayuda en el centro, Stepper a la derecha.
 */
public class TarjetaOpcion extends JPanel {

    private static final long serialVersionUID = 1L;

    private final IconosJuego.Tipo tipoIcono;
    private final Stepper stepper;
    private boolean hover;
    private int valorDadoIcono = 5;
    private double anguloDado = 0;
    private final javax.swing.Timer timerGiroDado;

    public TarjetaOpcion(IconosJuego.Tipo tipoIcono, String titulo, String textoAyuda, Stepper stepper) {
        this(tipoIcono, titulo, textoAyuda, stepper, null);
    }

    public TarjetaOpcion(IconosJuego.Tipo tipoIcono, String titulo, String textoAyuda, Stepper stepper, JComponent extraInferior) {
        this.tipoIcono = tipoIcono;
        this.stepper = stepper;
        this.valorDadoIcono = stepper.getValor();

        setOpaque(false);
        setLayout(new BorderLayout(Tema.ESP_16, 0));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        timerGiroDado = new javax.swing.Timer(16, e -> {
            anguloDado += 0.35;
            if (anguloDado >= Math.PI * 2) {
                anguloDado = 0;
                ((javax.swing.Timer) e.getSource()).stop();
            }
            repaint();
        });

        if (tipoIcono == IconosJuego.Tipo.DADO) {
            stepper.agregarOyente(v -> {
                this.valorDadoIcono = v;
                this.anguloDado = 0.01;
                timerGiroDado.start();
                repaint();
            });
        }

        // Espacio reservado para el ícono izquierdo dibujado en paintComponent
        JPanel espaciadorIcono = new JPanel();
        espaciadorIcono.setOpaque(false);
        espaciadorIcono.setPreferredSize(new Dimension(44, 44));
        add(espaciadorIcono, BorderLayout.WEST);

        // Centro: título, ayuda y componente extra opcional
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.etiqueta());
        lblTitulo.setForeground(Tema.TEXTO_CLARO);
        lblTitulo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblAyuda = new JLabel(textoAyuda);
        lblAyuda.setFont(Tema.ayuda());
        lblAyuda.setForeground(Tema.TEXTO_SUAVE);
        lblAyuda.setAlignmentX(LEFT_ALIGNMENT);

        centro.add(lblTitulo);
        centro.add(Box.createVerticalStrut(3));
        centro.add(lblAyuda);
        if (extraInferior != null) {
            extraInferior.setAlignmentX(LEFT_ALIGNMENT);
            centro.add(Box.createVerticalStrut(6));
            centro.add(extraInferior);
        }
        // Centrado vertical: si la tarjeta crece, el texto queda a media altura
        JPanel envolturaCentro = new JPanel(new GridBagLayout());
        envolturaCentro.setOpaque(false);
        GridBagConstraints gbcCentro = new GridBagConstraints();
        gbcCentro.weightx = 1.0;
        gbcCentro.fill = GridBagConstraints.HORIZONTAL;
        gbcCentro.anchor = GridBagConstraints.WEST;
        envolturaCentro.add(centro, gbcCentro);
        add(envolturaCentro, BorderLayout.CENTER);

        // Derecha: Stepper centrado verticalmente
        JPanel panelStepper = new JPanel(new GridBagLayout());
        panelStepper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 8, 0, 0);
        panelStepper.add(stepper, gbc);
        add(panelStepper, BorderLayout.EAST);

        MouseAdapter hoverListener = new MouseAdapter() {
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
        };
        addMouseListener(hoverListener);
        stepper.addMouseListener(hoverListener);
    }

    public Stepper getStepper() {
        return stepper;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int w = getWidth();
        int h = getHeight();
        int offsetY = hover ? -1 : 0;

        // Sombra de elevación
        g.setColor(new Color(0, 0, 0, hover ? 110 : 65));
        g.fill(new RoundRectangle2D.Double(3, 6, w - 6, h - 7, Tema.RADIO_TARJETA, Tema.RADIO_TARJETA));

        // Fondo translúcido de tarjeta
        g.setColor(Tema.TARJETA_FONDO);
        g.fill(new RoundRectangle2D.Double(2, 2 + offsetY, w - 4, h - 6, Tema.RADIO_TARJETA, Tema.RADIO_TARJETA));

        // Borde dorado fino que brilla en hover
        g.setColor(hover ? Tema.DORADO_HOVER : new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 120));
        g.setStroke(new BasicStroke(hover ? 1.8f : 1.1f));
        g.draw(new RoundRectangle2D.Double(2, 2 + offsetY, w - 4, h - 6, Tema.RADIO_TARJETA, Tema.RADIO_TARJETA));

        // Ícono grande izquierdo (crece con la ventana igual que el resto)
        double s = Escalador.factorDe(this);
        int ix = getInsets().left;
        int lado = (int) Math.round(38 * s);
        int iy = (h - lado) / 2 + offsetY;
        g.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 34));
        g.fill(new RoundRectangle2D.Double(ix, iy, lado, lado, 12 * s, 12 * s));

        int margen = (int) Math.round(7 * s);
        int icono = lado - 2 * margen;
        if (tipoIcono == IconosJuego.Tipo.DADO) {
            Graphics2D gDado = (Graphics2D) g.create();
            gDado.rotate(anguloDado, ix + lado / 2.0, iy + lado / 2.0);
            IconosJuego.dibujarDado(gDado, ix + margen, iy + margen, icono, valorDadoIcono, Tema.DORADO_HOVER, Tema.TEXTO_OSC);
            gDado.dispose();
        } else {
            IconosJuego.dibujar(g, tipoIcono, ix + margen, iy + margen, icono, Tema.DORADO_HOVER);
        }

        g.dispose();
        super.paintComponent(g0);
    }
}
