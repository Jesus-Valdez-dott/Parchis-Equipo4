package com.parchis.presentacion;

import com.parchis.dominio.ConfiguracionPartida;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Pantalla 3 (LOBBY) fiel al storyboard de CU-01.
 */
public class PantallaLobbyPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel lblResumen = new JLabel("Fichas: 4  |  Seguras: 3  |  Dado salida: 5  |  Host TCP: 5000", SwingConstants.CENTER);
    private final JLabel lblMinimo = new JLabel("Mínimo 2 jugadores para iniciar la partida", SwingConstants.CENTER);
    private final EstiloStoryboard.BotonRedondeado btnSalir =
            new EstiloStoryboard.BotonRedondeado("Salir", EstiloStoryboard.ROJO_CANCELAR, Color.WHITE, 12, 14, false);
    private final EstiloStoryboard.BotonRedondeado btnIniciar =
            new EstiloStoryboard.BotonRedondeado("Iniciar Partida", EstiloStoryboard.VERDE_CONFIRMAR, Color.BLACK, 12, 14, false);

    public PantallaLobbyPanel(Runnable alSalir) {
        setLayout(null);
        setBackground(EstiloStoryboard.FONDO);

        lblResumen.setBounds(240, 142, 800, 34);
        lblResumen.setFont(EstiloStoryboard.fuenteTexto(14, true));
        lblResumen.setForeground(EstiloStoryboard.TEXTO_OSCURO);

        lblMinimo.setBounds(440, 622, 400, 22);
        lblMinimo.setFont(EstiloStoryboard.fuenteTexto(12, false));
        lblMinimo.setForeground(EstiloStoryboard.TEXTO_GRIS);

        btnSalir.setBounds(56, 616, 110, 42);
        btnSalir.addActionListener(e -> alSalir.run());

        btnIniciar.setBounds(1070, 616, 155, 42);
        btnIniciar.setEnabled(false); // Deshabilitado con 1 jugador (CU-04)

        add(lblResumen);
        add(lblMinimo);
        add(btnSalir);
        add(btnIniciar);
    }

    public void actualizarResumen(ConfiguracionPartida config, int puerto) {
        if (config != null) {
            lblResumen.setText(String.format(
                    "Fichas: %d   |   Seguras: %d   |   Dado salida: %d   |   Host TCP: %d",
                    config.getNumFichasPorJugador(),
                    config.getNumCasillasSegurasPorAla(),
                    config.getNumDadoSalida(),
                    puerto));
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        EstiloStoryboard.suavizar(g);

        // Título "Lobby"
        g.setFont(EstiloStoryboard.fuenteTitulo(64));
        g.setColor(EstiloStoryboard.DORADO_TITULO);
        FontMetrics fm = g.getFontMetrics();
        String titulo = "Lobby";
        g.drawString(titulo, (getWidth() - fm.stringWidth(titulo)) / 2, 102);

        // Barra dorada superior con resumen
        g.setColor(EstiloStoryboard.DORADO_BARRA);
        g.fill(new RoundRectangle2D.Double(240, 142, 800, 34, 16, 16));

        // Cuadrícula 2x2 de jugadores
        int[][] coords = {{240, 210}, {656, 210}, {240, 390}, {656, 390}};
        int cardW = 384;
        int cardH = 152;

        // Tarjeta 1: Anfitrión (Host)
        dibujarTarjetaHost(g, coords[0][0], coords[0][1], cardW, cardH);

        // Tarjetas 2..4: Esperando jugador...
        for (int i = 1; i < 4; i++) {
            dibujarTarjetaEspera(g, coords[i][0], coords[i][1], cardW, cardH);
        }

        g.dispose();
    }

    private void dibujarTarjetaHost(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(EstiloStoryboard.TARJETA_HOST);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 20, 20));

        // Avatar circular izquierdo
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(x + 24, y + 38, 66, 66));
        g.setColor(new Color(0x6E, 0x35, 0xB1));
        g.fill(new Ellipse2D.Double(x + 29, y + 43, 56, 56));

        // Etiqueta JUGADOR 1
        g.setFont(EstiloStoryboard.fuenteTexto(11, true));
        g.setColor(new Color(0x55, 0x3E, 0x26));
        g.drawString("JUGADOR 1", x + 110, y + 44);

        // Caja oscura del nombre
        g.setColor(EstiloStoryboard.FONDO);
        g.fill(new RoundRectangle2D.Double(x + 110, y + 54, 245, 42, 12, 12));
        g.setFont(EstiloStoryboard.fuenteTexto(15, true));
        g.setColor(Color.WHITE);
        g.drawString("Anfitrión (Host)", x + 126, y + 81);

        // Badge HOST verde
        g.setColor(EstiloStoryboard.VERDE_CONFIRMAR);
        g.fill(new RoundRectangle2D.Double(x + w - 74, y + h - 34, 56, 22, 10, 10));
        g.setFont(EstiloStoryboard.fuenteTexto(11, true));
        g.setColor(Color.BLACK);
        g.drawString("HOST", x + w - 61, y + h - 19);
    }

    private void dibujarTarjetaEspera(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(EstiloStoryboard.TARJETA_ESPERA);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 20, 20));
        g.setColor(new Color(255, 255, 255, 30));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 20, 20));

        g.setColor(EstiloStoryboard.FONDO);
        g.fill(new Ellipse2D.Double(x + w / 2.0 - 20, y + 36, 40, 40));

        g.setFont(EstiloStoryboard.fuenteTexto(13, false));
        g.setColor(new Color(0x28, 0x16, 0x2B));
        FontMetrics fm = g.getFontMetrics();
        String texto = "Esperando jugador...";
        g.drawString(texto, x + (w - fm.stringWidth(texto)) / 2, y + 106);
    }
}
