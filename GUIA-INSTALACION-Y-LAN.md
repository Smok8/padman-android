# World of Padman Android v1.5 — instalación y partidas LAN

Guía rápida para instalar **World of Padman** en una consola Android
arm64, preparar los datos oficiales del juego y crear una partida en
red local para jugar entre varias consolas conectadas al mismo Wi-Fi.

El APK es pequeño porque **no lleva el juego dentro**: solo contiene
el motor. Los gráficos, mapas, música y demás datos son de
PadWorld Entertainment y cada persona tiene que descargarlos gratis
desde la web oficial e importarlos con la propia app. Es el sistema
que llamamos BYOF, «trae tus propios archivos».

## Qué necesitas

- Una consola o móvil Android **arm64** con Android 7 o superior y
  mando físico. Está confirmado en Retroid Pocket 5.
- El APK `padman-v1.5-android.apk` (2,1 MB).
- El paquete oficial **WoP 1.7.0 Unified Zip**, de unos 1,2 GB.
- Unos **1,3 GB libres en la memoria interna** para los datos ya
  importados. Si el zip oficial también va a estar guardado en esa
  misma memoria durante la importación, deja en total unos
  **2,5 GB libres**, porque durante unos minutos conviven el zip y
  los archivos extraídos. Cuando termine, podrás borrar el zip y
  recuperar su espacio.

## 1. Descargar los archivos oficiales del juego

1. Entra en la página oficial de descargas:
   <https://worldofpadman.net/en/download/>
2. Busca el apartado **Unified Zip (Windows/Linux/MacOS)**.
3. Descarga ese paquete. Es el archivo
   `wop-1.7.0-unified.zip`, de unos 1,2 GB.
4. No descargues el instalador de Windows para Android: aunque el
   Unified Zip diga Windows/Linux/MacOS, es el paquete correcto
   porque dentro lleva la carpeta `wop/` con los datos que importa
   nuestra app.
5. Copia el zip a la consola, por ejemplo a la carpeta
   **Descargas**, o déjalo en una tarjeta o memoria desde la que el
   selector de archivos de Android pueda elegirlo.

No hace falta descomprimirlo a mano. La app lo abre directamente,
extrae solo lo necesario y no modifica el zip original.

Si quieres comprobar que la descarga es exactamente la oficial, la
página publica estos resúmenes para el Unified Zip 1.7.0:

- MD5: `714AD7783B5F828369BBED39225D9F13`
- SHA-1: `0EBCDAAFD4F5135569333C84B5A9E69A632A5DF7`

## 2. Instalar el APK

1. Copia `padman-v1.5-android.apk` a la consola.
2. Ábrelo con el explorador de archivos e instálalo. Android puede
   pedir permiso para instalar aplicaciones desde esa app; concédelo
   solo para hacer esta instalación.
3. Si ya tenías una versión anterior, instala la v1.5 **encima**, sin
   desinstalar y sin borrar los datos de la app. Así se conservan los
   datos importados, la configuración y los controles.

## 3. Importar los datos del juego

1. Abre **World of Padman**.
2. Pulsa **Importar wop-1.7.0-unified.zip oficial**.
3. En el selector de Android, elige el zip que descargaste.
4. Espera a que termine sin cerrar la app. Verás el nombre de los
   archivos que se van importando.
5. Cuando la pantalla diga **Datos oficiales listos (12 pk3)**, la
   instalación está preparada.
6. Elige la resolución y pulsa **Jugar**.

La app solo extrae los archivos `.pk3` y algunos `.cfg` de la
carpeta `wop/` del paquete oficial, y los guarda en:

```text
Android/data/org.padman.android/files/game/wop/
```

No copia los ejecutables de Windows, Linux o Mac, porque no sirven
en Android. Tampoco importa el `wopconfig.cfg` de escritorio del
paquete oficial: esa configuración causaba problemas en Android y
la app siembra una propia con controles de mando y perfil gráfico
equilibrado.

Cuando la importación haya terminado y el juego arranque, ya puedes
borrar el `wop-1.7.0-unified.zip` de la consola para recuperar
espacio. La app no lo borra por ti y tampoco lo necesita para jugar
después de importarlo.

### Alternativa manual

Si prefieres copiar los datos a mano, abre el zip oficial en un
ordenador, entra en su carpeta `wop/` y copia los archivos
`wop_*.pk3` a esta carpeta de la consola:

```text
Android/data/org.padman.android/files/game/wop/
```

