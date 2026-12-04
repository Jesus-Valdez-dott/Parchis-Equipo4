# Parchis-Equipo4
Implementación del juego de Parchís en Java para la materia de Arquitectura de Software.
Arquitectura: **Capas** + **Igual a Igual (P2P) con Host autoritativo**. Interfaz con **MVC clásico** (Observer).

## Cómo ejecutarlo

### Requisitos

- JDK 23 (el proyecto compila con `maven.compiler.release=23`).
- Maven 3.x.
- Para jugar en equipos distintos, una conexión de red entre ellos y permiso para aceptar conexiones TCP en el puerto del Host.

No se requieren dependencias externas: la interfaz usa Swing y la comunicación usa sockets TCP de Java.

### Compilar y abrir

Desde la raíz del proyecto:

```bash
mvn clean package
java -jar target/Parchis.jar
```

Maven genera `target/Parchis.jar` con `com.mycompany.parchis.Parchis` como clase de entrada. Todos los jugadores ejecutan ese mismo JAR; no se instala un servidor por separado.

| Modo | Argumentos | Qué hace |
|---|---|---|
| Menú | *(ninguno)* o `menu` | Abre Inicio. Desde allí se puede crear una sala, personalizar el perfil o unirse indicando IP y puerto. |
| Demo local | `demo [jugadores] [puerto]` | Abre las ventanas del Host y los clientes en este equipo, conectados por TCP a `localhost`. Ej.: `demo 2` abre dos ventanas. |
| Host | `host [jugadores] [puerto]` | Crea una sala y juega como J1. `jugadores` es el total de participantes (2–4); si se omite, admite 3. |
| Cliente | `cliente [idJugador] [ipHost] [puerto]` | Conecta a una sala. Los valores omitidos son `J2`, `localhost` y `5000`, respectivamente. |

Si se omite el número de jugadores en `demo`, se crean tres ventanas. El puerto predeterminado es `5000`.

Ejemplos:

```bash
java -jar target/Parchis.jar demo 4 5000
java -jar target/Parchis.jar host 4 5000
java -jar target/Parchis.jar cliente J2 192.168.1.10 5000
```

En NetBeans, los argumentos se configuran en *Project Properties → Run → Arguments*. En otro equipo, el cliente debe usar la dirección IP del equipo que ejecuta el Host; no hay búsqueda automática de salas. El Host debe poder aceptar conexiones entrantes en el puerto indicado. `demo` solo sirve para probar varias ventanas en el mismo equipo.

### Flujo de uso desde el menú

1. **Personalizar jugador (opcional).** Se puede editar el nombre, avatar y color del perfil. El perfil se conserva en memoria durante esa ejecución del programa; no se escribe en una base de datos ni en un archivo. En el juego actual, el Host usa el color rojo y cada cliente recibe automáticamente un color disponible. El nombre y avatar guardados se usan al crear o unirse a una sala.
2. **Crear partida.** La pantalla de configuración permite elegir entre 3 y 6 fichas por jugador, entre 1 y 5 casillas seguras por ala y el resultado del dado necesario para sacar una ficha (1–6). Los valores predeterminados son 4 fichas, 3 casillas seguras por ala y salir con 5. Esta opción crea una sala para hasta 4 jugadores y levanta el servidor TCP del Host.
3. **Unirse.** En la pantalla de unión se escribe la IP y el puerto del Host. El Host valida que la partida siga esperando jugadores, tenga espacio y acepte el avatar seleccionado. Los avatares ocupados no se pueden repetir; los colores se asignan entre los disponibles.
4. **Esperar en el lobby.** El Host juega como primer participante. Con dos o tres jugadores, alguien inscrito solicita iniciar y cada uno de los demás confirma; cuando todos confirman, comienza la partida. Con cuatro jugadores inscritos, comienza automáticamente. Si un jugador se desconecta mientras se espera, el Host lo quita de la sala.
5. **Jugar turnos.** Cuando es tu turno, haz clic en el dado y luego en una ficha resaltada. Las fichas legales se calculan con las reglas del dominio; el Host vuelve a validar cada acción antes de cambiar el estado.
6. **Ver resultados.** La partida termina cuando un jugador lleva todas sus fichas a la meta. El Host transmite la clasificación; los demás se ordenan por la suma de casillas que les faltaban para llevar sus fichas a la meta. Al continuar se cierra la conexión de esa sala y se regresa al menú.

### Cómo se desarrolla un turno

- El jugador en turno lanza el dado. Si ninguna ficha puede usar la tirada, la acción se pierde y pasa el turno; si saca 6, vuelve a lanzar después de resolver el movimiento posible.
- El jugador elige una ficha legal resaltada. Las fichas en base solo salen cuando la tirada coincide con el número de salida configurado.
- Una ficha recorre el perímetro, entra a su pasillo de color y debe alcanzar la meta con el conteo exacto. Si el movimiento excede la meta, rebota hacia atrás.
- Caer en una casilla segura impide capturas. En una casilla no segura se captura una ficha rival si es la única ocupante; vuelve a su base y quien capturó recibe un bono de 20 casillas, que debe avanzar con esa misma ficha si puede.
- Llegar exactamente a la meta da un bono de 10 casillas para otra ficha. Las acciones de bono se resuelven antes de terminar el turno; si ninguna ficha puede aprovecharlas, se pierden.
- Dos fichas propias en una casilla forman una barrera: no se puede atravesar. Si una ficha de esa barrera puede moverse con la tirada normal, el juego da prioridad a romperla; esa prioridad no se aplica a los bonos.
- El tercer 6 consecutivo cancela el turno y devuelve a la base la última ficha que se movió durante la secuencia, si hubo una.
- Los eventos relevantes (tirada, salida, captura, bonos, barrera, meta y victoria) viajan junto con el estado confirmado y se muestran a todos los participantes. Los movimientos del tablero y la clasificación final tienen animaciones.

