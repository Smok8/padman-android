package org.padman.android;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Importador BYOF: los datos oficiales de World of Padman (arte con
 * copyright de PadWorld Entertainment) nunca van dentro del APK.
 * El usuario elige su wop-1.7.0-unified.zip oficial y solo se
 * extraen los wop/*.pk3 y wop/*.cfg a Android/data/<pkg>/files/game/wop/.
 * Tambien vale copiar los pk3 a mano en esa carpeta y pulsar Jugar.
 */
public class LauncherActivity extends Activity {
    private static final String TAG = "PadmanLauncher";
    private static final int PICK_ZIP = 42;
    private TextView status;
    private ProgressBar progress;
    private Button playButton;
    private Spinner resolutionSpinner;
    private volatile boolean working;

    // Resoluciones de renderizado seleccionables en la pantalla
    // inicial. El menu del juego solo ofrece la nativa de la
    // pantalla (1920x1080 en Retroid), que en mapas pesados como
    // la cocina da bajones; por defecto 1280x720, que se escala a
    // pantalla completa. 0x0 = nativa.
    private static final String[] RES_LABELS = {
            "1280 x 720 (recomendada)",
            "960 x 540 (mas fluida)",
            "1600 x 900",
            "1920 x 1080 (nativa Retroid)",
            "Nativa de la pantalla",
    };
    private static final int[][] RES_VALUES = {
            {1280, 720}, {960, 540}, {1600, 900}, {1920, 1080}, {0, 0},
    };
    private static final String PREFS = "padman";
    private static final String PREF_RES = "resolutionIndex";

    static File gameDir(Activity a) {
        return new File(a.getExternalFilesDir(null), "game");
    }
    static File wopDir(Activity a) {
        return new File(gameDir(a), "wop");
    }
    static int pk3Count(Activity a) {
        File[] f = wopDir(a).listFiles((d, n) -> n.toLowerCase().endsWith(".pk3"));
        return f == null ? 0 : f.length;
    }
    static boolean dataReady(Activity a) {
        return pk3Count(a) >= 10
                && new File(wopDir(a), "wop_vm_1.7.0.pk3").exists();
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(pad, pad, pad, pad);
        layout.setBackgroundColor(Color.BLACK);

        TextView title = new TextView(this);
        title.setText("World of Padman");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, pad / 2, 0, pad / 2);
        layout.addView(status);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(1000);
        progress.setVisibility(View.GONE);
        layout.addView(progress, new LinearLayout.LayoutParams(-1, -2));

