# World of Padman Android v1.1 — cómo se hizo

## Por qué Android (plan B, 2026-12-28)

En la RG40XX H el cliente llegaba a entrar en partida y moría por
pico de memoria (OOM 137) pese a la dieta reforzada de la v1.2
corregida 6. Smok decidió cambiar a Android para jugarlo y
compartirlo en su canal, a tope y sin dieta. No consta APK oficial
de World of Padman; el código es GPLv2 y el arte tiene copyright,
así que datos BYOF fuera del APK con importador dentro.

## Base y compilación

- Base: commit `8da7d0e` (1.7.0) con los parches de la versión
  PortMaster ya aplicados en el árbol copiado a `src/`
  (mando en menús, ARCH arm64, bloques grandes de zona por malloc,
  migas de cgame). Parche completo sobre la base:
  `parche-padman-android-v1.0.patch`, verificado en reversa.
- Cambios Android propios: cliente como librería compartida
  `libmain.so` en vez de ejecutable, SDL2 del propio árbol
  (`libs/SDL2`, 2.30.9) compilado con el NDK en vez de pkg-config,
  `SDL_main` renombrado vía `SDL_main.h`, sin Mumble (shm_open no
  existe en bionic), sin backtrace execinfo, sin marca de poca
  memoria, y el recorte de imágenes NoMip de la RG subido de 512 a
  8192 px (a tope: fondos 4096×2048 enteros).
- NDK 27.3.13750724, ABI arm64-v8a, plataforma android-24,
  Release, renderer OpenGL2 estático (`USE_RENDERER_DLOPEN=OFF`),
  OpenAL y curl en dlopen (audio SDL de serie), servidor dedicado
  fuera, tests fuera, `H700_NO_QVM=ON`.
- Los shaders GLSL generados (`*_vp.c`/`*_fp.c`) se reutilizaron de
  la compilación H700: la herramienta generadora no corre cruzada.
- Módulos en bytecode QVM interpretado (`vm_game/cgame/ui 1`) desde
  `wop_vm_1.7.0.pk3` oficial: cargar `.so` desde la carpeta de
  datos lo bloquea Android moderno y en Snapdragon el intérprete
  sobra. Esto además evita el segfault de cgame nativo visto en RG.
- Empaquetado manual sin Gradle (`build-apk.sh`): aapt2, javac, d8,
  zipalign y apksigner con clave debug propia. Java SDLActivity del
  SDL2 del árbol, para que coincida con la librería compilada.
- Resultado: APK 4,3 MB, solo `libmain.so` + `libSDL2.so` arm64,
  sin pk3 ni datos. `libmain.so` exporta `SDL_main` y solo pide
  librerías del sistema Android más libSDL2.

## App e importador BYOF

- Paquete `org.padman.android`, minSdk 24, targetSdk 34, GLES 3.0.
- `LauncherActivity`: si faltan datos, explica la descarga oficial
  y ofrece importar el zip con el selector del sistema; extrae solo
  `wop/*.pk3` y `wop/*.cfg` a
  `Android/data/org.padman.android/files/game/wop/` con progreso,
  vía archivo temporal y renombrado. Verifica ≥10 pk3 y
  `wop_vm_1.7.0.pk3`. También acepta copia manual en esa carpeta.
  Espacio necesario: unos 1,3 GB libres.
- Configuración a tope sembrada una sola vez en `wopconfig.cfg`:
  1920×1080, picmip 0, texturas/color completos, HDR, postproceso,
  SSAO, normal/specular/parallax/PBR, sombras de sol 2048, MSAA x4,
  anisotrópico x8, com_maxfps 120, hunk 512, zona 256, sonido
  precargado, bots 7, nombre Smok y binds de doble stick iguales a
  la RG (A física salta: en Retroid es el botón bajo el pulgar).
- `PadmanActivity`: SDLActivity, argumentos `fs_basepath` y
  `fs_homepath` a la carpeta de datos, `vm_* 1`, `sv_pure 0`,
  `logfile 2` (log en `game/wop/qconsole.log`), HOME a la carpeta
  de datos y teclado en pantalla desactivado.
