package com.vibe.gfxconfigeditor;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EditorActivity extends Activity {

    public static final String EXTRA_PATH = "path";

    private File file;
    private EditText etContent;
    private AutoCompleteTextView etSearch;
    private TextView tvPath;
    private String original = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        String path = getIntent().getStringExtra(EXTRA_PATH);
        if (path == null) {
            finish();
            return;
        }
        file = new File(path);
        tvPath = findViewById(R.id.tvPath);
        etContent = findViewById(R.id.etContent);
        etSearch = findViewById(R.id.etSearch);
        tvPath.setText(file.getAbsolutePath());

        try {
            original = FilesHelper.readText(file);
            etContent.setText(original);
        } catch (IOException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etContent.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { refreshKeyList(); }
        });

        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            String q = etSearch.getText().toString().trim();
            if (q.isEmpty()) return;
            String text = etContent.getText().toString();
            int idx = text.indexOf(q);
            if (idx < 0) {
                Toast.makeText(this, "Key tidak ditemukan", Toast.LENGTH_SHORT).show();
                return;
            }
            etContent.setSelection(Math.min(idx, text.length()), Math.min(idx + q.length(), text.length()));
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnRestore).setOnClickListener(v -> restore());

        findViewById(R.id.btnFps30).setOnClickListener(v -> applyNumber("FPS", "30"));
        findViewById(R.id.btnFps60).setOnClickListener(v -> applyNumber("FPS", "60"));
        findViewById(R.id.btnFps90).setOnClickListener(v -> applyNumber("FPS", "90"));
        findViewById(R.id.btnFps120).setOnClickListener(v -> applyNumber("FPS", "120"));
        findViewById(R.id.btnSmooth).setOnClickListener(v -> applyQuality("Smooth"));
        findViewById(R.id.btnBalanced).setOnClickListener(v -> applyQuality("Balanced"));
        findViewById(R.id.btnHd).setOnClickListener(v -> applyQuality("HD"));
    }

    private void refreshKeyList() {
        Map<String, String> keys = new LinkedHashMap<>();
        String text = etContent.getText().toString();
        Matcher m = Pattern.compile("(?m)^\\s*([A-Za-z0-9_.-]{2,40})\\s*[=:]{1,2}\\s*\\S+").matcher(text);
        while (m.find()) keys.putIfAbsent(m.group(1), "");
        List<String> suggestions = new ArrayList<>(keys.keySet());
        etSearch.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, suggestions));
        etSearch.setThreshold(1);
    }

    private void applyNumber(String key, String value) {
        String text = etContent.getText().toString();
        Matcher m = Pattern.compile("(?m)^(\\s*" + Pattern.quote(key) + "\\s*[=:]\\s*)(\\d+)(.*)$",
                Pattern.CASE_INSENSITIVE).matcher(text);
        if (m.find()) {
            etContent.setText(m.replaceFirst(Matcher.quoteReplacement(m.group(1) + value + m.group(3))));
            Toast.makeText(this, key + " = " + value, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Key '" + key + "' tidak ditemukan di file ini", Toast.LENGTH_LONG).show();
        }
    }

    private void applyQuality(String value) {
        String text = etContent.getText().toString();
        Matcher m = Pattern.compile("(?m)^(\\s*(?:Quality|Graphics|RenderQuality|Resolution)\\s*[=:]\\s*)(\\S+)(.*)$",
                Pattern.CASE_INSENSITIVE).matcher(text);
        int count = 0;
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + value + m.group(3)));
            count++;
        }
        m.appendTail(sb);
        if (count > 0) {
            etContent.setText(sb.toString());
            Toast.makeText(this, count + " key diubah ke " + value, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Key kualitas tidak ditemukan di file ini", Toast.LENGTH_LONG).show();
        }
    }

    private void save() {
        try {
            FilesHelper.backupFile(file);
            FilesHelper.writeText(file, etContent.getText().toString());
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void restore() {
        try {
            FilesHelper.restoreBackup(file);
            etContent.setText(FilesHelper.readText(file));
            Toast.makeText(this, R.string.restore_done, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, R.string.no_backup, Toast.LENGTH_SHORT).show();
        }
    }
}
