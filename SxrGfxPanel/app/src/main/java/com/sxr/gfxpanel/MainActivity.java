package com.sxr.gfxpanel;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {

    private static final int REQ_LEGACY_STORAGE = 41;

    private ViewFlipper flipper;
    private TextView tvAccess;
    private Spinner spGame;
    private String quality = null;
    private String fps = null;
    private String sensiPreset = null;

    private static final Map<String, String> GAMES = new LinkedHashMap<>();
    static {
        GAMES.put("Free Fire", "com.dts.freefireth");
        GAMES.put("Free Fire MAX", "com.dts.freefiremax");
        GAMES.put("PUBG Mobile", "com.tencent.ig");
        GAMES.put("PUBG Mobile KR", "com.pubg.krmobile");
        GAMES.put("Mobile Legends", "com.mobile.legends");
    }

    private static final Map<String, String> SENSI = new LinkedHashMap<>();
    static {
        SENSI.put("CASUAL", "Umum: 90 | Red Dot: 80 | 2x: 75 | 4x: 60 | AWM: 40\nTema: nyaman untuk santai, kontrol mudah.");
        SENSI.put("RANKED", "Umum: 100 | Red Dot: 90 | 2x: 85 | 4x: 70 | AWM: 50\nTema: seimbang untuk aim cepat & stabil.");
        SENSI.put("AGRESIF", "Umum: 120 | Red Dot: 110 | 2x: 100 | 4x: 85 | AWM: 65\nTema: putaran cepat untuk rush/SS klik.");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        flipper = findViewById(R.id.flipper);
        tvAccess = findViewById(R.id.tvAccess);
        spGame = findViewById(R.id.spGame);
        spGame.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new ArrayList<>(GAMES.keySet())));

        setupNav();
        setupGfx();
        setupSensi();
        setupBooster();
        setupConfig();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAccess();
        updateRam();
    }

    private void refreshAccess() {
        boolean ok = FilesHelper.canWriteStorage(this);
        tvAccess.setText(ok ? R.string.access_granted : R.string.access_denied);
        tvAccess.setTextColor(ok ? 0xFF00E676 : 0xFFFF5252);
    }

    private void setupNav() {
        int[] navs = {R.id.navGfx, R.id.navSensi, R.id.navBooster, R.id.navConfig};
        int colorOn = 0xFF00E5FF;
        int colorOff = 0xFF9E9EC0;
        for (int i = 0; i < navs.length; i++) {
            final int idx = i;
            Button b = findViewById(navs[i]);
            b.setOnClickListener(v -> {
                flipper.setDisplayedChild(idx);
                for (int j = 0; j < navs.length; j++) {
                    ((Button) findViewById(navs[j])).setTextColor(j == idx ? colorOn : colorOff);
                }
            });
        }
    }

    private void setupGfx() {
        Button[] qBtns = {findViewById(R.id.btnQSmooth), findViewById(R.id.btnQBalanced),
                findViewById(R.id.btnQHD), findViewById(R.id.btnQUltra)};
        String[] qVals = {"Smooth", "Balanced", "HD", "UltraHD"};
        for (int i = 0; i < qBtns.length; i++) {
            final String val = qVals[i];
            qBtns[i].setOnClickListener(v -> {
                quality = val;
                Toast.makeText(this, "Kualitas: " + val, Toast.LENGTH_SHORT).show();
            });
        }
        Button[] fBtns = {findViewById(R.id.btnFps30), findViewById(R.id.btnFps60),
                findViewById(R.id.btnFps90), findViewById(R.id.btnFps120)};
        String[] fVals = {"30", "60", "90", "120"};
        for (int i = 0; i < fBtns.length; i++) {
            final String val = fVals[i];
            fBtns[i].setOnClickListener(v -> {
                fps = val;
                Toast.makeText(this, "FPS: " + val, Toast.LENGTH_SHORT).show();
            });
        }
        findViewById(R.id.btnApplyGfx).setOnClickListener(v -> applyGfx());
    }

    private void applyGfx() {
        if (quality == null && fps == null) {
            Toast.makeText(this, "Pilih kualitas atau FPS dulu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!FilesHelper.canWriteStorage(this)) {
            requestAccess();
            return;
        }
        String pkg = GAMES.get(spGame.getSelectedItem().toString());
        File gameDir = new File(Environment.getExternalStorageDirectory(),
                "Android/data/" + pkg);
        if (!gameDir.exists()) {
            Toast.makeText(this, "Folder game tidak ditemukan: " + pkg
                    + "\nPastikan game terinstall, atau pakai tab CONFIG untuk file manual.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        setBusy(true);
        new Thread(() -> {
            final int[] changed = new int[2];
            GfxEngine.applyToGameDir(gameDir, quality, fps, changed);
            runOnUiThread(() -> {
                setBusy(false);
                Toast.makeText(this, changed[0] == 0
                                ? "Tidak ada key yang cocok di config. Coba tab CONFIG untuk edit manual."
                                : "Selesai: " + changed[0] + " file diubah, " + changed[1] + " backup dibuat.",
                        Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    private void setBusy(boolean busy) {
        View v = findViewById(R.id.btnApplyGfx);
        v.setEnabled(!busy);
        v.setAlpha(busy ? 0.5f : 1f);
    }

    private void setupSensi() {
        TextView detail = findViewById(R.id.tvSensiDetail);
        detail.setText(SENSI.get("RANKED"));
        View.OnClickListener l = v -> {
            String key = v.getId() == R.id.btnSCasual ? "CASUAL"
                    : v.getId() == R.id.btnSRanked ? "RANKED" : "AGRESIF";
            sensiPreset = key;
            detail.setText(SENSI.get(key));
        };
        findViewById(R.id.btnSCasual).setOnClickListener(l);
        findViewById(R.id.btnSRanked).setOnClickListener(l);
        findViewById(R.id.btnSAgresif).setOnClickListener(l);
        findViewById(R.id.btnCopySensi).setOnClickListener(v -> {
            String text = (sensiPreset == null ? "RANKED" : sensiPreset)
                    + "\n" + detail.getText().toString();
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("SXR Sensi", text));
            Toast.makeText(this, "Sensi disalin ke clipboard", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupBooster() {
        findViewById(R.id.btnBoost).setOnClickListener(v -> {
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            int killed = 0;
            List<ActivityManager.RunningAppProcessInfo> procs = am.getRunningAppProcesses();
            if (procs != null) {
                for (ActivityManager.RunningAppProcessInfo p : procs) {
                    if (!p.processName.equals(getPackageName())) {
                        am.killBackgroundProcesses(p.processName);
                        killed++;
                    }
                }
            }
            updateRam();
            Toast.makeText(this, "Boost selesai: " + killed + " proses background dibersihkan",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void updateRam() {
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long used = mi.totalMem - mi.availMem;
        int pct = (int) (used * 100 / mi.totalMem);
        TextView tv = findViewById(R.id.tvRam);
        ProgressBar pb = findViewById(R.id.pbRam);
        if (tv != null) {
            tv.setText(String.format("RAM TERPAKAI: %s / %s (%d%%)",
                    FilesHelper.humanSize(used), FilesHelper.humanSize(mi.totalMem), pct));
            pb.setProgress(pct);
        }
    }

    private void setupConfig() {
        TextView hint = findViewById(R.id.tvConfigHint);
        StringBuilder sb = new StringBuilder("Lokasi config umum:\n\n");
        for (Map.Entry<String, String> e : GAMES.entrySet()) {
            sb.append(e.getKey()).append(":\n/storage/emulated/0/Android/data/")
                    .append(e.getValue()).append("/\n\n");
        }
        sb.append("Editor punya backup otomatis (.bak) + restore.");
        hint.setText(sb.toString());
        findViewById(R.id.btnBrowse).setOnClickListener(v -> {
            if (FilesHelper.canWriteStorage(this)) {
                startActivity(new Intent(this, BrowseActivity.class));
            } else {
                requestAccess();
            }
        });
    }

    private void requestAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            try {
                startActivity(i);
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
            }
        } else if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_LEGACY_STORAGE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        if (requestCode == REQ_LEGACY_STORAGE) refreshAccess();
    }
}
