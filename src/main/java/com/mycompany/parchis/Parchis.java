package com.mycompany.parchis;

import Aplicacion.GestorJuego;
import Aplicacion.ControlUnirsePartida;
import Dominio.ColorJugador;
import Dominio.FachadaPartida;
import Dominio.Juego;
import Dominio.Jugador;
import Infraestructura.GestorRed;
import Presentacion.ControladorJuego;
import Presentacion.ControladorSala;
import Presentacion.ControladorUnirsePartida;
import Presentacion.ModeloPresentacion;
import Presentacion.ModeloUnirsePartida;
import Presentacion.PantallaInicio;
import Presentacion.PantallaLobby;
import Presentacion.PantallaPartida;
import Presentacion.PantallaUnirsePartida;
import Presentacion.VentanaParchis;
import java.util.UUID;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.SwingUtilities;

/**
 * Ensamblador de un peer (Parchis.jar). Todos los peers ejecutan este mismo
 * programa; el que arranca como "host" mantiene el estado oficial.
 *
 * Uso:
 *   (sin argumentos)            menú principal
 *   demo  [jugadores] [puerto]  igual, eligiendo 2, 3 o 4 jugadores
 *   host  [jugadores] [puerto]  este equipo es el Host y juega como J1
 *   cliente <idJugador> [ipHost] [puerto]   p. ej.: cliente J2 192.168.1.10 5000
 *
 * @author Jesús
 */
public class Parchis {

