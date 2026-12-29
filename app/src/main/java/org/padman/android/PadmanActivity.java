package org.padman.android;

import android.os.Bundle;
import android.system.Os;
import android.util.Log;

import org.libsdl.app.SDLActivity;

import java.io.File;

/**
 * Juego: SDLActivity + libmain.so (cliente ioquake3/WoP nativo arm64,
 * renderer OpenGL2 sobre GLES). Los modulos van en bytecode QVM
 * interpretado desde el pk3 oficial (vm_* 1): en Snapdragon sobra y
 * evita cargar .so desde la carpeta de datos, que Android bloquea.
 * Log del motor: <game>/wop/qconsole.log (logfile 2).
 */
public class PadmanActivity extends SDLActivity {
    private static final String TAG = "PadmanActivity";
    public static final String EXTRA_GAME_DIR = "org.padman.android.GAME_DIR";
    public static final String EXTRA_WIDTH = "org.padman.android.WIDTH";
    public static final String EXTRA_HEIGHT = "org.padman.android.HEIGHT";
    private String gameDir;

    @Override protected String[] getLibraries() {
        return new String[]{"SDL2", "main"};
    }

    @Override protected String[] getArguments() {
        return new String[]{
                "+set", "fs_basepath", gameDir,
                "+set", "fs_homepath", gameDir,
                "+set", "vm_game", "1",
                "+set", "vm_cgame", "1",
                "+set", "vm_ui", "1",
                "+set", "sv_pure", "0",
                "+set", "logfile", "2",
                "+set", "r_preferOpenGLES", "1",
                // S3TC/DXT no tiene ruta de subida GLES: fatal en Adreno.
                "+set", "r_ext_compressed_textures", "0",
        };
    }

    @Override protected void onCreate(Bundle b) {
        gameDir = getIntent() != null
                ? getIntent().getStringExtra(EXTRA_GAME_DIR) : null;
        if (gameDir == null) {
            gameDir = new File(getExternalFilesDir(null), "game").getAbsolutePath();
        }
        try {
            Os.setenv("HOME", gameDir, true);
            Os.setenv("SDL_ENABLE_SCREEN_KEYBOARD", "0", true);
            Log.i(TAG, "gameDir=" + gameDir);
        } catch (Exception e) {
            Log.w(TAG, "setenv fallo: " + e.getMessage());
        }
        super.onCreate(b);
        // La superficie SDL se queda a resolucion nativa de la
        // pantalla. La resolucion elegida en la pantalla inicial
        // va en wopconfig.cfg (r_mode/r_customwidth/r_customheight)
        // y el motor renderiza a ese tamano y escala el frame a
        // pantalla completa antes de presentarlo
        // (GLimp_AndroidUpscale en sdl_glimp.c). No usar
        // SurfaceHolder.setFixedSize: en hardware se vio que no
        // escala, encoge la propia SurfaceView y la imagen queda
        // pequena sin llenar la pantalla.
        int w = getIntent() != null ? getIntent().getIntExtra(EXTRA_WIDTH, 0) : 0;
        int h = getIntent() != null ? getIntent().getIntExtra(EXTRA_HEIGHT, 0) : 0;
        Log.i(TAG, "renderizado " + (w > 0 ? w + "x" + h : "nativo")
                + ", escalado a pantalla completa en el motor");
    }
}
