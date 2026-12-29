# Parches de código — World of Padman Android v1.5

Base: https://github.com/PadWorld-Entertainment/worldofpadman
Commit base: `8da7d0e` (versión 1.7.0).

Aplicar el parche completo sobre un clon limpio en ese commit:

```sh
git clone https://github.com/PadWorld-Entertainment/worldofpadman
cd worldofpadman
git checkout 8da7d0e
git apply ../parche-padman-android-v1.5.patch
```

El parche toca 13 archivos: cliente como librería compartida
Android (`libmain.so`), SDL2 del propio árbol con el NDK, mando
en menús, ARCH arm64, bloques grandes de zona por malloc, arreglo
S3TC/GLES, escalado de resolución en el motor y migas de cgame.
Verificado con `git apply --check --reverse` sobre el árbol que
compiló la v1.5 confirmada en Retroid Pocket 5.

La app Android (importador BYOF, selector de resolución, perfil
equilibrado y binds) va en `../app/` y el empaquetado sin Gradle
en `../build-apk.sh`. El detalle completo está en
`../COMO-SE-HIZO.md`. Sin datos del juego ni clave de firma en
este pack: los pk3 oficiales se importan en la app desde el
paquete WoP 1.7.0 Unified Zip de https://worldofpadman.net/en/download/