No copies el `wopconfig.cfg` del paquete de escritorio. En algunas
versiones de Android, la carpeta `Android/data` da problemas de
permisos al editarla a mano; por eso el método recomendado es el
botón **Importar** de la app.

### Mapas comunitarios opcionales

En la misma página oficial hay un apartado de complementos con el
**[PAD]Community MapPack**. No es necesario para jugar. Si lo
instalas, descomprime su archivo `.pk3` y cópialo a la misma carpeta
`Android/data/org.padman.android/files/game/wop/`.

Para una partida LAN, todas las consolas deben tener el mismo
MapPack si el anfitrión elige uno de esos mapas. Si una consola no
tiene el mapa, no podrá entrar correctamente en esa partida.

## 4. Resolución recomendada

En la pantalla inicial de la app puedes elegir la resolución de
renderizado antes de pulsar **Jugar**:

- **1280×720**: recomendada para la mayoría de consolas.
- **960×540**: más fluida si el juego va justo.
- **1600×900**: término medio.
- **1920×1080**: nativa de Retroid Pocket 5.
- **Nativa de la pantalla**: recomendada en pantallas 4:3.

La imagen se escala a pantalla completa. El menú gráfico interno
del juego solo ofrece la resolución nativa, así que este ajuste se
hace desde la pantalla inicial de la app y se recuerda para el
siguiente arranque.

## 5. Jugar en solitario contra bots

1. En el menú principal entra en **Create**.
2. Elige primero el modo de juego, en la parte inferior de la
   pantalla. Para empezar, **Free For All** es el más sencillo:
   todos contra todos.
3. Pulsa uno o varios mapas. El número que aparece indica el orden
   en el que se jugarán. Si pulsas otra vez un mapa ya elegido, lo
   quitas de la lista.
4. Si quieres bots, entra en **Select Bots**, elige los personajes
   y ajusta su dificultad.
5. Vuelve a la pantalla de creación y pulsa **Fight**.

Los menús del juego están en inglés y alemán; no trae español. En
los menús, el stick derecho mueve el cursor y su clic hace clic
exacto donde esté el cursor. **A** confirma y **B** vuelve.

### Controles en partida

- Stick izquierdo: moverse.
- Stick derecho: mirar.
- **R2**: disparar.
- **A**: saltar.
- **B**: usar o acción.
- **Y**: zoom.
- **L1/R1**: cambiar de arma.
- **X**: soltar cartucho.
- **L2**: agacharse.
- Clic del stick izquierdo: esprintar.
- Clic del stick derecho: tercera persona.
- Cruceta: ayuda, siguiente canción y cambiar de arma.
- **Start**: menú.
- **Select**: marcador.

Puedes cambiar tu nombre, personaje y aspecto en
**Setup → Player**.

## 6. Crear una partida LAN entre consolas

Cada consola debe tener instalado el APK y los datos oficiales
importados. Todas deben estar conectadas a la **misma red Wi-Fi o
al mismo router** y usar la misma versión de los datos, WoP 1.7.0.
No uses una red de invitados si el router tiene activado el
aislamiento entre clientes, porque las consolas no podrán verse
entre sí. Desactiva también la VPN durante la partida.

Una consola hará de anfitriona y las demás se unirán a su partida.
Conviene que el anfitrión sea la consola más potente y que esté
cerca del router, porque su máquina lleva el servidor además de su
propio juego. Si el anfitrión sale de la partida o cierra el juego,
el servidor se cierra y los demás jugadores se desconectan.

### En la consola anfitriona

1. Abre el juego y entra en **Create**.
2. Elige primero el modo de juego. Para una primera prueba,
   **Free For All** es lo más simple.
3. Elige el mapa o la lista de mapas pulsando sobre ellos.
4. Pon un nombre reconocible en **Host Name**, por ejemplo
   `Padman de Smok`, para que los demás identifiquen la partida.
5. Ajusta **Player Slots** con plazas suficientes para todos los
   jugadores humanos y los bots que quieras añadir. Por ejemplo,
   para cuatro personas y cuatro bots hacen falta al menos ocho
   plazas.
6. Deja **Dedicated** en **No** si la persona anfitriona también va
   a jugar en esa consola.

   > **Importante:** no pongas **Dedicated: LAN** si quieres jugar
   > en la consola que crea la partida. Esa opción convierte la
   > máquina en servidor dedicado y no deja jugar en ella. Solo
   > tendría sentido si tuvieras una consola o un PC de sobra
   > actuando únicamente como servidor. **Dedicated: Internet**
   > tampoco hace falta para jugar en casa.