        Button importButton = new Button(this);
        importButton.setText("Importar wop-1.7.0-unified.zip oficial");
        importButton.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/zip");
            startActivityForResult(i, PICK_ZIP);
        });
        layout.addView(importButton);

        TextView resLabel = new TextView(this);
        resLabel.setText("Resolucion de renderizado (se aplica al pulsar Jugar):");
        resLabel.setTextColor(Color.WHITE);
        resLabel.setTextSize(16);
        resLabel.setGravity(Gravity.CENTER);
        resLabel.setPadding(0, pad / 2, 0, 0);
        layout.addView(resLabel);

        resolutionSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, RES_LABELS) {
            @Override public View getView(int pos, View convert, android.view.ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convert, parent);
                tv.setTextColor(Color.WHITE);
                tv.setGravity(Gravity.CENTER);
                tv.setTextSize(18);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        resolutionSpinner.setAdapter(adapter);
        int saved = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(PREF_RES, 0);
        if (saved < 0 || saved >= RES_VALUES.length) saved = 0;
        resolutionSpinner.setSelection(saved);
        resolutionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putInt(PREF_RES, pos).apply();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        layout.addView(resolutionSpinner);

        playButton = new Button(this);
        playButton.setText("Jugar");
        playButton.setOnClickListener(v -> launch());
        layout.addView(playButton);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);
        refresh();
    }

    private void refresh() {
        int n = pk3Count(this);
        if (dataReady(this)) {
            status.setText("Datos oficiales listos (" + n + " pk3).\n"
                    + "Perfil equilibrado: texturas completas, efectos\n"
                    + "ajustados para 60 fps estables, bots y online.\n"
                    + "Elige resolucion y pulsa Jugar.");
            playButton.setEnabled(true);
        } else {
            status.setText("Faltan los datos oficiales del juego (BYOF).\n\n"
                    + "1. Descarga gratis el paquete oficial WoP 1.7.0 Unified Zip\n"
                    + "   desde worldofpadman.net/en/download/\n"
                    + "2. Pulsa Importar y elige ese zip (ocupa unos 1,2 GB;\n"
                    + "   hacen falta unos 1,3 GB libres).\n"
                    + "   Solo se extraen los wop/*.pk3; el zip original no se toca.\n\n"
                    + "O copia a mano los wop_*.pk3 en:\n"
                    + wopDir(this).getAbsolutePath() + "\n"
                    + "y vuelve aqui. Ahora mismo hay " + n + " pk3.");
            playButton.setEnabled(false);
        }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != PICK_ZIP || res != RESULT_OK || data == null || working) return;
        Uri uri = data.getData();
        if (uri == null) return;
        working = true;
        progress.setVisibility(View.VISIBLE);
        progress.setIndeterminate(true);
        status.setText("Importando datos oficiales, no cierres la app…");
        new Thread(() -> {
            String error = null;
            int extracted = 0;
            try {
                File dir = wopDir(this);
                if (!dir.exists() && !dir.mkdirs()) throw new Exception("no se pudo crear " + dir);
                try (InputStream in = getContentResolver().openInputStream(uri);
                     ZipInputStream zip = new ZipInputStream(new BufferedInputStream(in))) {
                    ZipEntry e;
                    byte[] buf = new byte[1 << 16];
                    while ((e = zip.getNextEntry()) != null) {
                        String name = e.getName().replace('\\', '/');
                        String base = name.substring(name.lastIndexOf('/') + 1);
                        // wopconfig.cfg del zip es config de escritorio
                        // (r_mode 3 640x480, texturas comprimidas S3TC que
                        // matan el renderer GLES en Adreno, sin binds de
                        // mando): no se extrae, la siembra la nuestra.
                        boolean wanted = name.startsWith("wop/")
                                && !base.equalsIgnoreCase("wopconfig.cfg")
                                && (base.toLowerCase().endsWith(".pk3")
                                    || base.toLowerCase().endsWith(".cfg"));
                        if (!wanted || e.isDirectory()) continue;
                        File out = new File(dir, base);
                        File tmp = new File(dir, base + ".tmp");
                        long done = 0;
                        try (OutputStream os = new BufferedOutputStream(new FileOutputStream(tmp))) {
                            int r;
                            while ((r = zip.read(buf)) > 0) { os.write(buf, 0, r); done += r; }
                        }
                        if (out.exists()) out.delete();
                        if (!tmp.renameTo(out)) throw new Exception("no se pudo guardar " + base);
                        extracted++;
                        final String msg = "Importando " + base + " (" + extracted + ")…";
                        runOnUiThread(() -> status.setText(msg));
                        Log.i(TAG, "extraido " + base + " " + done + " bytes");
                    }
                }
                if (!dataReady(this)) {
                    error = "Ese zip no parece el paquete oficial 1.7.0: "
                            + "solo salieron " + extracted + " archivos de wop/.";
                }
            } catch (Exception ex) {
                Log.e(TAG, "importacion fallida", ex);
                error = "Importacion fallida: " + ex.getMessage();
            }
            final String err = error;
            runOnUiThread(() -> {
                working = false;
                progress.setVisibility(View.GONE);
                if (err != null) status.setText(err);
                refresh();
                if (err != null) status.setText(err + "\n\n" + status.getText());
            });
        }, "padman-import").start();
    }

    private int[] selectedResolution() {
        int idx = resolutionSpinner != null
                ? resolutionSpinner.getSelectedItemPosition() : 0;
        if (idx < 0 || idx >= RES_VALUES.length) idx = 0;
        return RES_VALUES[idx];
    }

    private void launch() {
        seedConfig();
        int[] res = selectedResolution();
        applyResolution(res[0], res[1]);
        Intent i = new Intent(this, PadmanActivity.class);
        i.putExtra(PadmanActivity.EXTRA_GAME_DIR, gameDir(this).getAbsolutePath());
        i.putExtra(PadmanActivity.EXTRA_WIDTH, res[0]);
        i.putExtra(PadmanActivity.EXTRA_HEIGHT, res[1]);
        startActivity(i);
        finish();
    }

    /**
     * Aplica la resolucion elegida sobre wopconfig.cfg conservando
     * el resto de ajustes y binds. Se hace en cada arranque desde
     * la app porque el menu del juego solo ofrece la nativa y el
     * archivo en Android/data no siempre se puede editar a mano
     * por permisos. r_mode -1 = tamano personalizado; 0x0 = nativa
     * (r_mode -2).
     */
    private void applyResolution(int width, int height) {
        try {
            File cfg = new File(wopDir(this), "wopconfig.cfg");
            String text = "";
            if (cfg.exists()) {
                byte[] data = new byte[(int) cfg.length()];
                try (InputStream in = new FileInputStream(cfg)) {
                    int off = 0, r;
                    while (off < data.length
                            && (r = in.read(data, off, data.length - off)) > 0) off += r;
                }
                text = new String(data, "UTF-8");
            }
            int mode = (width > 0 && height > 0) ? -1 : -2;
            int cw = width > 0 ? width : getResources().getDisplayMetrics().widthPixels;
            int ch = height > 0 ? height : getResources().getDisplayMetrics().heightPixels;
            text = setCvar(text, "r_mode", mode);
            text = setCvar(text, "r_customwidth", cw);
            text = setCvar(text, "r_customheight", ch);
            text = setCvar(text, "r_fullscreen", 1);
            try (OutputStream os = new FileOutputStream(cfg)) {
                os.write(text.getBytes("UTF-8"));
            }
            Log.i(TAG, "resolucion aplicada: r_mode=" + mode + " " + cw + "x" + ch);
        } catch (Exception e) {
            Log.w(TAG, "no se pudo aplicar resolucion: " + e.getMessage());
        }
    }

    private static String setCvar(String text, String name, int value) {
        String line = "seta " + name + " \"" + value + "\"";
        String replaced = text.replaceAll(
                "(?m)^seta\\s+" + name + "\\s+\"[^\"]*\"", line);
        if (replaced.equals(text) && !text.contains("seta " + name + " ")) {
            if (!text.isEmpty() && !text.endsWith("\n")) text += "\n";
            text += line + "\n";
            return text;
        }
        return replaced;
    }

    private static String readText(File f) throws Exception {
        byte[] data = new byte[(int) f.length()];
        try (InputStream in = new FileInputStream(f)) {
            int off = 0, r;
            while (off < data.length
                    && (r = in.read(data, off, data.length - off)) > 0) off += r;
        }
        return new String(data, "UTF-8");
    }

    /**
     * Configuracion equilibrada sembrada una sola vez; luego manda el juego.
     * Migracion v1.0 corregida: la primera version extraia el
     * wopconfig.cfg de escritorio del zip oficial, asi que la siembra
     * nunca corria (640x480, S3TC fatal en Adreno, sin binds). Si no
     * hay marcador, se respalda ese cfg y se siembra el nuestro.
     */
    private void seedConfig() {
        try {
            File cfg = new File(wopDir(this), "wopconfig.cfg");
            File marker = new File(wopDir(this), ".padman-android-config-v2");
            File markerV3 = new File(wopDir(this), ".padman-android-config-v3");
            if (marker.exists()) {
                // Migracion v1.1 equilibrada: el perfil "a tope"
                // sembrado (MSAA x4, parallax/PBR/cube, luces
                // dinamicas por pixel, sombras de proyeccion,
                // 120 fps) daba bajones a 45 en la Adreno 650.
                // Se aplican solo los cvars graficos, conservando
                // binds, nombre y resto de ajustes, una sola vez.
                if (!markerV3.exists() && cfg.exists()) {
                    String text = readText(cfg);
                    String[][] balanced = {
                        {"r_ext_multisample", "0"}, {"r_ext_max_anisotropy", "4"},
                        {"r_hdr", "0"}, {"r_postProcess", "0"}, {"r_toneMap", "0"},
                        {"r_autoExposure", "0"}, {"r_depthPrepass", "0"},
                        {"r_ssao", "0"}, {"r_parallaxMapping", "0"},
                        {"r_cubeMapping", "0"}, {"r_pbr", "0"},
                        {"r_genNormalMaps", "0"}, {"r_drawSunRays", "0"},
                        {"r_sunlightMode", "0"}, {"r_sunShadows", "0"},
                        {"r_shadowMapSize", "1024"}, {"r_dlightMode", "0"},
                        {"cg_shadows", "1"}, {"cg_brassTime", "1000"},
                        {"com_maxfps", "60"}, {"r_swapInterval", "1"},
                    };
                    for (String[] kv : balanced) {
                        text = setCvar(text, kv[0],
                                Integer.parseInt(kv[1]));
                    }
                    try (OutputStream os = new FileOutputStream(cfg)) {
                        os.write(text.getBytes("UTF-8"));
                    }
                    Log.i(TAG, "perfil equilibrado v1.1 aplicado");
                }
                if (!markerV3.exists()) {
                    try (OutputStream os = new FileOutputStream(markerV3)) {
                        os.write("v3\n".getBytes("UTF-8"));
                    }
                }
                return;
            }
            if (cfg.exists()) {
                File bak = new File(wopDir(this), "wopconfig.cfg.bak-escritorio");
                if (!bak.exists()) cfg.renameTo(bak); else cfg.delete();
            }
            String s =
                "seta name \"Smok\"\n"
                + "seta r_mode \"-1\"\nseta r_customwidth \"1280\"\nseta r_customheight \"720\"\n"
                + "seta r_fullscreen \"1\"\nseta r_preferOpenGLES \"1\"\n"
                + "seta r_picmip \"0\"\nseta r_texturebits \"0\"\nseta r_colorbits \"0\"\n"
                + "seta r_depthbits \"24\"\nseta r_subdivisions \"4\"\nseta r_lodscale \"5\"\n"
                + "seta r_ext_compressed_textures \"0\"\n"
                + "seta r_ext_texture_filter_anisotropic \"1\"\nseta r_ext_max_anisotropy \"4\"\n"
                + "seta r_ext_multisample \"0\"\nseta r_dynamiclight \"1\"\nseta r_fastSky \"0\"\n"
                + "seta r_detailtextures \"1\"\nseta r_hdr \"0\"\nseta r_postProcess \"0\"\n"
                + "seta r_toneMap \"0\"\nseta r_autoExposure \"0\"\nseta r_depthPrepass \"0\"\n"
                + "seta r_ssao \"0\"\nseta r_normalMapping \"1\"\nseta r_specularMapping \"1\"\n"
                + "seta r_deluxeMapping \"1\"\nseta r_parallaxMapping \"0\"\nseta r_cubeMapping \"0\"\n"
                + "seta r_pbr \"0\"\nseta r_genNormalMaps \"0\"\nseta r_drawSunRays \"0\"\n"
                + "seta r_sunlightMode \"0\"\nseta r_sunShadows \"0\"\nseta r_shadowMapSize \"1024\"\n"
                + "seta r_dlightMode \"0\"\nseta r_flares \"1\"\nseta r_vertexLight \"0\"\n"
                + "seta r_texturemode \"GL_LINEAR_MIPMAP_LINEAR\"\n"
                + "seta cg_shadows \"1\"\nseta cg_brassTime \"1000\"\nseta cg_fov \"90\"\n"
                + "seta com_maxfps \"60\"\nseta r_swapInterval \"1\"\nseta com_hunkmegs \"512\"\nseta com_zoneMegs \"256\"\n"
                + "seta com_soundMegs \"64\"\nseta s_alSources \"128\"\nseta s_alPrecache \"1\"\n"
                + "seta cg_deferPlayers \"0\"\nseta cg_draw3dIcons \"1\"\nseta cl_run \"1\"\n"
                + "seta in_joystick \"1\"\nseta in_joystickUseAnalog \"1\"\nseta joy_threshold \"0.18\"\n"
                + "seta j_forward \"-0.004\"\nseta j_side \"0.004\"\n"
                + "seta j_yaw \"-0.006\"\nseta j_pitch \"0.005\"\n"
                + "seta j_forward_axis \"1\"\nseta j_side_axis \"0\"\n"
                + "seta j_yaw_axis \"2\"\nseta j_pitch_axis \"3\"\n"
                + "seta bot_enable \"1\"\nseta bot_minplayers \"7\"\nseta g_spSkill \"2\"\n"
                + "seta sv_maxclients \"16\"\nseta sv_pure \"0\"\n"
                + "bind PAD0_LEFTSTICK_UP \"+forward\"\nbind PAD0_LEFTSTICK_DOWN \"+back\"\n"
                + "bind PAD0_LEFTSTICK_LEFT \"+moveleft\"\nbind PAD0_LEFTSTICK_RIGHT \"+moveright\"\n"
                + "bind PAD0_RIGHTSTICK_LEFT \"+left\"\nbind PAD0_RIGHTSTICK_RIGHT \"+right\"\n"
                + "bind PAD0_RIGHTSTICK_UP \"+lookup\"\nbind PAD0_RIGHTSTICK_DOWN \"+lookdown\"\n"
                + "bind PAD0_A \"+moveup\"\nbind PAD0_B \"+button2\"\n"
                + "bind PAD0_X \"dropCartridge\"\nbind PAD0_Y \"+zoom\"\n"
                + "bind PAD0_LEFTSHOULDER \"weapprev\"\nbind PAD0_RIGHTSHOULDER \"weapnext\"\n"
                + "bind PAD0_LEFTTRIGGER \"+movedown\"\nbind PAD0_RIGHTTRIGGER \"+attack\"\n"
                + "bind PAD0_LEFTSTICK_CLICK \"+speed\"\n"
                + "bind PAD0_RIGHTSTICK_CLICK \"toggle cg_thirdPerson\"\n"
                + "bind PAD0_DPAD_UP \"ui_help gametype\"\nbind PAD0_DPAD_DOWN \"wop_nextsong\"\n"
                + "bind PAD0_DPAD_LEFT \"weapprev\"\nbind PAD0_DPAD_RIGHT \"weapnext\"\n"
                + "bind PAD0_START \"togglemenu\"\nbind PAD0_BACK \"+scores\"\n";
            try (OutputStream os = new FileOutputStream(cfg)) {
                os.write(s.getBytes("UTF-8"));
            }
            try (OutputStream os = new FileOutputStream(marker)) {
                os.write("v2\n".getBytes("UTF-8"));
            }
            try (OutputStream os = new FileOutputStream(markerV3)) {
                os.write("v3\n".getBytes("UTF-8"));
            }
            Log.i(TAG, "config equilibrada sembrada en " + cfg);
        } catch (Exception e) {
            Log.w(TAG, "no se pudo sembrar config: " + e.getMessage());
        }
    }
}
