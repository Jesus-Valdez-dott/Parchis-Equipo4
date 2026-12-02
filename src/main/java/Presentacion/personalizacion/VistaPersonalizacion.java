package Presentacion.personalizacion;

import Aplicacion.dto.AvatarDTO;
import Aplicacion.dto.ColorDTO;
import Presentacion.PantallaPersonalizacion;
import Presentacion.PantallaPersonalizarAvatar;
import Presentacion.PantallaPersonalizarColor;
import Presentacion.PantallaPersonalizarNombre;
import Presentacion.componentes.Avatar;
import Presentacion.componentes.CirculoColor;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * view de Personalizar Jugador: une las tres pantallas ya existentes (Nombre,
 * Avatar y Color) con el MVC. Pone los oyentes de sus botones y manda cada
 * evento al controlador; al observar el modelo, lee la instantanea y repinta
 * las pantallas. No contiene reglas ni decide nada: la navegacion, los errores
 * y el cierre vienen del modelo.
 */
public class VistaPersonalizacion implements IObservadorPersonalizacion {

    private static final String TITULO_DIALOGO = "Personalizar jugador";

    private final IModeloLectura modelo;
    private final IControladorPersonalizacion controlador;
    private final PantallaPersonalizarNombre pantallaNombre;
    private final PantallaPersonalizarAvatar pantallaAvatar;
    private final PantallaPersonalizarColor pantallaColor;
    private final Consumer<JComponent> mostrador;
    private final Runnable alTerminar;

    private boolean actualizando;                  // evita que pintar el nombre dispare otro evento
    private SeccionPersonalizacion seccionMostrada;
    private JComponent pantallaActual;
    private EstadoPantalla estadoAtendido = EstadoPantalla.EDITANDO;

    /**
     * @param mostrador  muestra una pantalla en la ventana (por ejemplo ventana::mostrar)
     * @param alTerminar se ejecuta al guardar o cancelar (regresar a la pantalla de inicio)
     */
    public VistaPersonalizacion(IModeloLectura modelo, IControladorPersonalizacion controlador,
            PantallaPersonalizarNombre pantallaNombre, PantallaPersonalizarAvatar pantallaAvatar,
            PantallaPersonalizarColor pantallaColor, Consumer<JComponent> mostrador, Runnable alTerminar) {
        this.modelo = Objects.requireNonNull(modelo, "modelo");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.pantallaNombre = Objects.requireNonNull(pantallaNombre, "pantallaNombre");
        this.pantallaAvatar = Objects.requireNonNull(pantallaAvatar, "pantallaAvatar");
        this.pantallaColor = Objects.requireNonNull(pantallaColor, "pantallaColor");
        this.mostrador = Objects.requireNonNull(mostrador, "mostrador");
        this.alTerminar = Objects.requireNonNull(alTerminar, "alTerminar");
        enlazarEventos();
    }

    // ==================================================================
    // Vista -> Controlador
    // ==================================================================

