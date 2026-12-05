package com.mycompany.parchis;

import Aplicacion.GestorJuego;
import Aplicacion.GestorPersonalizacion;
import Aplicacion.IConsultaPerfilJugador;
import Aplicacion.MapeadorPerfil;
import Aplicacion.dto.PerfilDTO;
import Aplicacion.ControlUnirsePartida;
import Dominio.ColorJugador;
import Dominio.FachadaPartida;
import Dominio.Juego;
import Dominio.Jugador;
import Infraestructura.GestorRed;
import Presentacion.ControladorJuego;
import Presentacion.ControladorUnirsePartida;
import Presentacion.ModeloPresentacion;
import Presentacion.ModeloUnirsePartida;
import Presentacion.NavegadorPantallas;
import Presentacion.PantallaLobby;
import Presentacion.PantallaPartida;
import Presentacion.PantallaUnirsePartida;
import Presentacion.PantallaPersonalizarAvatar;
import Presentacion.PantallaPersonalizarColor;
import Presentacion.PantallaPersonalizarNombre;
import Presentacion.PantallaResultados;
import Presentacion.VentanaParchis;
import Presentacion.personalizacion.ControladorPersonalizacion;
import Presentacion.personalizacion.ModeloPresentacionPersonalizacion;
import Presentacion.personalizacion.VistaPersonalizacion;
import com.parchis.aplicacion.ExcepcionRed;
import com.parchis.aplicacion.IController;
import com.parchis.dominio.ConfiguracionPartida;
import com.parchis.presentacion.ControladorConfiguracion;
import com.parchis.presentacion.PantallaConfiguracion;
import com.parchis.presentacion.PantallaInicioPanel;
import java.util.UUID;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.SwingUtilities;
import Aplicacion.dto.ColorDTO;
import Presentacion.EsquemaColores;
import java.util.HashMap;
import java.util.Map;

/**
 * Ensamblador de un peer (Parchis.jar). Todos los peers ejecutan este mismo
 * programa; el que arranca como "host" mantiene el estado oficial.
 *
 * Uso:
 *   (sin argumentos)            menú principal
 *   demo  [jugadores] [puerto]  igual, eligiendo 2, 3 o 4 jugadores
 *                               (con 4 la partida inicia sola: CU Iniciar partida)
 *   host  [jugadores] [puerto]  este equipo es el Host y juega como J1
 *   cliente <idJugador> [ipHost] [puerto]   p. ej.: cliente J2 192.168.1.10 5000
 *
 * @author Jesús
 */
public class Parchis {

    private static final int PUERTO_POR_DEFECTO = 5000;
    private static final String ID_PARTIDA = "PARTIDA_PARCHIS_01";

