package Presentacion;

import Presentacion.componentes.Boton;
import Presentacion.componentes.Etiqueta;
import Presentacion.componentes.PanelDiseno;
import Presentacion.componentes.TituloDorado;
import Presentacion.estilo.Estilo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Pantalla para ingresar los datos de conexión al Host y mostrar el resultado
 * de la solicitud de unión.
 *
 * @author Equipo 4
 */
public class PantallaUnirsePartida extends PanelDiseno {

    private static final long serialVersionUID = 1L;

    /** Caben 3 tarjetas en la pantalla. */
    public static final int MAX_TARJETAS = 3;

    private final Boton atras = new Boton("Atras", Estilo.ROJO_PURO, new Color(0x30, 0x00, 0x00), 4, 10, false);
    private final Boton conectarPorIp = new Boton("Conectar por IP", Estilo.VERDE, Color.BLACK, 4, 10, false);
    private final List<TarjetaPartida> tarjetas = new ArrayList<>();
    private final Etiqueta subtituloSala = new Etiqueta("Sala privada  ·  Conexión directa por TCP",
            Etiqueta.Tipo.TEXTO, 15, new Color(0xD5, 0xC8, 0xDE));
    private final Etiqueta tituloRapido = new Etiqueta("Un paso rápido para entrar a la partida",
            Etiqueta.Tipo.NEGRITA, 25, Color.WHITE);
    private final Etiqueta descripcionRapida = new Etiqueta(
            "Pide al anfitrión la dirección de su equipo y el puerto de la sala.",
            Etiqueta.Tipo.TEXTO, 15, new Color(0xD5, 0xC8, 0xDE));
    private final Etiqueta[] titulosPasos = {
        new Etiqueta("01  /  IP DEL ANFITRIÓN", Etiqueta.Tipo.NEGRITA, 14, Estilo.DORADO_CLARO),
        new Etiqueta("02  /  PUERTO", Etiqueta.Tipo.NEGRITA, 14, Estilo.DORADO_CLARO),
        new Etiqueta("03  /  VALIDACIÓN", Etiqueta.Tipo.NEGRITA, 14, Estilo.DORADO_CLARO)
    };
    private final Etiqueta[] detallesPasos = {
        new Etiqueta("<html>Ejemplo: <b>192.168.1.20</b><br>En esta PC: <b>localhost</b></html>",
                Etiqueta.Tipo.TEXTO, 13, new Color(0xE2, 0xD8, 0xE8)),
        new Etiqueta("<html>Puerto de la sala<br>Predeterminado: <b>5000</b></html>",
                Etiqueta.Tipo.TEXTO, 13, new Color(0xE2, 0xD8, 0xE8)),
        new Etiqueta("<html>El anfitrión verifica<br>espacio y disponibilidad.</html>",
                Etiqueta.Tipo.TEXTO, 13, new Color(0xE2, 0xD8, 0xE8))
    };
    private final Etiqueta notaDisponibilidad = new Etiqueta(
            "Hasta 4 jugadores  ·  Necesitas la IP y el puerto del anfitrión",
            Etiqueta.Tipo.TEXTO, 12, new Color(0xB9, 0xA9, 0xC2));
    private final Etiqueta estadoConexion = new Etiqueta(
            "LISTO PARA CONECTAR", Etiqueta.Tipo.NEGRITA, 12, Estilo.TEXTO_GRIS);
    private boolean mostrandoSalas;
    private ControladorUnirsePartida controlador;
    private ModeloUnirsePartida modelo;

    public PantallaUnirsePartida() {
        agregar(new TituloDorado("Unirse a partida", 66), 300, 35, 600, 88);
        agregar(new Etiqueta("CONECTA CON TU ANFITRIÓN",
                Etiqueta.Tipo.NEGRITA, 12, Estilo.ROSA), 300, 119, 600, 24);
        agregar(subtituloSala, 300, 144, 600, 25);

        agregar(tituloRapido, 240, 198, 720, 42);
        agregar(descripcionRapida, 240, 243, 720, 28);
        for (int i = 0; i < 3; i++) {
            int x = 230 + i * 252;
            agregar(titulosPasos[i], x, 322, 236, 30);
            agregar(detallesPasos[i], x, 356, 236, 56);
        }

        agregar(estadoConexion, 422, 464, 356, 28);
        agregar(notaDisponibilidad, 230, 492, 740, 24);
        agregar(atras, 390, 566, 170, 52);
        agregar(conectarPorIp, 580, 566, 230, 52);
        conectarPorIp.setBrillo(Estilo.VERDE_LISTO);
        conectarPorIp.addActionListener(e -> solicitarDatosConexion());
    }

