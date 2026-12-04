package Presentacion;

import Aplicacion.TipoAccion;
import Presentacion.componentes.Boton;
import Presentacion.componentes.Etiqueta;
import Presentacion.componentes.Icono;
import Presentacion.componentes.Notificacion;
import Presentacion.componentes.PanelDiseno;
import Presentacion.componentes.TituloDorado;
import Presentacion.estilo.Estilo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Lobby donde se espera el inicio de la partida (storyboard: "Lobby donde se espera el inicio de la partida").
 *
 * CU Iniciar partida: es la «view» del MVC mientras la partida está en
 * ESPERANDO_JUGADORES. Observa al ModeloPresentacion y, cuando éste cambia,
 * pide los DatosVista y redibuja:
 * - los lugares con los inscritos (en orden de entrada) y "LISTO" en quienes ya confirmaron;
 * - INICIAR PARTIDA habilitado solo si se puede pedir el inicio;
 * - el aviso de abajo a la izquierda "X quiere iniciar la partida" con el botón
 *   "Confirmar" (no hay botón de rechazar: la solicitud solo espera);
 * - el mensaje de abajo con quién falta por confirmar.
 * Lo que hace el jugador se lo pasa al ControladorJuego; nunca al Dominio.
 *
 * @author Equipo 4
 */
public class PantallaLobby extends PanelDiseno implements ObservadorModelo {

    private static final long serialVersionUID = 1L;

    private static final int[][] LUGARES = {{190, 220}, {614, 220}, {190, 366}, {614, 366}};
    private static final String MENSAJE_MINIMO = "Mínimo 2 jugadores para iniciar la partida";
    private static final int DURACION_AVISO_MS = 3000;

    private final ControladorJuego controlador;   // null en la vista previa sin lógica
    private final ModeloPresentacion modelo;      // null en la vista previa sin lógica

    private final Boton volver = new Boton("← Volver", Estilo.TAN, Color.WHITE, 5, 10.5f, false);
    private final TarjetaJugadorLobby[] lugares = new TarjetaJugadorLobby[4];
    private final Etiqueta jugadores = new Etiqueta("Jugadores 1 / 4",
            Etiqueta.Tipo.NEGRITA, 15, Color.WHITE, SwingConstants.CENTER);
    private final Notificacion notificacion = new Notificacion();
    private Timer temporizadorAviso;
    private final Etiqueta mensajeInferior = new Etiqueta(MENSAJE_MINIMO,
            Etiqueta.Tipo.TEXTO, 12, new Color(0xD5, 0xC8, 0xDE));
    private final Boton iniciarPartida = new Boton("INICIAR PARTIDA", Estilo.VERDE, Color.BLACK, 8, 11, true);

    /**
     * Lo que hace el botón verde del aviso. El aviso es compartido: el CU
     * Unirse a partida puede usarlo para "X quiere unirse" con otra acción.
     */
    private Runnable accionNotificacion = () -> { };
    private final Timer quitarAviso = new Timer(DURACION_AVISO_MS, e -> redibujar());

    /** Solo para la vista previa de pantallas (sin lógica). */
    public PantallaLobby() {
        this(null, null);
    }

    public PantallaLobby(ControladorJuego controlador, ModeloPresentacion modelo) {
        this.controlador = controlador;
        this.modelo = modelo;
        inicializarComponentes();
        if (modelo != null) {
            iniciarPartida.addActionListener(e -> solicitarInicio());
            notificacion.getBotonAceptar().addActionListener(e -> accionNotificacion.run());
            quitarAviso.setRepeats(false);
            redibujar();
        }
    }

    private void inicializarComponentes() {
        agregar(volver, 58, 31, 72, 24);
        agregar(new TituloDorado("Sala de espera", 72), 330, 15, 540, 125);
        agregar(new Icono(Icono.Tipo.USUARIOS, Estilo.DORADO_CLARO), 478, 180, 18, 18);
        agregar(jugadores, 501, 178, 200, 22);
        for (int i = 0; i < 4; i++) {
            lugares[i] = agregar(new TarjetaJugadorLobby(), LUGARES[i][0], LUGARES[i][1], 396, 130);
        }
        agregar(notificacion, 32, 545, 223, 86);
        notificacion.setVisible(false);
        agregar(mensajeInferior, 300, 555, 600, 22);
        iniciarPartida.setBrillo(Estilo.VERDE);
        agregar(iniciarPartida, 520, 590, 160, 38);
    }