- Actualizar el APK encima conserva datos y configuración.

## Estado y límites honestos

- Sin probar en hardware real: ni Retroid ni Ayaneo 4:3. En el host
  solo compilación, enlace, firma y contenido del APK verificados.
- Online sin probar jugando; permiso INTERNET declarado.
- Sin español: menús en inglés/alemán de serie.
- Post NO PUBLICAR hasta confirmación de Smok en su Retroid.
- Si falla: no borrar datos de la app; pasar
  `Android/data/org.padman.android/files/game/wop/qconsole.log`
  entero o `adb logcat -d`, con foto.

## Corrección tras el primer log en Retroid (2026-12-28)

El importador funcionó (12 pk3, 7613 archivos) pero el juego moría
antes del menú: `ERROR: Missing OpenGL ES support for image
'*default' with internal format 0x83F3` (DXT5), señal 6, en Adreno
650 con GLSL ES 3.20. Causa doble, nuestra: el importador extraía
también el `wopconfig.cfg` de escritorio del zip oficial, así que
la siembra a tope nunca corría (el log va a modo 3, 640×480, sin
binds de mando) y ese cfg trae texturas comprimidas; Adreno anuncia
`GL_EXT_texture_compression_s3tc`, el motor activaba S3TC, pero la
ruta de subida GLES de renderergl2 no admite formatos DXT. En la
Mali de la RG la extensión no existe y por eso allí no pasaba.

Arreglo en tres capas, misma v1.0 reemitida con versionCode 2 para
instalar encima conservando los datos importados:

- Código: S3TC nunca se activa bajo GLES (`sdl_glimp.c`),
  `RawImage_GetFormat` fuerza sin compresión en GLES, no se cargan
  DDS en GLES y un formato interno comprimido con fuente RGBA sube
  sin comprimir en vez de ser fatal (`tr_image.c`). Texturas
  completas sin picmip: más RAM, que en Android sobra.
- Importador: ya no extrae `wopconfig.cfg` del zip.
- Migración: marcador `.padman-android-config-v2`; si falta, el cfg
  existente se respalda como `wopconfig.cfg.bak-escritorio` y se
  siembra el nuestro (r_mode -2 = resolución nativa de la pantalla,
  1920×1080 en Retroid; `r_ext_compressed_textures 0`, también
  forzado por argumento). Smok no tiene que reimportar ni
  borrar datos: actualizar el APK y pulsar Jugar.

Verificado en el host: recompilación del cliente arm64, parche en
reversa, APK firmado versionCode 2, solo libmain+libSDL2 y sin
datos. Sin probar aún en hardware: el siguiente log debe decir
modo -2 / 1920×1080 y `...ignoring GL_EXT_texture_compression_s3tc`
o ni mencionarlo, y llegar al menú.


## v1.1: resolución seleccionable e icono (2026-12-28)

Smok confirmó la v1.0 corregida jugable en su Retroid a
1920×1080, en torno a 60 fps con bajones en mapas pesados como la
cocina. El menú gráfico del juego solo ofrece la resolución nativa
detectada y editar `wopconfig.cfg` a mano en `Android/data` le daba
problemas de permisos, así que pidió v1.1 con 1280×720 por defecto,
otras resoluciones seleccionables e icono más chulo.

- Selector en `LauncherActivity` (Spinner): 1280×720 recomendada
  por defecto, 960×540, 1600×900, 1920×1080 y nativa. La elección se
  guarda en SharedPreferences y al pulsar Jugar se aplica sobre
  `wopconfig.cfg` reescribiendo solo `r_mode` (-1 personalizado,
  -2 nativa), `r_customwidth/height` y `r_fullscreen`, conservando
  ajustes y binds. La siembra inicial también nace ya a 1280×720.
  Actualizar encima de la v1.0 no reimporta datos ni resiembra: la
  primera vez con v1.1 arranca a 1280×720 por defecto.