7. Deja **Pure Server** apagado para evitar rechazos por pequeñas
   diferencias de archivos entre consolas. Aun así, todas necesitan
   el mapa elegido y la misma versión de los datos.
8. Si quieres bots, entra en **Select Bots**, elígelos y ajusta la
   dificultad. Recuerda que los bots ocupan plazas de
   **Player Slots**.
9. Vuelve y pulsa **Fight**.
10. Espera a entrar completamente en el mapa. La partida ya estará
    visible para las demás consolas de la red local.

### En las demás consolas

1. Abre el juego y entra en **Join**.
2. En **Servers**, elige **Local**. Esa es la lista de partidas de
   tu red; **Internet** es para servidores públicos.
3. Deja **Game Type** en **All** para que ningún filtro oculte la
   partida.
4. Pulsa **Refresh** y espera unos segundos.
5. Selecciona el nombre que puso el anfitrión en **Host Name**.
6. Pulsa **Fight** para entrar.

Si la partida usa un mapa del MapPack comunitario, cada consola
debe tener instalado ese mismo `.pk3`. Para la primera prueba LAN
es mejor usar un mapa oficial incluido en el paquete 1.7.0.

## 7. Si la partida LAN no aparece

Prueba esto en orden:

1. Comprueba que el anfitrión ya está dentro del mapa, no todavía
   en el menú **Create**.
2. Comprueba que todas las consolas están en la misma Wi-Fi y no en
   una red de invitados con aislamiento de clientes.
3. Desactiva la VPN en todas las consolas.
4. En **Join**, deja **Servers: Local** y **Game Type: All**, y
   pulsa **Refresh** otra vez.
5. Acerca las consolas al router. Para jugar, una red Wi-Fi de
   5 GHz cercana suele ir mejor que una de 2,4 GHz saturada.
6. Reinicia el juego primero en el anfitrión, crea la partida y
   después busca desde las demás consolas.

### Entrar escribiendo la dirección IP

Si la lista **Local** sigue sin enseñar la partida, se puede entrar
a mano:

1. En la consola anfitriona, mira su dirección IP en los ajustes de
   Android, dentro de la conexión Wi-Fi activa. Será algo parecido
   a `192.168.1.50`.
2. En la consola invitada entra en **Join** y pulsa **Specify**.
3. En **Address** escribe la IP del anfitrión.
4. En **Port** deja `27960`, que es el puerto normal del juego.
5. Pulsa **Fight**.

Para escribir la IP puede resultar más cómodo usar la pantalla
táctil y el teclado de Android.

## 8. Problemas frecuentes

### La app dice que faltan los datos

Asegúrate de haber elegido el **WoP 1.7.0 Unified Zip** oficial y
no el instalador de Windows ni un paquete de mapas. Al terminar, la
app debe decir que hay 12 archivos `pk3` listos.

### No hay espacio suficiente

Durante la importación conviven el zip y los datos extraídos. Deja
unos 2,5 GB libres si ambos están en la memoria interna. Cuando el
juego ya arranque, puedes borrar el zip oficial de la consola.

### Entra en la partida pero falta un mapa

Instala el mismo MapPack en todas las consolas o elige un mapa
oficial incluido en WoP 1.7.0. El anfitrión no envía automáticamente
los mapas que falten a los demás jugadores.

### La partida dice que está llena

Aumenta **Player Slots** al crearla o reduce el número de bots.
Las plazas cuentan tanto para personas como para bots.

### Va con tirones en LAN

Elige como anfitriona la consola más potente, acércala al router y
prueba a bajar su resolución a 1280×720 o 960×540 desde la pantalla
inicial de la app. Reducir bots también ayuda, porque el anfitrión
calcula el servidor y los bots además de dibujar su propia partida.

### Algo falla al arrancar

No borres los datos de la app como primer paso. El registro está en:

```text
Android/data/org.padman.android/files/game/wop/qconsole.log
```

Ese archivo ayuda a saber si el problema está en los datos, la
gráfica, el sonido o la red.

## Estado y enlaces

Confirmado jugando en Retroid Pocket 5, incluso a resolución
nativa. El procedimiento LAN usa los menús **Create** y **Join**
del propio juego; la partida entre dos consolas Android y el juego
online público quedan pendientes de confirmar en hardware.

- Descarga oficial de datos: <https://worldofpadman.net/en/download/>
- Web oficial: <https://worldofpadman.net/>
- Código fuente GPLv2:
  <https://github.com/PadWorld-Entertainment/worldofpadman>
- Arte y datos © PadWorld Entertainment, fuera del APK.