El tablero tiene 68 casillas en el recorrido común, cuatro salidas (amarillo 5, azul 22, rojo 39 y verde 56) y un pasillo final de 7 casillas por color. Por defecto, las casillas seguras son 5, 12, 17, 22, 29, 34, 39, 46, 51, 56, 63 y 68; la cantidad configurable por ala cambia cuáles se consideran seguras.

## Capas (diagrama "1. Componentes - arquitectura en capas")

| Paquete | Clases | Depende de |
|---|---|---|
| `Presentacion` | `PantallaPartida`, `PantallaLobby`, `PantallaResultados` «view», `PanelTablero`, `ControladorJuego` «controller», `ModeloPresentacion` «model», `NavegadorPantallas`, las pantallas de unión y personalización | Aplicacion |
| `Aplicacion` | `GestorJuego`, `ControlUnirsePartida`, `INotificadorUnirsePartida`, `IPresentacionJuego`, `EstadoPartidaDTO`, `TipoAccion` | Dominio, Infraestructura |
| `Dominio` | `IFachadaPartida`, `FachadaPartida` «facade», `ResultadoAccion`, `Juego`, `Turno`, `Tablero`, `Casilla`, `Ficha`, `Jugador`, `Dado`, `ReglasMovimiento`, `AccionPendiente`, ... | — |
| `Infraestructura` | `IGestorRed`, `GestorRed`, `ServidorTCP`, `ClienteTCP`, `ConexionPeer`, `ManejadorConexion`, `INotificadorRed`, `MensajeRed` y mensajes | — |

`IPresentacionJuego` vive en Aplicación y la implementa `ControladorJuego`. Así el GestorJuego le entrega
estados y rechazos al controlador sin que Aplicación dependa de Presentación.

### Arranque y composición

`com.mycompany.parchis.Parchis` es el ensamblador principal: interpreta los argumentos, crea el perfil y las pantallas, conecta los controladores y construye el Host o el cliente. El flujo normal abre `PantallaInicioPanel`; la creación usa la pantalla `com.parchis.presentacion.PantallaConfiguracion` y el juego usa las capas `Presentacion`, `Aplicacion`, `Dominio` e `Infraestructura`.

También existen entradas auxiliares:

- `com.mycompany.parchis.VistaPreviaPantallas` abre vistas de muestra para revisar la interfaz.
- `com.parchis.main.Parchis` es una aplicación independiente del caso de uso de configuración (CU-01); no es la entrada que usa el JAR principal.
- `com.mycompany.parchis.PartidaDeEjemplo` contiene un ejemplo de partida para desarrollo.

## Pantallas (storyboard)
Las pantallas del storyboard están implementadas; el flujo de Unirse a partida conecta la pantalla,
su controlador y modelo de presentación con el controlador de aplicación y la red TCP.

| Pantalla | Clase | Lo usa el CU |
|---|---|---|
| Inicio | `com.parchis.presentacion.PantallaInicioPanel` | todos (navegación) |
| Configuración de la partida | `com.parchis.presentacion.PantallaConfiguracion` | Configurar / crear partida |
| Unirse a partida | `PantallaUnirsePartida` (+ `TarjetaPartida`) | Unirse a partida |
| Personalizar nombre / avatar / color | `VistaPersonalizacion`, `PantallaPersonalizarNombre`, `PantallaPersonalizarAvatar`, `PantallaPersonalizarColor` | Personalizar |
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

### Recorrido de una acción de juego

1. La vista envía la intención al `ControladorJuego`. Este consulta al `ModeloPresentacion` para dar una respuesta local inmediata, pero esa comprobación no reemplaza la del Host.
2. `GestorJuego` crea una solicitud con un identificador único, el jugador, la acción, la ficha (si aplica) y la versión local del estado. El cliente la manda por TCP; si la acción viene del jugador Host, se procesa directamente en ese equipo.
3. El `GestorJuego` del Host evita solicitudes duplicadas y llama a `FachadaPartida`. La fachada valida turno, versión, fase y reglas; si acepta, aplica el cambio y aumenta la versión. Una versión desactualizada o acción inválida se rechaza sin modificar el tablero.
4. En una acción aceptada, el Host envía a todos los clientes una `ConfirmacionAccion` con una instantánea completa `EstadoPartidaDTO`: dado, jugador actual, fichas y posiciones, jugadores, resultado, estado de la partida y mensaje del evento. El propio Host aplica esa misma instantánea.
5. Cada cliente aplica solo estados con una versión mayor a la que ya tiene, actualiza su modelo y notifica a las pantallas observadoras. Los avisos de rechazo se devuelven únicamente al jugador que hizo esa solicitud.

La conexión usa objetos de mensaje serializados sobre TCP. Cada conexión tiene un hilo lector; las actualizaciones de interfaz se llevan al hilo de eventos de Swing. No hay un servicio central ni una base de datos: el Host es la única autoridad mientras dura la partida.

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