- Escalado: SDL en Android ignora el tamaño de ventana pedido y usa
  la superficie nativa, así que un `r_mode` menor dibujaría en una
  esquina. `PadmanActivity` fija el tamaño de la superficie SDL con
  `SurfaceHolder.setFixedSize(w,h)` antes de que arranque el motor:
  los buffers EGL son de la resolución elegida y el compositor de
  Android escala a pantalla completa. En «nativa» no se fija nada.
  En pantallas 4:3 (Ayaneo) las opciones 16:9 se estirarían: elegir
  «Nativa» allí; sin probar en Ayaneo.
- Icono nuevo: recorte cuadrado de Padman y Padgirl del arte de la
  carátula (antes era la carátula entera encogida e ilegible), en
  mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi y como roundIcon. Vista previa en
  `icon-padman-v11.png`; portada `cover-padman-android-v11.png`.
- Solo cambia la parte Java: `libmain.so`/`libSDL2.so` son los mismos
  de la v1.0 corregida. versionCode 3, versionName 1.1, APK 2,1 MB,
  SHA-256 `3c61391cd016dc51113e3a657d99cd680fd5652f93bba9037ce6b48a9d06651a`.
- Sin probar en hardware esta v1.1 exacta: Smok debe confirmar
  que a 1280×720 llena la pantalla, que el selector cambia de
  verdad y cómo van los fps en la cocina. Post NO PUBLICAR hasta
  entonces. Si falla, log en
  `Android/data/org.padman.android/files/game/wop/qconsole.log`
  (debe decir modo -1, 1280x720) o `adb logcat -d`, sin borrar datos.

## v1.1 corregida: la imagen quedaba pequeña, escalado en el motor (2026-12-28)

Smok probó la v1.1 en la Retroid y la pantalla se quedaba en
pequeño, sin escalar. Causa: `SurfaceHolder.setFixedSize(1280,720)`
no hace que el compositor escale el buffer a la vista; la propia
`SurfaceView` se mide a ese tamaño fijo (`onMeasure` usa el tamaño
pedido), así que la vista entera encogía. Lección: setFixedSize
fija el tamaño de la superficie y de la vista, no es un escalador.

Arreglo en la misma v1.1, versionCode 4 para instalar encima
conservando datos y configuración:

- Java: fuera `setFixedSize`; la superficie SDL queda a resolución
  nativa de la pantalla (1920×1080 en Retroid), como en la v1.0
  que ya llenaba la pantalla.
- Motor (`sdl_glimp.c`, solo `__ANDROID__`): el renderer sigue
  dibujando a `r_mode`/`r_customwidth`×`r_customheight`
  (1280×720 por defecto) y en `GLimp_EndFrame`, antes de
  `SDL_GL_SwapWindow`, `GLimp_AndroidUpscale` copia el frame a una
  textura intermedia RGBA8 y lo blitea con `glBlitFramebuffer` y
  filtro lineal a todo el drawable
  (`SDL_GL_GetDrawableSize`). Primer blit NEAREST por si el
  framebuffer por defecto es multisample (MSAA x4 sembrado: GLES
  exige resolver sin lineal). Se restauran bindings de
  framebuffer/textura y el scissor test para no desincronizar la
  caché de estado del renderer. Si drawable == tamaño de
  renderizado (nativa) no se hace nada. Log una vez:
  `Android upscale: render 1280x720 -> pantalla 1920x1080`.
  Las funciones de framebuffer se cargan con
  `SDL_GL_GetProcAddress` porque la ruta GLES de
  `tr_extensions.c` no carga las procs ARB de FBO (de hecho en
  GLES `framebufferObject` queda desactivado y se renderiza
  directo al framebuffer por defecto).
- Coste: un pase de blit a pantalla completa en GPU por frame; el
  renderizado de la escena sigue a 1280×720 (44 % de los píxeles
  de 1080p), que era el objetivo para estabilizar los 60 fps en
  la cocina.