    private static final int PUERTO_POR_DEFECTO = 5000;
    private static final String ID_PARTIDA = "PARTIDA_PARCHIS_01";

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0].toLowerCase() : "menu";
        SwingUtilities.invokeLater(() -> {
            try {
                switch (modo) {
                    case "host": {
                        int jugadores = entero(args, 1, 4);
                        int puerto = entero(args, 2, PUERTO_POR_DEFECTO);
                        crearHost(jugadores, puerto).setVisible(true);
                        break;
                    }
                    case "cliente": {
                        String id = args.length > 1 ? args[1] : "J2";
                        String ip = args.length > 2 ? args[2] : "localhost";
                        int puerto = entero(args, 3, PUERTO_POR_DEFECTO);
                        crearCliente(id, ip, puerto).setVisible(true);
                        break;
                    }
                    case "demo": {
                        int jugadores = entero(args, 1, 4);
                        int puerto = entero(args, 2, PUERTO_POR_DEFECTO);
                        demoLocal(jugadores, puerto);
                        break;
                    }
                    default:
                        crearMenu().setVisible(true);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "No se pudo iniciar: " + e.getMessage(),
                        "Parchís", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    /** Peer Host: crea una sala y espera a que se unan los demás jugadores. */
    public static VentanaParchis crearHost(int numJugadores, int puerto) throws Exception {
        Juego juego = new Juego(ID_PARTIDA, numJugadores);
        if (!juego.agregarJugador(new Jugador("J1", "Anfitrión", "avatar1", ColorJugador.ROJO))) {
            throw new IllegalStateException("No se pudo registrar al anfitrión");
        }
        FachadaPartida fachada = new FachadaPartida(juego);
        GestorJuego gestorJuego = new GestorJuego("J1", crearRed(), fachada);
        new ControlUnirsePartida(gestorJuego.getGestorRed(), fachada, ID_PARTIDA,
                "J1", null, gestorJuego, gestorJuego::publicarEstadoOficial);
        VentanaParchis ventana = armarPresentacion(gestorJuego, "J1 (Host)", true);
        gestorJuego.iniciarComoHost(puerto);
        return ventana;
    }

    /** Peer cliente: se registra con el Host y espera en el lobby hasta que inicie. */
    public static VentanaParchis crearCliente(String idJugador, String ipHost, int puerto) throws Exception {
        GestorRed red = crearRed();
        GestorJuego gestorJuego = new GestorJuego(idJugador, red, null);
        ControlUnirsePartida controlUnion = new ControlUnirsePartida(
                red, null, ID_PARTIDA, idJugador, null, gestorJuego, null);
        VentanaParchis ventana = armarPresentacion(gestorJuego, idJugador, false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controlUnion.unirsePartida(ipHost, puerto);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (java.util.concurrent.ExecutionException e) {
                    gestorJuego.cerrar();
                    JOptionPane.showMessageDialog(ventana,
                            "No se pudo unir a la partida: " + e.getCause().getMessage(),
                            "Parchís", JOptionPane.ERROR_MESSAGE);
                    ventana.dispose();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    gestorJuego.cerrar();
                    ventana.dispose();
                }
            }
        }.execute();
        return ventana;
    }

    private static GestorRed crearRed() {
        return new GestorRed();
    }

    /** Capa de Presentación (MVC): modelo, controlador y vista observando al modelo. */
    private static VentanaParchis armarPresentacion(GestorJuego gestorJuego, String titulo, boolean esHost) {
        VentanaParchis ventana = new VentanaParchis("Parchís - " + titulo);
        PresentacionPartida presentacion = crearPresentacionPartida(gestorJuego);
        mostrarSala(ventana, gestorJuego, presentacion, esHost);
        return ventana;
    }

    private static PresentacionPartida crearPresentacionPartida(GestorJuego gestorJuego) {
        ModeloPresentacion modelo = new ModeloPresentacion(gestorJuego.getIdJugadorLocal());
        ControladorJuego controlador = new ControladorJuego(modelo, gestorJuego);
        PantallaPartida vista = new PantallaPartida(controlador, modelo);
        modelo.agregarObservador(vista);
        return new PresentacionPartida(modelo, vista);
    }

    private static void mostrarSala(VentanaParchis ventana, GestorJuego gestorJuego,
            PresentacionPartida presentacion, boolean esHost) {
        PantallaLobby lobby = new PantallaLobby();
        ControladorSala sala = new ControladorSala(ventana, lobby, presentacion.pantalla,
                presentacion.modelo, esHost,
                () -> {
                    if (!gestorJuego.iniciarPartida()) {
                        lobby.setMensajeInferior("Se requieren 2 jugadores para iniciar");
                    }
                },
                () -> {
                    gestorJuego.cerrar();
                    ventana.setTitle("Parchís");
                    ventana.mostrar(crearPantallaInicio(ventana));
                });
        presentacion.modelo.agregarObservador(sala);
        sala.mostrarEstadoActual();
    }

    private static final class PresentacionPartida {

        private final ModeloPresentacion modelo;
        private final PantallaPartida pantalla;

        private PresentacionPartida(ModeloPresentacion modelo, PantallaPartida pantalla) {
            this.modelo = modelo;
            this.pantalla = pantalla;
        }
    }

    /** Abre varios clientes TCP locales para probar una partida completa en un solo equipo. */
    private static void demoLocal(int numJugadores, int puerto) throws Exception {
        // Ventanas más chicas para que quepan varias en la pantalla (todo se escala)
        VentanaParchis host = crearHost(numJugadores, puerto);
        host.setBounds(10, 10, 680, 410);
        host.setVisible(true);
        for (int i = 2; i <= numJugadores; i++) {
            VentanaParchis cliente = crearCliente("J" + i, "localhost", puerto);
            cliente.setBounds(10 + ((i - 1) % 2) * 690, 10 + ((i - 1) / 2) * 420, 680, 410);
            cliente.setVisible(true);
        }
    }

    private static VentanaParchis crearMenu() {
        VentanaParchis ventana = new VentanaParchis("Parchís");
        ventana.mostrar(crearPantallaInicio(ventana));
        return ventana;
    }

    private static PantallaInicio crearPantallaInicio(VentanaParchis ventana) {
        PantallaInicio inicio = new PantallaInicio();
        inicio.getBotonUnirsePartida().addActionListener(e -> mostrarPantallaUnion(ventana, inicio));
        inicio.getBotonCrearPartida().addActionListener(e -> {
            try {
                VentanaParchis host = crearHost(4, PUERTO_POR_DEFECTO);
                host.setVisible(true);
                ventana.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ventana,
                        "No se pudo crear la partida: " + ex.getMessage(),
                        "Parchís", JOptionPane.ERROR_MESSAGE);
            }
        });
        return inicio;
    }

    private static void mostrarPantallaUnion(VentanaParchis ventana, PantallaInicio inicio) {
        PantallaUnirsePartida pantalla = new PantallaUnirsePartida();
        ModeloUnirsePartida modelo = new ModeloUnirsePartida();
        String idJugador = "J-" + UUID.randomUUID();
        GestorRed red = crearRed();
        GestorJuego gestorJuego = new GestorJuego(idJugador, red, null);
        PresentacionPartida presentacion = crearPresentacionPartida(gestorJuego);
        Runnable mostrarEspera = () -> {
            ventana.setTitle("Parchís - " + idJugador);
            mostrarSala(ventana, gestorJuego, presentacion, false);
        };
        ControladorUnirsePartida controlador = new ControladorUnirsePartida(
                modelo, pantalla, mostrarEspera);
        ControlUnirsePartida controlAplicacion = new ControlUnirsePartida(
                red, null, ID_PARTIDA, idJugador, controlador, gestorJuego, null);
        controlador.setControlAplicacion(controlAplicacion);
        pantalla.configurar(modelo, controlador);
        pantalla.getBotonAtras().addActionListener(e -> ventana.mostrar(inicio));
        ventana.mostrar(pantalla);
    }

    private static int entero(String[] args, int i, int porDefecto) {
        try {
            return args.length > i ? Integer.parseInt(args[i]) : porDefecto;
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
