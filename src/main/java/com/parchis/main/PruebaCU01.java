package com.parchis.main;

import com.parchis.aplicacion.ExcepcionRed;
import com.parchis.aplicacion.GestorJuego;
import com.parchis.dominio.Casilla;
import com.parchis.dominio.ConfiguracionPartida;
import com.parchis.dominio.EstadoJuego;
import com.parchis.dominio.ExcepcionParametroInvalido;
import com.parchis.dominio.FachadaPartida;
import com.parchis.dominio.Juego;
import com.parchis.infraestructura.GestorRed;
import com.parchis.presentacion.ControladorConfiguracion;
import com.parchis.presentacion.ModeloPresentacion;
import java.net.ServerSocket;

/**
 * Pruebas unitarias/integración rápidas para verificar DS-01, DS-02, DS-03 y DS-04 de CU-01.
 */
public class PruebaCU01 {

    public static void main(String[] args) throws Exception {
        probarDS01Exito();
        probarDS02Cancelar();
        probarDS03Validacion();
        probarDS04RollbackPuertoEnUso();
        System.out.println("TODAS LAS PRUEBAS DE CU-01 PASARON CORRECTAMENTE.");
    }

    private static void probarDS01Exito() throws Exception {
        int puertoLibre = obtenerPuertoLibre();
        FachadaPartida fachada = new FachadaPartida();
        GestorRed red = new GestorRed();
        GestorJuego gestor = new GestorJuego(fachada, red);
        red.setNotificador(gestor);

        ModeloPresentacion modelo = new ModeloPresentacion();
        ControladorConfiguracion controlador = new ControladorConfiguracion(gestor, modelo);

        controlador.solicitarConfiguracion();
        asegurar(ModeloPresentacion.PANTALLA_CONFIGURACION.equals(modelo.getPantallaActual()),
                "Debe pasar a CONFIGURACION");

        controlador.confirmarConfiguracion(4, 3, 5, puertoLibre);

        Juego juego = fachada.getJuego();
        asegurar(juego != null, "El juego debe haberse creado en Dominio");
        asegurar(juego.getEstado() == EstadoJuego.EN_ESPERA, "El estado inicial debe ser EN_ESPERA");
        asegurar(juego.getVersionEstado() == 1, "La versionEstado inicial debe ser 1");
        asegurar(juego.getTablero().getCasillas().size() == 68, "El tablero debe tener 68 casillas");

        long seguras = juego.getTablero().getCasillas().stream().filter(Casilla::isEsSegura).count();
        asegurar(seguras == 12, "Con 3 seguras por ala deben existir 12 casillas seguras (encontradas: " + seguras + ")");

        asegurar(ModeloPresentacion.PANTALLA_LOBBY.equals(modelo.getPantallaActual()),
                "Debe transicionar a LOBBY");
        asegurar(modelo.getPuertoActivo() == puertoLibre, "El puerto activo debe coincidir");
        asegurar(modelo.getMensajeError() == null, "No debe haber mensaje de error");

        controlador.salirDeLobby();
        asegurar(fachada.getJuego() == null, "Al salir del Lobby debe limpiar el juego");
        asegurar(ModeloPresentacion.PANTALLA_INICIO.equals(modelo.getPantallaActual()),
                "Debe regresar a INICIO");
        System.out.println("[OK] DS-01 Exito verificado");
    }

    private static void probarDS02Cancelar() {
        FachadaPartida fachada = new FachadaPartida();
        GestorRed red = new GestorRed();
        GestorJuego gestor = new GestorJuego(fachada, red);
        red.setNotificador(gestor);

        ModeloPresentacion modelo = new ModeloPresentacion();
        ControladorConfiguracion controlador = new ControladorConfiguracion(gestor, modelo);

        controlador.solicitarConfiguracion();
        controlador.cancelarConfiguracion();

        asegurar(ModeloPresentacion.PANTALLA_INICIO.equals(modelo.getPantallaActual()),
                "Cancelar debe volver a INICIO");
        asegurar(fachada.getJuego() == null, "Cancelar no debe crear juego en Dominio");
        System.out.println("[OK] DS-02 Cancelar verificado");
    }

    private static void probarDS03Validacion() {
        FachadaPartida fachada = new FachadaPartida();
        GestorRed red = new GestorRed();
        GestorJuego gestor = new GestorJuego(fachada, red);
        red.setNotificador(gestor);

        boolean lanzo = false;
        try {
            gestor.configurarNuevaPartida(2, 3, 5, 5500);
        } catch (ExcepcionParametroInvalido e) {
            lanzo = true;
        }
        asegurar(lanzo, "Debe lanzar ExcepcionParametroInvalido cuando fichas < 3");
        asegurar(fachada.getJuego() == null, "No debe quedar juego creado si falla validación");

        ModeloPresentacion modelo = new ModeloPresentacion();
        ControladorConfiguracion controlador = new ControladorConfiguracion(gestor, modelo);
        controlador.solicitarConfiguracion();
        controlador.confirmarConfiguracion(4, 7, 5, 5500);

        asegurar(modelo.getMensajeError() != null && !modelo.getMensajeError().isBlank(),
                "El modelo debe registrar el mensaje de error de validación");
        asegurar(!modelo.isErrorRed(), "No debe marcarse como error de red");
        asegurar(ModeloPresentacion.PANTALLA_CONFIGURACION.equals(modelo.getPantallaActual()),
                "Debe permanecer en CONFIGURACION");
        System.out.println("[OK] DS-03 Validacion verificado");
    }

    private static void probarDS04RollbackPuertoEnUso() throws Exception {
        int puertoOcupado = obtenerPuertoLibre();
        FachadaPartida fachada1 = new FachadaPartida();
        GestorRed red1 = new GestorRed();
        GestorJuego gestor1 = new GestorJuego(fachada1, red1);
        red1.setNotificador(gestor1);

        // Primera instancia abre el puerto
        ConfiguracionPartida cfg = gestor1.configurarNuevaPartida(4, 3, 5, puertoOcupado);
        asegurar(cfg != null, "La primera instancia debe abrir el puerto correctamente");

        try {
            // Segunda instancia intenta abrir exactamente el mismo puerto
            FachadaPartida fachada2 = new FachadaPartida();
            GestorRed red2 = new GestorRed();
            GestorJuego gestor2 = new GestorJuego(fachada2, red2);
            red2.setNotificador(gestor2);

            boolean lanzoRed = false;
            try {
                gestor2.configurarNuevaPartida(4, 3, 5, puertoOcupado);
            } catch (ExcepcionRed e) {
                lanzoRed = true;
                asegurar(e.getMessage().contains(String.valueOf(puertoOcupado)),
                        "El mensaje de error debe mencionar el puerto en uso");
            }
            asegurar(lanzoRed, "Debe lanzar ExcepcionRed al intentar abrir el mismo puerto dos veces");
            asegurar(fachada2.getJuego() == null,
                    "FachadaPartida debe quedar en null tras rollback (DS-04)");
        } finally {
            gestor1.cerrarSalaHost();
        }
        System.out.println("[OK] DS-04 Error TCP y Rollback verificado");
    }

    private static int obtenerPuertoLibre() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static void asegurar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("Fallo de verificación CU-01: " + mensaje);
        }
    }
}