Verificado en el host: recompilación arm64 de `libmain.so`
(target `wop`), APK firmado versionCode 4 / versionName 1.1,
2,1 MB, SHA-256
`007d09a87c8178d0c3e3d57b9fcada02e8b1b1ffe9af63e1ac9b040246b2c37d`,
solo libmain+libSDL2 y sin datos. Sin probar aún en hardware:
Smok debe confirmar que ahora llena la pantalla a 1280×720 y
cómo van los fps en la cocina. Si fallara, log en
`Android/data/org.padman.android/files/game/wop/qconsole.log`
(debe decir `Android upscale: render 1280x720 -> pantalla
1920x1080`), sin borrar datos. Post NO PUBLICAR hasta entonces.

## v1.1 corregida 2: errores a 720p y perfil equilibrado (2026-12-28)

Smok confirmó que la v1.1 corregida llena la pantalla, pero a
1280×720 salían errores gráficos que no salían a 1920×1080, y en
la alta el juego bajaba a unos 45 fps en mapas pesados. Su log
(`qconsole-d4ce7177.log`) era de la partida en alta: modo -1
1920×1080, sin línea de upscale, 12 pk3, Adreno 650 GLES 3.2,
sesión limpia sin crash. Dato clave del código: en GLES la ruta
de extensiones deja `framebufferObject` desactivado, así que HDR,
postproceso, SSAO y sombras de sol sembrados nunca estuvieron
activos; el coste real era MSAA x4 sobre el framebuffer por
defecto, parallax/PBR/cube/genNormalMaps (activados por nosotros
sobre los defaults), `r_dlightMode 2` (luces por píxel),
`cg_shadows 3`, anisotrópico x8, picmip 0 y límite de 120 fps.

Arreglo en la misma v1.1, versionCode 5, instalable encima
conservando datos, configuración y binds:

- Escalado (`sdl_glimp.c`): la textura intermedia pasa de RGBA8 a
  RGB8 sin alfa. El frame del juego puede llevar alfa no opaco y
  al blitearlo al framebuffer por defecto el compositor de
  Android lo mezcla con negro; sin canal alfa en origen el
  destino queda opaco por especificación. Además se comprueba
  `glCheckFramebufferStatus` antes de usar el FBO intermedio, se
  restaura también el viewport y el log de upscale se repite
  tras un cambio de contexto.
- Perfil equilibrado por migración única (marcador
  `.padman-android-config-v3` en `LauncherActivity`): MSAA 0,
  anisotrópico x4, HDR/postproceso/toneMap/autoExposure/
  depthPrepass/SSAO 0, parallax/cube/PBR/genNormalMaps/
  drawSunRays/sunlightMode/sunShadows 0, shadowMapSize 1024,
  `r_dlightMode 0`, `cg_shadows 1`, `cg_brassTime 1000`,
  `com_maxfps 60` y `r_swapInterval 1`. Se conservan texturas
  completas sin picmip, normal/specular/deluxe mapping (defaults
  del renderer), detalle, flares y todos los binds. Las
  instalaciones nuevas siembran ya este perfil.

Verificado en el host: recompilación arm64 de `libmain.so`,
parche completo verificado en reversa, APK firmado versionCode 5
/ versionName 1.1, 2,1 MB, SHA-256
`1dd9be12f45ee028546fc03922b984b16bfa53f404d65504e513eb303079ef6f`,
solo libmain+libSDL2 y sin datos. Sin probar aún en hardware:
Smok debe confirmar que a 1280×720 ya no hay errores
gráficos, que llena la pantalla y que la cocina/jardín se quedan
en 60 sin bajones a 45. Si fallara, log en
`Android/data/org.padman.android/files/game/wop/qconsole.log` de
esa partida en baja (debe decir `Android upscale: render
1280x720 -> pantalla 1920x1080`), con foto y sin borrar datos.
Post NO PUBLICAR hasta entonces.

