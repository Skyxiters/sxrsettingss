package com.vibe.gfxconfigeditor;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQ_LEGACY_STORAGE = 41;

    private TextView tvAccess;
    private TextView tvPaths;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvAccess = findViewById(R.id.tvAccess);
        tvPaths = findViewById(R.id.tvPaths);
        Button btnAccess = findViewById(R.id.btnAccess);
        Button btnBrowse = findViewById(R.id.btnBrowse);

        btnAccess.setOnClickListener(v -> requestAccess());
        btnBrowse.setOnClickListener(v -> {
            if (FilesHelper.canWriteStorage(this)) {
                startActivity(new Intent(this, BrowseActivity.class));
            } else {
                Toast.makeText(this, R.string.access_denied, Toast.LENGTH_SHORT).show();
                requestAccess();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean ok = FilesHelper.canWriteStorage(this);
        tvAccess.setText(ok ? R.string.access_granted : R.string.access_denied);
        tvAccess.setTextColor(ok ? 0xFF69F0AE : 0xFFFF8A80);

        StringBuilder sb = new StringBuilder();
        sb.append("Lokasi config umum (tergantung game):\n\n");
        sb.append(Environment.getExternalStorageDirectory())
                .append("/Android/data/<nama.paket.game>/files/\n");
        sb.append("…/UnityShadows/  …/Preferences/  dsb.\n\n");
        sb.append("Gunakan 'Buka File Config' untuk menjelajah.");
        tvPaths.setText(sb.toString());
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
        } else {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_LEGACY_STORAGE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        if (requestCode == REQ_LEGACY_STORAGE) refresh();
    }
}
