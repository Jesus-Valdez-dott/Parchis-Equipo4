# Parchis-Equipo4
Implementación del juego de Parchís en Java para la materia de Arquitectura de Software.
Arquitectura: **Capas** + **Igual a Igual (P2P) con Host autoritativo**. Interfaz con **MVC clásico** (Observer).

## Cómo ejecutarlo

Todos los peers ejecutan el mismo programa (`Parchis.jar`, se genera con `mvn package` en `target/`).

| Modo | Argumentos | Qué hace |
|---|---|---|
| Menú | *(ninguno)* o `menu` | Muestra Inicio; permite configurar una sala, personalizar el perfil o unirse por IP/puerto. |
| Demo local | `demo [jugadores] [puerto]` | Abre el Host y los clientes en este equipo. Ej.: `demo 2` abre 2 ventanas; inicia la partida desde el lobby del Host. |
| Host | `host [capacidad] [puerto]` | Abre una sala (2 a 4 jugadores), juega como J1 y espera conexiones TCP. |
| Cliente | `cliente <idJugador> [ipHost] [puerto]` | Se registra en la sala del Host. Ej.: `cliente J2 192.168.1.10 5000` |

En NetBeans los argumentos se ponen en *Project Properties → Run → Arguments*. Si no se especifica puerto, se usa 5000.

## Capas (diagrama "1. Componentes - arquitectura en capas")

| Paquete | Clases | Depende de |
|---|---|---|
| `Presentacion` | `PantallaPartida`, `PantallaLobby`, `PantallaResultados` «view», `PanelTablero`, `ControladorJuego` «controller», `ModeloPresentacion` «model», `NavegadorPantallas`, las pantallas de unión y personalización | Aplicacion |
| `Aplicacion` | `GestorJuego`, `ControlUnirsePartida`, `INotificadorUnirsePartida`, `IPresentacionJuego`, `EstadoPartidaDTO`, `TipoAccion` | Dominio, Infraestructura |
| `Dominio` | `IFachadaPartida`, `FachadaPartida` «facade», `ResultadoAccion`, `Juego`, `Turno`, `Tablero`, `Casilla`, `Ficha`, `Jugador`, `Dado`, `ReglasMovimiento`, `AccionPendiente`, ... | — |
| `Infraestructura` | `IGestorRed`, `GestorRed`, `ServidorTCP`, `ClienteTCP`, `ConexionPeer`, `ManejadorConexion`, `INotificadorRed`, `MensajeRed` y mensajes | — |

`IPresentacionJuego` vive en Aplicación y la implementa `ControladorJuego`. Así el GestorJuego le entrega
estados y rechazos al controlador sin que Aplicación dependa de Presentación.

## Pantallas (storyboard)
Las pantallas del storyboard están implementadas; el flujo de Unirse a partida conecta la pantalla,
su controlador y modelo de presentación con el controlador de aplicación y la red TCP.

| Pantalla | Clase | Lo usa el CU |
|---|---|---|
| Inicio | `PantallaInicio` | todos (navegación) |
| Configuración de la partida | `PantallaConfiguracionPartida` | Configurar / crear partida |
| Unirse a partida | `PantallaUnirsePartida` (+ `TarjetaPartida`) | Unirse a partida |
| Personalizar nombre / avatar / color | `PantallaPersonalizarNombre`, `PantallaPersonalizarAvatar`, `PantallaPersonalizarColor` | Personalizar |
| Lobby | `PantallaLobby` (+ `TarjetaJugadorLobby`, `Notificacion`), con lógica de Iniciar partida | Unirse / Iniciar partida |
| Partida en curso | `PantallaPartida` (con lógica de Ejecutar turno) | Ejecutar turno |
| Resultados | `PantallaResultados` | Finalizar partida |

- `VentanaParchis.mostrar(pantalla)` cambia la pantalla que se ve.
- Para verlas sin jugar: ejecutar `com.mycompany.parchis.VistaPreviaPantallas` (clic derecho → Run File).
- Los componentes reutilizables están en `Presentacion.componentes` y los colores/fuentes en `Presentacion.estilo.Estilo`.
- Todo se dibuja en coordenadas del storyboard (1200 × 675) y se escala con la ventana.
- **Avatares:** por ahora son dibujos de ejemplo. Para usar imágenes, poner `avatar1.png` ... `avatar12.png` en
  `src/main/resources/avatares/` (cuadradas; se recortan en círculo solas).
- **Fuentes:** Lilita One (títulos) y Roboto (texto), libres (licencia OFL), en `src/main/resources/fuentes/`.

## Estado de la red
`PantallaUnirsePartida` recoge la IP y el puerto; `ControladorUnirsePartida` conserva el estado de presentación y delega en `Aplicacion.ControlUnirsePartida`. La solicitud TCP incluye el nombre y el avatar del perfil local. El Host valida la sala y registra el avatar de forma autoritativa; si ya está ocupado, el cliente recibe el rechazo y puede seleccionar otro avatar en el aviso y reintentar sin volver a ingresar la conexión. Al aceptar, el cliente pasa a la sala de espera; si un peer registrado se desconecta mientras la sala espera jugadores, el Host lo elimina del roster y actualiza el lobby.

El menú solicita la IP y el puerto del Host; no hay descubrimiento automático de salas. El modo `demo` también usa TCP real sobre `localhost`, igual que dos equipos separados.

