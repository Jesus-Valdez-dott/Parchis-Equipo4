package com.parchis.presentacion;

import com.parchis.presentacion.ui.BannerMensaje;
import com.parchis.presentacion.ui.BotonPrimario;
import com.parchis.presentacion.ui.BotonSecundario;
import com.parchis.presentacion.ui.IconosJuego;
import com.parchis.presentacion.ui.PanelFondo;
import com.parchis.presentacion.ui.Tema;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Shape;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Pantalla de Inicio rediseñada con la identidad "Noche de Parchís".
 */
public class PantallaInicioPanel extends PanelFondo {

    private static final long serialVersionUID = 1L;

    private final BannerMensaje banner = new BannerMensaje();
    private final BotonPrimario btnCrearPartida = new BotonPrimario("Crear partida", IconosJuego.Tipo.CORONA);
    private final BotonPrimario btnUnirse = new BotonPrimario("Unirse a partida", IconosJuego.Tipo.PUERTA);
    private final BotonSecundario btnPersonalizar = new BotonSecundario("Personalizar");

    private double parallaxX = 0;
    private double parallaxY = 0;

    public PantallaInicioPanel(Runnable alCrearPartida) {
        this(alCrearPartida, null, null);
    }

    public PantallaInicioPanel(Runnable alCrearPartida, Runnable alUnirse, Runnable alPersonalizar) {
        setLayout(new BorderLayout());

        // Parallax muy sutil en las fichas decorativas de los lados
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (getWidth() > 0 && getHeight() > 0) {
                    parallaxX = ((e.getX() / (double) getWidth()) - 0.5) * 18.0;
                    parallaxY = ((e.getY() / (double) getHeight()) - 0.5) * 14.0;
                    repaint();
                }
            }
        });

        // Banner superior integrado para avisos de otros CU
        JPanel zonaBanner = new JPanel(new GridBagLayout());
        zonaBanner.setOpaque(false);
        zonaBanner.setBorder(BorderFactory.createEmptyBorder(16, 24, 0, 24));
        GridBagConstraints gbcBanner = new GridBagConstraints();
        gbcBanner.fill = GridBagConstraints.HORIZONTAL;
        gbcBanner.weightx = 1.0;
        zonaBanner.add(banner, gbcBanner);
        add(zonaBanner, BorderLayout.NORTH);

        // Centro: Logo animado + botones principales + secundario
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        LogoParchis logo = new LogoParchis();
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JPanel filaPrincipales = new JPanel(new GridBagLayout());
        filaPrincipales.setOpaque(false);
        btnCrearPartida.setPreferredSize(new Dimension(260, 70));
        btnUnirse.setPreferredSize(new Dimension(260, 70));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 12, 0, 12);
        filaPrincipales.add(btnCrearPartida, gbc);
        filaPrincipales.add(btnUnirse, gbc);

        btnPersonalizar.setPreferredSize(new Dimension(240, 54));
        btnPersonalizar.setMaximumSize(new Dimension(240, 54));
        btnPersonalizar.setAlignmentX(CENTER_ALIGNMENT);

        btnCrearPartida.addActionListener(e -> {
            banner.ocultar();
            alCrearPartida.run();
        });
        btnUnirse.addActionListener(e -> {
            if (alUnirse != null) {
                banner.ocultar();
                alUnirse.run();
            } else {
                banner.mostrar(BannerMensaje.Tipo.INFO,
                        "Unirse a partida pertenece al caso de uso CU-02.");
            }
        });
        btnPersonalizar.addActionListener(e -> {
            if (alPersonalizar != null) {
                banner.ocultar();
                alPersonalizar.run();
            } else {
                banner.mostrar(BannerMensaje.Tipo.INFO,
                        "Personalizar jugador está pendiente (CU-03).");
            }
        });

        centro.add(Box.createVerticalGlue());
        centro.add(logo);
        centro.add(Box.createVerticalStrut(28));
        centro.add(filaPrincipales);
        centro.add(Box.createVerticalStrut(20));
        centro.add(btnPersonalizar);
        centro.add(Box.createVerticalGlue());

        add(centro, BorderLayout.CENTER);

        // Pie: Salir (texto) y versión en gris tenue
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(0, 28, 18, 28));

        JButton btnSalir = new JButton("Salir");
        btnSalir.setFont(Tema.ayuda().deriveFont(14f));
        btnSalir.setForeground(Tema.TEXTO_SUAVE);
        btnSalir.setContentAreaFilled(false);
        btnSalir.setBorderPainted(false);
        btnSalir.setFocusPainted(true);
        btnSalir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSalir.addActionListener(e -> System.exit(0));

        JLabel lblVersion = new JLabel("v1.0 · Parchís P2P");
        lblVersion.setFont(Tema.ayuda());
        lblVersion.setForeground(new Color(0x9E, 0x8A, 0xA6));

        pie.add(btnSalir, BorderLayout.WEST);
        pie.add(lblVersion, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);

        int w = getWidth();
        int h = getHeight();

        double panelX = w * 0.13;
        double panelY = h * 0.06;
        double panelW = w * 0.74;
        double panelH = h * 0.875;
        g.setColor(new Color(0x0D, 0x05, 0x19, 86));
        g.fill(new RoundRectangle2D.Double(panelX, panelY, panelW, panelH, 38, 38));
        g.setColor(new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 42));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(panelX + 1, panelY + 1,
                panelW - 2, panelH - 2, 38, 38));

        // 4 fichas grandes difuminadas en los bordes con parallax sutil
        dibujarFichaDecorativa(g, 80 + parallaxX * 0.7, h * 0.25 + parallaxY * 0.7, 92, -0.25, Tema.ROJO);
        dibujarFichaDecorativa(g, 110 + parallaxX * 1.1, h * 0.72 + parallaxY * 1.1, 110, 0.20, Tema.VERDE);
        dibujarFichaDecorativa(g, w - 180 + parallaxX * 0.8, h * 0.22 + parallaxY * 0.8, 98, 0.28, Tema.AZUL);
        dibujarFichaDecorativa(g, w - 195 + parallaxX * 1.2, h * 0.70 + parallaxY * 1.2, 112, -0.18, Tema.AMARILLO);

        g.dispose();
    }

    private void dibujarFichaDecorativa(Graphics2D g0, double x, double y, double tam, double rot, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
        g.rotate(rot, x + tam / 2.0, y + tam / 2.0);
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x, y, tam, tam));
        g.setColor(new Color(255, 255, 255, 90));
        g.fill(new Ellipse2D.Double(x + tam * 0.18, y + tam * 0.16, tam * 0.28, tam * 0.28));
        g.dispose();
    }

    /**
     * Logo "Parchís!" ~2x con 4 fichas que rebotan al abrir y respiran suavemente.
     */
    private static class LogoParchis extends JComponent {

        private static final long serialVersionUID = 1L;
        private static final Color[] COLORES = {Tema.AZUL, Tema.ROJO, Tema.VERDE, Tema.AMARILLO};

        private final Timer timer;
        private long inicioMs;
        private double faseRespiracion = 0;

        LogoParchis() {
            setPreferredSize(new Dimension(560, 210));
            setMaximumSize(new Dimension(560, 210));
            setOpaque(false);

            timer = new Timer(16, e -> {
                if (inicioMs == 0) {
                    inicioMs = System.currentTimeMillis();
                }
                faseRespiracion = (faseRespiracion + (16.0 / 3000.0) * Math.PI * 2.0) % (Math.PI * 2.0);
                repaint();
            });

            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (isShowing()) {
                        inicioMs = System.currentTimeMillis();
                        timer.start();
                    } else {
                        timer.stop();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);

            int w = getWidth();
            long transcurrido = inicioMs == 0 ? 1000 : (System.currentTimeMillis() - inicioMs);
            double escalaResp = 1.0 + 0.015 * (1.0 + Math.sin(faseRespiracion)); // 1.0 .. 1.03

            // 4 fichas sobre el logo con rebote escalonado inicial
            int baseFichasX = w / 2 - 96;
            for (int i = 0; i < 4; i++) {
                long tFicha = Math.max(0, transcurrido - i * 80L);
                double rebote = tFicha < 500 ? Math.abs(Math.sin((tFicha / 500.0) * Math.PI)) * -18.0 : 0.0;

                double cx = baseFichasX + i * 52 + 16;
                double cy = 38 + rebote + 16;
                Graphics2D gf = (Graphics2D) g.create();
                gf.translate(cx, cy);
                gf.scale(escalaResp, escalaResp);
                gf.setColor(new Color(0, 0, 0, 100));
                gf.fill(new Ellipse2D.Double(-16, -13, 32, 32));
                gf.setColor(COLORES[i]);
                gf.fill(new Ellipse2D.Double(-16, -16, 32, 32));
                gf.setColor(new Color(255, 255, 255, 130));
                gf.fill(new Ellipse2D.Double(-9, -10, 9, 9));
                gf.dispose();
            }

            // Texto "Parchís!" estilo Lilita One con contorno café y sombra
            g.setFont(Tema.fuenteTitulo(92f));
            String texto = "Parchís!";
            FontMetrics fm = g.getFontMetrics();
            int tx = (w - fm.stringWidth(texto)) / 2;
            int ty = 166;

            TextLayout tl = new TextLayout(texto, g.getFont(), g.getFontRenderContext());
            Shape contorno = tl.getOutline(AffineTransform.getTranslateInstance(tx, ty));

            // Sombra
            Graphics2D gSombra = (Graphics2D) g.create();
            gSombra.translate(0, 6);
            gSombra.setColor(new Color(0, 0, 0, 140));
            gSombra.fill(contorno);
            gSombra.dispose();

            // Contorno café
            g.setColor(new Color(0x4E, 0x28, 0x06));
            g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(contorno);

            // Relleno dorado
            g.setColor(Tema.DORADO_HOVER);
            g.fill(contorno);
            g.dispose();
        }
    }
}