## v1.5: cierre con perfil equilibrado confirmado (2026-12-28)

Smok probó la v1.1 corregida 2 y confirmó que el juego ha
mejorado mucho incluso a resolución nativa de la Retroid
(1920×1080), donde antes bajaba a unos 45 fps en mapas pesados.
Pidió que, por todos los cambios acumulados (importador BYOF,
arreglo S3TC/GLES, selector de resolución con escalado en el
motor, icono nuevo y perfil equilibrado), la versión de cierre
fuera la v1.5, con post de Telegram con mimo y pack git.

Qué se quitó exactamente en el perfil equilibrado, frente al
perfil «a tope» sembrado al principio:

- MSAA x4 sobre el framebuffer por defecto: fuera.
- Parallax mapping, PBR, cubemaps y mapas de normales generados
  (`r_parallaxMapping`, `r_pbr`, `r_cubeMapping`,
  `r_genNormalMaps`), activados por nosotros sobre los defaults
  del renderer: fuera.
- Rayos de sol y sombras de sol (`r_drawSunRays`,
  `r_sunlightMode`, `r_sunShadows`): fuera; mapas de sombra
  internos a 1024.
- Luces dinámicas por píxel (`r_dlightMode 2`): vuelve al modo
  clásico 0.
- Sombras de jugador complejas (`cg_shadows 3`): quedan las
  simples, 1. Casquillos (`cg_brassTime`) a 1000.
- Anisotrópico x8: queda x4.
- Límite de 120 fps: queda 60 con vsync (`com_maxfps 60`,
  `r_swapInterval 1`), que es lo que la pantalla enseña.
- HDR, postproceso, SSAO, tone mapping, autoexposición y depth
  prepass: apagados en configuración, aunque en la ruta GLES
  `framebufferObject` queda desactivado y nunca estuvieron
  activos de verdad en la Retroid.

Se conservan las texturas completas sin picmip (picmip 0), el
normal, specular y deluxe mapping que son los valores por
defecto del renderer OpenGL2, las texturas de detalle y los
flares. Por eso el juego se sigue viendo bien y a la vez va
mucho más fluido, también a resolución nativa: el coste que se
quitó era por píxel, y a 1920×1080 hay 2,07 millones de píxeles
por frame pagándolo.

La v1.5 es el mismo código que la v1.1 corregida 2, reemitido
con versionName 1.5 y versionCode 15 para instalar encima
conservando datos importados, configuración y binds. APK
2,1 MB, SHA-256
`60c5099174e301c7fe81367232816bf620e70ae3e041e41b693f39cd8083e4db`,
solo `libmain.so` + `libSDL2.so` arm64 y sin datos del juego.
Portada `cover-padman-android-v15.png` verificada visualmente.
Parche completo sobre el commit base `8da7d0e`:
`parche-padman-android-v1.5.patch` (13 archivos), verificado con
`git apply --check --reverse`. Post SE PUEDE PUBLICAR, con la
honestidad de siempre: online jugando y Ayaneo 4:3 sin probar.


## v1.5 corregida: agacharse con L2 (2026-12-29)

Tras publicar la v1.5, Smok detectó que agacharse no funcionaba y
pasó un APK corregido con el mismo versionName 1.5 y
versionCode 16, para instalar encima conservando datos. Cambian
`classes.dex` (configuración sembrada v4; texto interno «controles
X/Y/L2 v1.5 corregidos») y el manifiesto; `libmain.so` y
`libSDL2.so` son idénticos a la v1.5 inicial y la firma es la
misma, así que no se saneó ni reempaquetó el APK para no romperla.
Tamaño 2.167.805 bytes, MD5 `e3bf73e9ba7d214fd74a63d22b643516`, SHA-256 `6585052d048bd857bad65d3bb55162178d06f04e54988513d6f781de38e7611b`.
Sustituye al APK inicial en canal y release v1.5; el código fuente
de esta corrección queda pendiente de incorporarse al repo cuando
llegue el pack correspondiente.