    @Override
    protected void pintarFondo(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x37, 0x0D, 0x48),
                1200, 675, Estilo.FONDO));
        g.fillRect(0, 0, 1200, 675);

        g.setColor(new Color(0xFF, 0xE0, 0x7A, 22));
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(-180, -150, 400, 400);
        g.drawOval(-135, -105, 310, 310);
        g.drawOval(1010, 420, 390, 390);
        g.drawOval(1050, 460, 310, 310);
        for (int i = 0; i < 18; i++) {
            double x = 85 + (i * 97) % 1030;
            double y = 76 + (i * 53) % 545;
            g.setColor(new Color(0xFF, 0xE0, 0x7A, 30));
            g.fill(new Ellipse2D.Double(x, y, 2.5, 2.5));
        }

        g.setColor(new Color(0x0D, 0x05, 0x19, 170));
        g.fill(new RoundRectangle2D.Double(152, 145, 896, 378, 34, 34));
        g.setColor(new Color(0xDE, 0xA5, 0x53, 95));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new RoundRectangle2D.Double(152.5, 145.5, 895, 377, 34, 34));

        g.setColor(new Color(0x0D, 0x05, 0x19, 150));
        g.fill(new RoundRectangle2D.Double(280, 540, 640, 92, 26, 26));
        g.setColor(new Color(0xDE, 0xA5, 0x53, 72));
        g.draw(new RoundRectangle2D.Double(280.5, 540.5, 639, 91, 26, 26));
    }

    // ==========================================
    // INTERACCIÓN DEL USUARIO (SD-01 paso 1 y SD-03 paso 1)
    // ==========================================

    /** Botón INICIAR PARTIDA. */
    public void solicitarInicio() {
        controlador.solicitarAccion(TipoAccion.SOLICITAR_INICIO, null);
    }

    /** Botón "Confirmar" del aviso. */
    public void confirmarInicio() {
        controlador.solicitarAccion(TipoAccion.CONFIRMAR_INICIO, null);
    }

    // ==========================================
    // OBSERVER
    // ==========================================

    @Override
    public void notificarCambio() {
        enHiloSwing(this::redibujar);
    }

    /** Rechazo del Host o validación local: se muestra abajo unos segundos. */
    @Override
    public void notificarAviso() {
        enHiloSwing(() -> {
            redibujar();
            String aviso = modelo.obtenerDatosVista().getAviso();
            if (aviso != null) {
                mensajeInferior.setForeground(Estilo.ROSA);
                mensajeInferior.setText(aviso);
                quitarAviso.restart();
            }
        });
    }

    private void enHiloSwing(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
        } else {
            SwingUtilities.invokeLater(r); // los estados llegan del hilo de red
        }
    }

    private void redibujar() {
        if (modelo == null) {
            return;
        }
        DatosVista datos = modelo.obtenerDatosVista();
        mostrarJugadores(datos);
        mostrarSolicitudInicio(datos);
        iniciarPartida.setEnabled(datos.isPuedeSolicitarInicio());
        repaint();
    }

    // ==========================================
    // DIBUJO
    // ==========================================

    /** Inscritos en orden de entrada (Host = JUGADOR 1); "LISTO" = ya confirmó. */
    private void mostrarJugadores(DatosVista datos) {
        List<String> inscritos = datos.getJugadoresInscritos();
        for (int i = 0; i < lugares.length; i++) {
            if (i < inscritos.size()) {
                String id = inscritos.get(i);
                lugares[i].setJugador(i + 1, nombre(datos, id),
                        datos.getAvataresJugadores().getOrDefault(id, 0), datos.haConfirmado(id));
            } else {
                lugares[i].setEsperando();
            }
        }
    }

    /** Aviso de abajo a la izquierda y mensaje inferior. */
    private void mostrarSolicitudInicio(DatosVista datos) {
        if (datos.isDebeConfirmarInicio()) {
            String solicitante = datos.getSolicitanteInicio();
            notificacion.mostrar(datos.getAvataresJugadores().getOrDefault(solicitante, 0),
                    nombre(datos, solicitante) + " quiere iniciar la partida", "Confirmar", null);
            accionNotificacion = this::confirmarInicio;
        } else {
            notificacion.setVisible(false);
            accionNotificacion = () -> { };
        }
        quitarAviso.stop();
        mensajeInferior.setForeground(Estilo.TEXTO_GRIS);
        mensajeInferior.setText(textoInferior(datos));
    }

    private String textoInferior(DatosVista datos) {
        if (!datos.isHayEstado()) {
            return "Conectando con el Host...";
        }
        if (!datos.isEsperandoJugadores()) {
            return datos.isEnCurso() ? "¡La partida inició!" : MENSAJE_MINIMO;
        }
        if (datos.getJugadoresInscritos().size() < 2) {
            return MENSAJE_MINIMO;
        }
        if (!datos.haySolicitudInicio()) {
            return "Cualquier jugador puede pedir iniciar la partida";
        }
        List<String> pendientes = new ArrayList<>();
        for (String id : datos.getPendientesDeConfirmar()) {
            pendientes.add(id.equals(datos.getMiIdJugador()) ? "ti" : nombre(datos, id));
        }
        return "Esperando confirmación de: " + String.join(", ", pendientes);
    }

    private static String nombre(DatosVista datos, String id) {
        return datos.getNombresJugadores().getOrDefault(id, id);
    }

    // ==========================================
    // ACCESO A COMPONENTES (vista previa y otros CU)
    // ==========================================

    /** Lugar 0..3 del lobby (para setJugador / setEsperando). */
    public TarjetaJugadorLobby getLugar(int i) { return lugares[i]; }

    public void setCantidadJugadores(int actual, int maximo) {
        jugadores.setText("Jugadores " + actual + " / " + maximo);
    }

    public void mostrarAviso(String texto) {
        notificacion.mostrarAviso(texto);
        if (temporizadorAviso != null) {
            temporizadorAviso.stop();
        }
        temporizadorAviso = new Timer(5000, e -> {
            notificacion.setVisible(false);
            temporizadorAviso = null;
        });
        temporizadorAviso.setRepeats(false);
        temporizadorAviso.start();
    }

    /** Aviso de abajo a la izquierda (oculto al inicio). */
    public Notificacion getNotificacion() { return notificacion; }

    public void setMensajeInferior(String texto) { mensajeInferior.setText(texto); }

    public JButton getBotonVolver() { return volver; }
    public JButton getBotonIniciarPartida() { return iniciarPartida; }
}