    @Override
    protected void pintarFondo(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x36, 0x0B, 0x48),
                1200, 675, Estilo.FONDO));
        g.fillRect(0, 0, 1200, 675);

        g.setColor(new Color(0xE5, 0xB5, 0x60, 28));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(-185, 322, 430, 430);
        g.drawOval(-145, 362, 350, 350);
        g.drawOval(1010, -170, 390, 390);
        g.drawOval(1050, -130, 310, 310);

        for (int i = 0; i < 10; i++) {
            int x = 56 + i * 31;
            int y = 116 + (i % 3) * 21;
            g.setColor(new Color(0xFF, 0xE0, 0x7A, 42));
            g.fillOval(x, y, i % 3 == 0 ? 4 : 2, i % 3 == 0 ? 4 : 2);
        }

        if (mostrandoSalas) {
            g.setColor(new Color(0x0D, 0x05, 0x19, 170));
            g.fill(new RoundRectangle2D.Double(310, 166, 580, 426, 28, 28));
            g.setColor(new Color(0xDE, 0xA5, 0x53, 90));
            g.setStroke(new BasicStroke(1.3f));
            g.draw(new RoundRectangle2D.Double(310.5, 166.5, 579, 425, 28, 28));
            return;
        }

        g.setColor(new Color(0x0D, 0x05, 0x19, 170));
        g.fill(new RoundRectangle2D.Double(190, 178, 820, 365, 34, 34));
        g.setColor(new Color(0xDE, 0xA5, 0x53, 105));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new RoundRectangle2D.Double(190, 178, 820, 365, 34, 34));

        Color paso = new Color(0xFF, 0xFF, 0xFF, 14);
        for (int x : new int[]{230, 482, 734}) {
            g.setColor(paso);
            g.fill(new RoundRectangle2D.Double(x, 309, 236, 120, 20, 20));
            g.setColor(new Color(0xDE, 0xA5, 0x53, 52));
            g.draw(new RoundRectangle2D.Double(x, 309, 236, 120, 20, 20));
        }

        g.setColor(new Color(0xFF, 0xFF, 0xFF, 12));
        g.fill(new RoundRectangle2D.Double(422, 455, 356, 42, 21, 21));
        g.setColor(new Color(0xDE, 0xA5, 0x53, 65));
        g.draw(new RoundRectangle2D.Double(422, 455, 356, 42, 21, 21));
    }

    /**
     * Agrega la tarjeta de una partida (máximo 3) y la regresa para conectar su botón.
     * Regresa null si ya no caben más.
     */
    public TarjetaPartida agregarPartida(String nombreAnfitrion, int jugadoresUnidos, int maxJugadores,
            int numFichas, int numeroSalida, int casillasSeguras) {
        if (tarjetas.size() >= MAX_TARJETAS) {
            return null;
        }
        if (!mostrandoSalas) {
            mostrandoSalas = true;
            actualizarModoLista(true);
        }
        TarjetaPartida t = new TarjetaPartida();
        t.setDatos(nombreAnfitrion, jugadoresUnidos, maxJugadores, numFichas, numeroSalida, casillasSeguras);
        agregar(t, 340, 166 + tarjetas.size() * 140, 519, 130);
        tarjetas.add(t);
        revalidate();
        repaint();
        return t;
    }

    public void limpiarPartidas() {
        for (TarjetaPartida t : tarjetas) {
            remove(t);
        }
        tarjetas.clear();
        mostrandoSalas = false;
        actualizarModoLista(false);
        revalidate();
        repaint();
    }

    private void actualizarModoLista(boolean listaVisible) {
        subtituloSala.setVisible(!listaVisible);
        tituloRapido.setVisible(!listaVisible);
        descripcionRapida.setVisible(!listaVisible);
        notaDisponibilidad.setVisible(!listaVisible);
        for (int i = 0; i < 3; i++) {
            titulosPasos[i].setVisible(!listaVisible);
            detallesPasos[i].setVisible(!listaVisible);
        }
        if (listaVisible) {
            mover(estadoConexion, 422, 145, 356, 20);
            mover(atras, 390, 603, 170, 52);
            mover(conectarPorIp, 580, 603, 230, 52);
        } else {
            mover(estadoConexion, 422, 464, 356, 28);
            mover(atras, 390, 566, 170, 52);
            mover(conectarPorIp, 580, 566, 230, 52);
        }
    }

    public List<TarjetaPartida> getTarjetas() { return tarjetas; }
    public JButton getBotonAtras() { return atras; }
    public JButton getBotonConectarPorIp() { return conectarPorIp; }

    public void configurar(ModeloUnirsePartida modelo, ControladorUnirsePartida controlador) {
        this.modelo = modelo;
        this.controlador = controlador;
    }

    public void solicitarDatosConexion() {
        if (controlador == null || modelo == null) {
            mostrarError("La pantalla de unión no está configurada.");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, "Conectar a una partida", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        PanelFormularioConexion contenido = new PanelFormularioConexion();
        contenido.setLayout(new java.awt.BorderLayout(0, 18));
        contenido.setBorder(new EmptyBorder(28, 32, 26, 32));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        JLabel titulo = textoDialogo("Conecta con el anfitrión", Estilo.fuenteNegrita(23), Color.WHITE);
        JLabel descripcion = textoDialogo(
                "Ingresa los datos que te compartieron para encontrar la sala.",
                Estilo.fuenteTexto(13), new Color(0xD5, 0xC8, 0xDE));
        titulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        descripcion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(7));
        encabezado.add(descripcion);

        JTextField campoIp = campoTexto("localhost");
        JTextField campoPuerto = campoTexto("5000");
        JPanel campos = new JPanel();
        campos.setOpaque(false);
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        campos.add(crearCampo("IP O NOMBRE DEL EQUIPO", campoIp));
        campos.add(Box.createVerticalStrut(16));
        campos.add(crearCampo("PUERTO DE LA PARTIDA", campoPuerto));

        JLabel error = textoDialogo("Conexión TCP directa · Sala de hasta 4 jugadores",
                Estilo.fuenteTexto(12), new Color(0xC9, 0xB8, 0xD1));

        Boton cancelar = new Boton("Cancelar", new Color(0x55, 0x3B, 0x61),
                Color.WHITE, 11, 13, false);
        Boton conectar = new Boton("Conectar", Estilo.VERDE,
                new Color(0x08, 0x1B, 0x10), 11, 13, true);
        cancelar.setPreferredSize(new java.awt.Dimension(124, 42));
        conectar.setPreferredSize(new java.awt.Dimension(138, 42));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        acciones.setOpaque(false);
        acciones.add(cancelar);
        acciones.add(conectar);

        JPanel inferior = new JPanel();
        inferior.setOpaque(false);
        inferior.setLayout(new BoxLayout(inferior, BoxLayout.Y_AXIS));
        inferior.add(error);
        inferior.add(Box.createVerticalStrut(16));
        inferior.add(acciones);

        contenido.add(encabezado, java.awt.BorderLayout.NORTH);
        contenido.add(campos, java.awt.BorderLayout.CENTER);
        contenido.add(inferior, java.awt.BorderLayout.SOUTH);
        dialogo.setContentPane(contenido);
        dialogo.setSize(560, 390);
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.getRootPane().setDefaultButton(conectar);

        cancelar.addActionListener(e -> dialogo.dispose());
        conectar.addActionListener(e -> {
            String ip = campoIp.getText().trim();
            if (ip.isEmpty()) {
                error.setText("Escribe la IP o el nombre del anfitrión.");
                error.setForeground(new Color(0xFF, 0xA0, 0x9A));
                campoIp.requestFocusInWindow();
                return;
            }
            int puerto;
            try {
                puerto = Integer.parseInt(campoPuerto.getText().trim());
                if (puerto < 1 || puerto > 65535) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                error.setText("El puerto debe ser un número entre 1 y 65535.");
                error.setForeground(new Color(0xFF, 0xA0, 0x9A));
                campoPuerto.requestFocusInWindow();
                return;
            }
            dialogo.dispose();
            controlador.unirsePartida(ip, puerto);
        });

        dialogo.setVisible(true);
    }

    public void mostrarConectando() {
        actualizarEstado("CONECTANDO CON EL ANFITRIÓN...", Estilo.DORADO_CLARO);
    }

    public void actualizarEstadoConexion(boolean conectado) {
        actualizarEstado(conectado ? "CONECTADO AL ANFITRIÓN" : "LISTO PARA CONECTAR",
                conectado ? Estilo.VERDE_LISTO : Estilo.TEXTO_GRIS);
    }

    private void actualizarEstado(String texto, Color color) {
        Runnable actualizar = () -> {
            estadoConexion.setText(texto);
            estadoConexion.setForeground(color);
        };
        if (SwingUtilities.isEventDispatchThread()) {
            actualizar.run();
        } else {
            SwingUtilities.invokeLater(actualizar);
        }
    }

    private static JPanel crearCampo(String titulo, JTextField campo) {
        JPanel contenedor = new JPanel(new java.awt.BorderLayout(0, 8));
        contenedor.setOpaque(false);
        JLabel etiqueta = textoDialogo(titulo, Estilo.fuenteNegrita(11), Estilo.DORADO_CLARO);
        contenedor.add(etiqueta, java.awt.BorderLayout.NORTH);
        contenedor.add(campo, java.awt.BorderLayout.CENTER);
        return contenedor;
    }

    private static JTextField campoTexto(String valorInicial) {
        JTextField campo = new JTextField(valorInicial);
        campo.setFont(Estilo.fuenteTexto(16));
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(Estilo.DORADO_CLARO);
        campo.setSelectionColor(new Color(0x7D, 0x3C, 0xB2));
        campo.setBackground(new Color(0x28, 0x18, 0x35));
        campo.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0x7A, 0x5B, 0x86), 1, true),
                new EmptyBorder(9, 12, 9, 12)));
        campo.setPreferredSize(new java.awt.Dimension(470, 43));
        return campo;
    }

    private static JLabel textoDialogo(String texto, java.awt.Font fuente, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    private static final class PanelFormularioConexion extends JPanel {

        private static final long serialVersionUID = 1L;

        private PanelFormularioConexion() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(java.awt.Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            Estilo.suavizar(g);
            g.setPaint(new GradientPaint(0, 0, new Color(0x32, 0x16, 0x43),
                    getWidth(), getHeight(), new Color(0x18, 0x0B, 0x27)));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(0xDE, 0xA5, 0x53, 46));
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);
            g.setColor(new Color(0xFF, 0xE0, 0x7A, 22));
            for (int i = 0; i < 6; i++) {
                g.fillOval(getWidth() - 48 - i * 14, 20 + (i % 2) * 13, 3, 3);
            }
            g.dispose();
        }
    }

    public void mostrarResultado(String resultado) {
        Runnable mostrar = () -> JOptionPane.showMessageDialog(
                this, resultado, "Unirse a partida", JOptionPane.INFORMATION_MESSAGE);
        if (javax.swing.SwingUtilities.isEventDispatchThread()) {
            mostrar.run();
        } else {
            javax.swing.SwingUtilities.invokeLater(mostrar);
        }
    }

    public void mostrarError(String mensaje) {
        Runnable mostrar = () -> JOptionPane.showMessageDialog(
                this, mensaje, "No se pudo unir", JOptionPane.ERROR_MESSAGE);
        if (javax.swing.SwingUtilities.isEventDispatchThread()) {
            mostrar.run();
        } else {
            javax.swing.SwingUtilities.invokeLater(mostrar);
        }
    }

    public void mostrarSelectorAvatarOcupado(String idAvatarActual, Consumer<String> reintentar) {
        Runnable mostrar = () -> {
            List<String> avatares = new ArrayList<>();
            for (int i = 1; i <= 12; i++) {
                avatares.add("avatar" + i);
            }
            JComboBox<String> selector = new JComboBox<>(avatares.toArray(new String[0]));
            selector.setSelectedItem("avatar1".equals(idAvatarActual) ? "avatar2" : "avatar1");

            JPanel contenido = new JPanel();
            contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
            contenido.add(new JLabel("Ese avatar ya está ocupado en esta partida."));
            contenido.add(Box.createVerticalStrut(10));
            contenido.add(new JLabel("Selecciona otro avatar para volver a intentar:"));
            contenido.add(Box.createVerticalStrut(6));
            contenido.add(selector);

            int resultado = JOptionPane.showConfirmDialog(this, contenido,
                    "Avatar ocupado", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
            if (resultado == JOptionPane.OK_OPTION) {
                reintentar.accept((String) selector.getSelectedItem());
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            mostrar.run();
        } else {
            SwingUtilities.invokeLater(mostrar);
        }
    }
}