    private void enlazarEventos() {
        for (PantallaPersonalizacion pantalla : new PantallaPersonalizacion[]{pantallaNombre, pantallaAvatar, pantallaColor}) {
            pantalla.getBotonNombre().addActionListener(e -> controlador.seleccionarSeccion(SeccionPersonalizacion.NOMBRE));
            pantalla.getBotonAvatar().addActionListener(e -> controlador.seleccionarSeccion(SeccionPersonalizacion.AVATAR));
            pantalla.getBotonColor().addActionListener(e -> controlador.seleccionarSeccion(SeccionPersonalizacion.COLOR));
            pantalla.getBotonCancelar().addActionListener(e -> controlador.cancelar());
            pantalla.getBotonGuardar().addActionListener(e -> controlador.guardar());
        }

        pantallaNombre.getCampoNombre().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                alEscribirNombre();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                alEscribirNombre();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                alEscribirNombre();
            }
        });

        Avatar[] avatares = pantallaAvatar.getAvatares();
        for (int i = 0; i < avatares.length; i++) {
            final int indice = i;
            avatares[i].addActionListener(e -> alElegirAvatar(indice));
        }
        for (CirculoColor circulo : pantallaColor.getCirculosColor()) {
            circulo.addActionListener(e -> alElegirColor(circulo));
        }
    }

    private void alEscribirNombre() {
        if (!actualizando) {
            controlador.cambiarNombre(pantallaNombre.getCampoNombre().getText());
        }
    }

    /** El avatar i de la pantalla corresponde al i-esimo avatar del catalogo (avatar1 ... avatar12). */
    private void alElegirAvatar(int indice) {
        List<AvatarDTO> catalogo = modelo.obtenerDatosVista().getAvatares();
        if (indice >= 0 && indice < catalogo.size()) {
            controlador.seleccionarAvatar(catalogo.get(indice).getId());
        }
    }

    private void alElegirColor(CirculoColor circulo) {
        String id = idColorDe(circulo, modelo.obtenerDatosVista().getColores());
        if (id != null) {
            controlador.seleccionarColor(id);
        }
    }

    /** Une cada circulo con su color de la paleta por el valor RGB, no por la posicion. */
    private static String idColorDe(CirculoColor circulo, List<ColorDTO> paleta) {
        int rgb = circulo.getColor().getRGB() & 0xFFFFFF;
        for (ColorDTO color : paleta) {
            if (color.getValor() == rgb) {
                return color.getId();
            }
        }
        return null;
    }

    // ==================================================================
    // Modelo -> Vista (Observer, modelo Pull)
    // ==================================================================

    @Override
    public void actualizar() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::actualizar);
            return;
        }
        DatosVistaPersonalizacion datos = modelo.obtenerDatosVista();
        actualizando = true;
        try {
            pintarNombre(datos);
            pintarAvatares(datos);
            pintarColores(datos);
            mostrarSeccion(datos.getSeccion());
        } finally {
            actualizando = false;
        }

        if (!datos.getErrores().isEmpty()) {
            mostrarErrores(datos.getErrores());
        }
        if (datos.getEstado() != estadoAtendido) {
            estadoAtendido = datos.getEstado();
            if (estadoAtendido == EstadoPantalla.GUARDADO) {
                mostrarConfirmacion();
                alTerminar.run();
            } else if (estadoAtendido == EstadoPantalla.CANCELADO) {
                alTerminar.run();
            }
        }
    }

    private void pintarNombre(DatosVistaPersonalizacion datos) {
        JTextField campo = pantallaNombre.getCampoNombre();
        if (!campo.getText().equals(datos.getNombre())) {
            campo.setText(datos.getNombre());
        }
    }

    private void pintarAvatares(DatosVistaPersonalizacion datos) {
        Avatar[] avatares = pantallaAvatar.getAvatares();
        List<AvatarDTO> catalogo = datos.getAvatares();
        for (int i = 0; i < avatares.length; i++) {
            boolean elegido = i < catalogo.size() && catalogo.get(i).getId().equals(datos.getIdAvatar());
            avatares[i].setMarca(elegido ? "1" : null);
        }
    }

    private void pintarColores(DatosVistaPersonalizacion datos) {
        for (CirculoColor circulo : pantallaColor.getCirculosColor()) {
            String id = idColorDe(circulo, datos.getColores());
            String marca = id == null ? "" : datos.marcaDeColor(id);
            circulo.setMarca(marca.isEmpty() ? null : marca);
        }
    }

    private void mostrarSeccion(SeccionPersonalizacion seccion) {
        if (seccion == seccionMostrada) {
            return;
        }
        seccionMostrada = seccion;
        switch (seccion) {
            case AVATAR:
                pantallaActual = pantallaAvatar;
                break;
            case COLOR:
                pantallaActual = pantallaColor;
                break;
            default:
                pantallaActual = pantallaNombre;
                break;
        }
        mostrador.accept(pantallaActual);
        if (seccion == SeccionPersonalizacion.NOMBRE) {
            pantallaNombre.getCampoNombre().requestFocusInWindow();
        }
    }

    /** Aviso de validacion. Protegido para poder sustituirlo en pruebas sin abrir dialogos. */
    protected void mostrarErrores(List<String> errores) {
        StringBuilder texto = new StringBuilder();
        for (String error : errores) {
            if (texto.length() > 0) {
                texto.append('\n');
            }
            texto.append("- ").append(error);
        }
        JOptionPane.showMessageDialog(pantallaActual, texto.toString(), TITULO_DIALOGO, JOptionPane.WARNING_MESSAGE);
    }

    /** Confirmacion breve tras guardar. Protegido por la misma razon. */
    protected void mostrarConfirmacion() {
        JOptionPane.showMessageDialog(pantallaActual, "Tu perfil se guard\u00f3 correctamente.",
                TITULO_DIALOGO, JOptionPane.INFORMATION_MESSAGE);
    }
}
