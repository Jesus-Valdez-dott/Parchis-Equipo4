package Presentacion;

import java.util.Map;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

/**
 * NUEVA (CU Iniciar partida). Cambia la pantalla que se ve dentro de la
 * ventana del peer. La usa el ControladorJuego cuando la partida pasa de
 * ESPERANDO_JUGADORES a EN_CURSO: cada peer cambia del Lobby a la partida
 * al recibir la ConfirmacionAccion del Host.
 *
 * Los otros CU pueden agregar aquí sus propias pantallas (resultados, etc.).
 *
 * @author Jesús
 */
public class NavegadorPantallas {

    private final VentanaParchis ventana;
    private final PantallaLobby pantallaLobby;
    private final PantallaPartida pantallaPartida;
    private final PantallaResultados pantallaResultados;

    public NavegadorPantallas(VentanaParchis ventana, PantallaLobby pantallaLobby,
            PantallaPartida pantallaPartida) {
        this(ventana, pantallaLobby, pantallaPartida, new PantallaResultados());
    }

    public NavegadorPantallas(VentanaParchis ventana, PantallaLobby pantallaLobby,
            PantallaPartida pantallaPartida, PantallaResultados pantallaResultados) {
        this.ventana = ventana;
        this.pantallaLobby = pantallaLobby;
        this.pantallaPartida = pantallaPartida;
        this.pantallaResultados = pantallaResultados;
    }

    public void mostrarLobby() {
        mostrar(pantallaLobby);
    }

    public void mostrarPartida() {
        mostrar(pantallaPartida);
    }

    public void mostrarResultados(DatosVista datos) {
        Runnable prepararYMostrar = () -> {
            String ganador = datos.getGanador();
            pantallaResultados.setGanador(
                    datos.getNombresJugadores().getOrDefault(ganador, ganador),
                    datos.getAvataresJugadores().getOrDefault(ganador, 0));

            int lugar = 2;
            for (Map.Entry<String, Integer> resultado : datos.getPosicionesFinales().entrySet()) {
                if (resultado.getKey().equals(ganador)) {
                    continue;
                }
                if (lugar > 4) {
                    break;
                }
                pantallaResultados.setLugar(lugar,
                        datos.getNombresJugadores().getOrDefault(resultado.getKey(), resultado.getKey()),
                        datos.getAvataresJugadores().getOrDefault(resultado.getKey(), 0),
                        resultado.getValue());
                lugar++;
            }
            while (lugar <= 4) {
                pantallaResultados.ocultarLugar(lugar++);
            }
            pantallaResultados.animarEntrada();
            ventana.mostrar(pantallaResultados);
        };
        if (SwingUtilities.isEventDispatchThread()) {
            prepararYMostrar.run();
        } else {
            SwingUtilities.invokeLater(prepararYMostrar);
        }
    }

    /** Los estados llegan del hilo de red; Swing solo se toca en su hilo. */
    private void mostrar(JComponent pantalla) {
        if (SwingUtilities.isEventDispatchThread()) {
            ventana.mostrar(pantalla);
        } else {
            SwingUtilities.invokeLater(() -> ventana.mostrar(pantalla));
        }
    }
}
