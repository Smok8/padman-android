# 🟣 World of Padman v1.5 para Android (BYOF)

| Portada | Captura in-game |
|---|---|
| [![Portada](screenshots/portada.jpg)](screenshots/portada.jpg) | [![Captura in-game](screenshots/gameplay.jpg)](screenshots/gameplay.jpg) |

*Captura in-game de PadKitchen, vía [Snap Store](https://snapcraft.io/worldofpadman); arte © PadWorld Entertainment.*

📥 **Descarga directa:** [padman-v1.5-android.apk](https://github.com/Smok8/padman-android/releases/download/v1.5/padman-v1.5-android.apk) · 2.167.805 bytes · MD5 `e3bf73e9ba7d214fd74a63d22b643516` · SHA-256 `6585052d048bd857bad65d3bb55162178d06f04e54988513d6f781de38e7611b`

APK corregido de la v1.5 (versionCode 16): agacharse con L2 ya funciona; se instala encima conservando datos.

FPS cartoon de PadWorld Entertainment sobre ioquake3, compilado nativo
arm64 para consolas Android tipo Retroid Pocket 5. Perfil equilibrado
(texturas completas sin picmip, anisotrópico x4, efectos ajustados
para 60 fps estables, bots y online) con resolución de renderizado seleccionable en la
pantalla inicial de la app: **1280×720 por defecto** (recomendada),
960×540, 1600×900, 1920×1080 o nativa. Menús en inglés/alemán de
serie; no trae español.

## Instalación

1. Instala `padman-v1.5-android.apk` (2,1 MB, arm64, Android 7+).
   No lleva datos del juego dentro. Actualizar encima de versiones anteriores
   conserva datos importados y configuración.
2. Descarga gratis el paquete oficial **WoP 1.7.0 Unified Zip**
   (unos 1,2 GB) desde https://worldofpadman.net/en/download/
3. Abre la app y pulsa **Importar**: elige ese zip. Solo se extraen
   los `wop/*.pk3` a
   `Android/data/org.padman.android/files/game/wop/`
   (hacen falta unos 1,3 GB libres; el zip original no se toca).
   También vale copiar los `wop_*.pk3` a mano en esa carpeta.
4. Elige resolución (1280×720 por defecto) y pulsa **Jugar**.
   La elección se recuerda y se aplica sobre `wopconfig.cfg` en cada
   arranque, conservando el resto de ajustes y binds; no hace falta
   editar archivos a mano. El menú gráfico del juego solo ofrece la
   resolución nativa de la pantalla, por eso el selector va en la app.

No borres los datos de la app para arreglar un fallo sin leer antes
el log: `Android/data/org.padman.android/files/game/wop/qconsole.log`
(también vale `adb logcat -d`).

Guía completa para compartir, con descarga de datos, instalación,
juego contra bots y creación de partidas LAN entre consolas:
[`GUIA-INSTALACION-Y-LAN.md`](GUIA-INSTALACION-Y-LAN.md).

## Controles (mando físico)

- Stick izquierdo: moverse · Stick derecho: mirar (en menús, cursor)
- A: saltar/confirmar en menús · B: usar/acción y volver en menús
- X: soltar cartucho · Y: zoom
- R2: disparar · L2: agacharse · L1/R1: cambiar arma
- Cruceta: ayuda, siguiente canción y cambiar arma
- Clic stick izquierdo: esprintar · Clic stick derecho: tercera persona
  (en menús, clic exacto donde esté el cursor)
- Start: menú · Select: marcador

## Estado

Confirmado jugando en la Retroid Pocket 5 de Smok. La v1.0 ya
arrancó y se jugó a 1920×1080, en torno a 60 fps con bajones en
mapas pesados como la cocina (`wop_padkitchen`). La v1.5 reúne
todos los cambios posteriores: selector de resolución en la app
(1280×720 por defecto, escalado a pantalla completa en el motor),
icono nuevo con los personajes y perfil equilibrado.

Qué se quitó exactamente en el perfil equilibrado, frente al
perfil «a tope» inicial: MSAA x4, parallax mapping, PBR,
cubemaps, mapas de normales generados, rayos de sol y sombras de
sol, luces dinámicas por píxel (vuelven al modo clásico), sombras
de jugador complejas (quedan las simples), anisotrópico x8 (queda
x4) y límite de 120 fps (queda 60 con vsync). HDR, postproceso,
SSAO, tone mapping, autoexposición y depth prepass también quedan
apagados, aunque en OpenGL ES nunca llegaron a estar activos.
Se conservan las texturas completas sin picmip, el normal,
specular y deluxe mapping de serie, las texturas de detalle y
los flares, así que se sigue viendo bien.

Smok confirmó el 2026-12-28 que con este perfil el juego ha
mejorado mucho incluso a resolución nativa de la Retroid.
Online jugando y Ayaneo 4:3 sin probar (en 4:3 elegir «Nativa»).