## P2P (diagrama "2. Componentes - P2P")
- Estrella: el Host abre un `ServerSocket`; hasta 3 peers se conectan a él por TCP.
- `Aplicacion.ControlUnirsePartida` procesa los mensajes de unión y delega otros mensajes a `GestorJuego`; `GestorRed` implementa `IGestorRed`.
- Solo el Host tiene `FachadaPartida` (estado oficial). Los demás guardan la última instantánea en su `ModeloPresentacion`.
- El Host admite hasta 4 jugadores en total; el cliente ingresa la IP y el puerto y ve la aceptación o el motivo del rechazo.
- La pantalla de unión presenta el resultado de esta solicitud; el intercambio de estados de juego corresponde a los flujos de partida.

## Flujo del CU Ejecutar turno
**Diagrama 3 (Petición):** clic → `PantallaPartida` → `ControladorJuego.solicitarAccion` → `ModeloPresentacion.validarAccion`
(si falla: `registrarAviso`) → `GestorJuego.solicitarAccion` → crea `Solicitud(idSolicitud, versión)` → `GestorRed.transmitirEvento` → Host.

**Diagrama 4 (Validación y difusión):** `GestorRed Host` → `GestorJuego.solicitudRecibida` → deduplica `idSolicitud` →
`FachadaPartida.procesarAccion` (turno, versión, reglas; versión + 1) →
- aceptada: `GestorRed.transmitirEvento(ConfirmacionAccion(estado, versión))` → cada peer: si la versión es más nueva →
  `ControladorJuego.actualizarEstado` → `ModeloPresentacion.reemplazarEstado` → `notificarCambio` → la vista llama `obtenerDatosVista`.
- rechazada: `GestorRed.transmitirEvento(RechazoAccion)` → `GestorJuego.rechazoRecibido` → `ControladorJuego.notificarRechazo`
  → `ModeloPresentacion.registrarAviso` → `notificarAviso`.

Cuando juega el propio Host, su GestorJuego procesa la solicitud localmente (sin red) y difunde igual.

## Flujo del CU Iniciar partida
Usa el mismo camino P2P que Ejecutar turno, con dos acciones nuevas: `SOLICITAR_INICIO` y `CONFIRMAR_INICIO`.

**Reglas (en `Dominio.Juego`):**
- Cualquier inscrito puede pedir el inicio si hay al menos 2. Queda una `SolicitudInicio` y el solicitante cuenta como confirmado.
- Los demás inscritos tienen que confirmar. No hay botón de rechazar: la solicitud solo espera.
- Cuando todos confirman, la partida pasa a `EN_CURSO`.
- Con 4 inscritos la partida inicia sola.
- Si alguien se une mientras hay una solicitud, se reinician las confirmaciones (solo queda confirmado el solicitante).
- Los turnos van en orden de entrada: el Host primero, luego el segundo en unirse, y así (`asignarTurnosPorOrdenDeEntrada`).
- Cada confirmación del Host incluye el mensaje de la regla aplicada (tiradas, capturas, bonos, barreras y meta), por lo que todos los peers ven el mismo evento. Los movimientos de fichas y la clasificación final se presentan con animaciones.

**Flujo:**
- **SD-01 (petición):** INICIAR PARTIDA → `PantallaLobby.solicitarInicio` → `ControladorJuego.solicitarAccion(SOLICITAR_INICIO)` →
  `ModeloPresentacion.validarAccion` → `GestorJuego` → `Solicitud` al Host.
- **SD-02 (Host):** `FachadaPartida.procesarAccion` → `Juego.validarSolicitudInicio` / `solicitarInicio`.
  - Si se acepta: se difunde el estado, que trae `solicitanteInicio` y `jugadoresConfirmados`.
  - Si se rechaza: le llega un `RechazoAccion` solo al solicitante (p. ej. si dos lo pidieron a la vez).
- **SD-03 (confirmar e iniciar):** botón "Confirmar" del aviso → `CONFIRMAR_INICIO` → `Juego.confirmarInicio`.
  - Si ya confirmaron todos, `iniciarPartida()`.
  - Cada peer recibe el estado nuevo, y `ControladorJuego.actualizarEstado` ve el cambio a `EN_CURSO` y llama a `NavegadorPantallas.mostrarPartida()`.
- **SD-04 (alguien se une):** `FachadaPartida.inscribirJugador` → `Juego.agregarJugador`, que reinicia las confirmaciones o inicia con 4 jugadores.

**Lobby:**
- Muestra a los inscritos en orden de entrada, con "LISTO" en quienes ya confirmaron.
- INICIAR PARTIDA solo se habilita si se puede pedir el inicio.
- A quien falta confirmar le aparece el aviso "X quiere iniciar la partida" con "Confirmar".
- Abajo se dice de quién falta la confirmación.

**Para el CU Unirse a partida:**
- La unión registra nombre, color y avatar antes de difundir el nuevo estado; con cuatro jugadores se inicia automáticamente.
- La creación de sala aplica el número de fichas, casillas seguras por ala y dado de salida elegidos en Configuración.
- Al finalizar, el Host difunde la clasificación y cada peer muestra la pantalla de resultados.

## Pruebas
- No hay pruebas automatizadas en `src/test` todavía. `mvn test` compila el proyecto, pero no ejecuta casos de prueba.

## Tablero (Fig. 1 del documento del juego)
- Casillas 1–68. Salidas: amarillo 5, azul 22, rojo 39, verde 56.
- Seguras: 5, 12, 17, 22, 29, 34, 39, 46, 51, 56, 63, 68.
- Cada ficha avanza 63 casillas desde su salida hasta su entrada (amarillo 68, azul 17, rojo 34, verde 51), recorre su pasillo de 7 casillas y llega a la meta (rebota si se pasa).
- Posiciones en `obtenerPosiciones()`: `-1` base · `1..68` casilla · `69..75` pasillo · `76` meta.
- La regla de salida, los bonos por captura/meta, las casillas seguras, las barreras, los seis consecutivos y la victoria están implementados en Dominio; la partida usa el estado del Host como autoridad.