    /**
     * Personalizar Jugador. Vive toda la sesión para que el perfil
     * guardado desde el menú siga disponible al crear la sala. Usa una
     * FachadaPartida previa a la partida (sin Juego ni Dado).
     */
    private static final GestorPersonalizacion GESTOR_PERSONALIZACION =
            new GestorPersonalizacion(new FachadaPartida(), new MapeadorPerfil());
    private static final IConsultaPerfilJugador CONSULTA_PERFIL = GESTOR_PERSONALIZACION;

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0].toLowerCase() : "menu";
        SwingUtilities.invokeLater(() -> {
            try {
                switch (modo) {
                    case "host": {
                        int jugadores = entero(args, 1, 3);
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
                        int jugadores = entero(args, 1, 3);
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
        return crearHost(numJugadores, puerto, new ConfiguracionPartida());
    }

    /** Peer Host con configuración personalizada (CU-01). */
    public static VentanaParchis crearHost(int numJugadores, int puerto, ConfiguracionPartida config) throws Exception {
        Juego juego = new Juego(ID_PARTIDA, numJugadores,
                config.getNumFichasPorJugador(), config.getNumCasillasSegurasPorAla());
        juego.setNumeroSalida(config.getNumDadoSalida());
        // Nombre y avatar del perfil guardado en Personalizar Jugador (si existe)
        PerfilDTO perfil = CONSULTA_PERFIL.obtenerPerfilGuardado().orElse(null);
        String nombreHost = perfil != null ? perfil.getNombre() : "Anfitrión";
        String avatarHost = perfil != null ? perfil.getIdAvatar() : "avatar1";
        if (!juego.agregarJugador(new Jugador("J1", nombreHost, avatarHost,
                ColorJugador.ROJO, config.getNumFichasPorJugador()))) {
            throw new IllegalStateException("No se pudo registrar al anfitrión");
        }
        FachadaPartida fachada = new FachadaPartida(juego);
        GestorJuego gestorJuego = new GestorJuego("J1", crearRed(), fachada);
        new ControlUnirsePartida(gestorJuego.getGestorRed(), fachada, ID_PARTIDA,
                "J1", null, gestorJuego, gestorJuego::publicarEstadoOficial);
        VentanaParchis ventana = armarPresentacion(gestorJuego, "J1 (Host)");
        gestorJuego.iniciarComoHost(puerto);
        return ventana;
    }

    /** Peer cliente: se registra con el Host y espera en el lobby hasta que inicie. */
    public static VentanaParchis crearCliente(String idJugador, String ipHost, int puerto) throws Exception {
        GestorRed red = crearRed();
        GestorJuego gestorJuego = new GestorJuego(idJugador, red, null);
        PerfilDTO perfil = CONSULTA_PERFIL.obtenerPerfilGuardado().orElse(null);
        String nombreJugador = perfil != null ? perfil.getNombre() : "Jugador";
        String avatarJugador = perfil != null ? perfil.getIdAvatar() : "avatar1";
        ControlUnirsePartida controlUnion = new ControlUnirsePartida(
                red, null, ID_PARTIDA, idJugador, null, gestorJuego, null,
                nombreJugador, avatarJugador);
        VentanaParchis ventana = armarPresentacion(gestorJuego, idJugador);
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

    /** Capa de Presentación (MVC): el Lobby y el tablero observan el mismo modelo. */
    private static VentanaParchis armarPresentacion(GestorJuego gestorJuego, String titulo) {
        VentanaParchis ventana = new VentanaParchis("Parchís - " + titulo);
        PresentacionPartida presentacion = crearPresentacionPartida(gestorJuego, ventana);
        mostrarSala(ventana, gestorJuego, presentacion);
        return ventana;
    }

    private static PresentacionPartida crearPresentacionPartida(GestorJuego gestorJuego, VentanaParchis ventana) {
        ModeloPresentacion modelo = new ModeloPresentacion(gestorJuego.getIdJugadorLocal());
        ControladorJuego controlador = new ControladorJuego(modelo, gestorJuego);
        PantallaLobby lobby = new PantallaLobby(controlador, modelo);
        PantallaPartida partida = new PantallaPartida(controlador, modelo);
        partida.setEsquemaColores(esquemaColoresLocal()); 
        PantallaResultados resultados = new PantallaResultados();
        modelo.agregarObservador(lobby);
        modelo.agregarObservador(partida);
        NavegadorPantallas navegador = new NavegadorPantallas(ventana, lobby, partida, resultados);
        controlador.setNavegador(navegador);
        resultados.getBotonContinuar().addActionListener(e -> {
            gestorJuego.cerrar();
            ventana.setTitle("Parchís");
            ventana.mostrar(crearPantallaInicio(ventana));
        });
        return new PresentacionPartida(lobby, navegador, modelo);
    }

    private static void mostrarSala(VentanaParchis ventana, GestorJuego gestorJuego,
            PresentacionPartida presentacion) {
        if ("EN_CURSO".equals(presentacion.modelo.getEstadoJuego())) {
            presentacion.navegador.mostrarPartida();   // la partida pudo iniciar antes de abrir la sala
        } else {
            presentacion.navegador.mostrarLobby();
        }
        presentacion.lobby.getBotonVolver().addActionListener(e -> {
            gestorJuego.cerrar();
            ventana.setTitle("Parchís");
            ventana.mostrar(crearPantallaInicio(ventana));
        });
    }

    private static final class PresentacionPartida {

        private final PantallaLobby lobby;
        private final NavegadorPantallas navegador;
        private final ModeloPresentacion modelo;

        private PresentacionPartida(PantallaLobby lobby, NavegadorPantallas navegador,
                ModeloPresentacion modelo) {
            this.lobby = lobby;
            this.navegador = navegador;
            this.modelo = modelo;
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

    private static JComponent crearPantallaInicio(VentanaParchis ventana) {
        final JComponent[] refInicio = new JComponent[1];
        PantallaInicioPanel inicio = new PantallaInicioPanel(
                () -> mostrarPantallaConfiguracion(ventana, refInicio[0]),
                () -> mostrarPantallaUnion(ventana, refInicio[0]),
                () -> mostrarPersonalizacion(ventana, refInicio[0]));
        refInicio[0] = inicio;
        return inicio;
    }

    private static void mostrarPantallaConfiguracion(VentanaParchis ventana, JComponent inicio) {
        com.parchis.presentacion.ModeloPresentacion modeloCu01 = new com.parchis.presentacion.ModeloPresentacion();
        final VentanaParchis[] hostRef = new VentanaParchis[1];

        IController controllerCu01 = new IController() {
            @Override
            public ConfiguracionPartida configurarNuevaPartida(int fichas, int seguras, int dadoSalida, int puerto) {
                ConfiguracionPartida config = new ConfiguracionPartida(fichas, seguras, dadoSalida);
                try {
                    hostRef[0] = crearHost(4, puerto, config);
                    return config;
                } catch (Exception ex) {
                    throw new ExcepcionRed("No se pudo abrir el puerto TCP " + puerto
                            + " (" + ex.getMessage() + "). La creación de la partida fue revertida.");
                }
            }

            @Override
            public void cerrarSalaHost() {
                if (hostRef[0] != null) {
                    hostRef[0].dispose();
                    hostRef[0] = null;
                }
            }
        };

        ControladorConfiguracion controladorCu01 = new ControladorConfiguracion(controllerCu01, modeloCu01);
        PantallaConfiguracion pantallaConfig = new PantallaConfiguracion(
                modeloCu01,
                controladorCu01,
                () -> ventana.mostrar(inicio),
                config -> {
                    if (hostRef[0] != null) {
                        hostRef[0].setVisible(true);
                        ventana.dispose();
                    }
                });
        modeloCu01.agregarObservador(pantallaConfig);
        pantallaConfig.mostrarFormulario();
        ventana.mostrar(pantallaConfig);
    }

    private static void mostrarPantallaUnion(VentanaParchis ventana, JComponent inicio) {
        PantallaUnirsePartida pantalla = new PantallaUnirsePartida();
        ModeloUnirsePartida modelo = new ModeloUnirsePartida();
        String idJugador = "J-" + UUID.randomUUID();
        PerfilDTO perfil = CONSULTA_PERFIL.obtenerPerfilGuardado().orElse(null);
        String nombreJugador = perfil != null ? perfil.getNombre() : "Jugador";
        String avatarInicial = perfil != null ? perfil.getIdAvatar() : "avatar1";
        modelo.seleccionarAvatarJugador(avatarInicial);
        GestorRed red = crearRed();
        GestorJuego gestorJuego = new GestorJuego(idJugador, red, null);
        PresentacionPartida presentacion = crearPresentacionPartida(gestorJuego, ventana);
        Runnable mostrarEspera = () -> {
            ventana.setTitle("Parchís - " + idJugador);
            mostrarSala(ventana, gestorJuego, presentacion);
        };
        ControladorUnirsePartida controlador = new ControladorUnirsePartida(
                modelo, pantalla, mostrarEspera);
        ControlUnirsePartida controlAplicacion = new ControlUnirsePartida(
                red, null, ID_PARTIDA, idJugador, controlador, gestorJuego, null,
                nombreJugador, avatarInicial);
        controlador.setControlAplicacion(controlAplicacion);
        pantalla.configurar(modelo, controlador);
        pantalla.getBotonAtras().addActionListener(e -> ventana.mostrar(inicio));
        ventana.mostrar(pantalla);
    }

    /** Personalizar Jugador: MVC sobre las tres pantallas existentes. No usa la red. */
    private static void mostrarPersonalizacion(VentanaParchis ventana, JComponent inicio) {
        ModeloPresentacionPersonalizacion modelo = new ModeloPresentacionPersonalizacion();
        ControladorPersonalizacion controlador = new ControladorPersonalizacion(modelo, GESTOR_PERSONALIZACION);
        VistaPersonalizacion vista = new VistaPersonalizacion(modelo, controlador,
                new PantallaPersonalizarNombre(), new PantallaPersonalizarAvatar(), new PantallaPersonalizarColor(),
                ventana::mostrar,
                () -> ventana.mostrar(inicio));   // al guardar o cancelar regresa al menú
        modelo.agregarObservador(vista);
        controlador.iniciarPersonalizacion();
    }
    
    /**
     * Colores que el jugador local eligio; clasicos si aun no guardo su perfil.
     */
    private static EsquemaColores esquemaColoresLocal() {
        PerfilDTO perfil = CONSULTA_PERFIL.obtenerPerfilGuardado().orElse(null);
        if (perfil == null) {
            return EsquemaColores.CLASICO;
        }
        Map<String, Integer> rgbPorId = new HashMap<>();
        for (ColorDTO c : GESTOR_PERSONALIZACION.cargarPersonalizacion().getColores()) {
            rgbPorId.put(c.getId(), c.getValor());
        }
        return EsquemaColores.desde(perfil.getIdColorPropio(), perfil.getIdsColoresRivales(), rgbPorId);
    }

    private static int entero(String[] args, int i, int porDefecto) {
        try {
            return args.length > i ? Integer.parseInt(args[i]) : porDefecto;
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
