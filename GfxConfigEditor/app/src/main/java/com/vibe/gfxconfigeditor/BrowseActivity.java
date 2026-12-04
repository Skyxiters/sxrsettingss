package com.vibe.gfxconfigeditor;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BrowseActivity extends Activity implements AdapterView.OnItemClickListener {

    private File current;
    private TextView breadcrumb;
    private ListView list;

    private static final String ITEM_TITLE = "title";
    private static final String ITEM_SUB = "sub";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse);
        breadcrumb = findViewById(R.id.tvBreadcrumb);
        list = findViewById(R.id.listFiles);
        list.setOnItemClickListener(this);

        File root = new File("/storage/emulated/0");
        if (!root.exists() || !root.canRead()) {
            root = android.os.Environment.getExternalStorageDirectory();
        }
        navigate(root);
    }

    private void navigate(File dir) {
        current = dir;
        breadcrumb.setText(dir.getAbsolutePath());

        List<Map<String, String>> data = new ArrayList<>();
        if (!"/".equals(dir.getAbsolutePath())) {
            Map<String, String> up = new HashMap<>();
            up.put(ITEM_TITLE, "⬆  ..");
            up.put(ITEM_SUB, "");
            data.add(up);
        }
        for (File f : FilesHelper.listDir(dir)) {
            Map<String, String> m = new HashMap<>();
            if (f.isDirectory()) {
                m.put(ITEM_TITLE, "📁  " + f.getName());
                m.put(ITEM_SUB, "");
            } else {
                m.put(ITEM_TITLE, "📄  " + f.getName());
                m.put(ITEM_SUB, FilesHelper.humanSize(f.length()));
            }
            data.add(m);
        }

        SimpleAdapter adapter = new SimpleAdapter(this, data,
                android.R.layout.simple_list_item_2,
                new String[]{ITEM_TITLE, ITEM_SUB},
                new int[]{android.R.id.text1, android.R.id.text2});
        list.setAdapter(adapter);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        boolean isUp = !"/".equals(current.getAbsolutePath()) && position == 0;
        if (isUp) {
            File parentDir = current.getParentFile();
            if (parentDir != null) navigate(parentDir);
            return;
        }
        int offset = "/".equals(current.getAbsolutePath()) ? 0 : 1;
        List<File> entries = FilesHelper.listDir(current);
        if (position - offset >= entries.size()) return;
        File target = entries.get(position - offset);

        if (target.isDirectory()) {
            navigate(target);
        } else {
            Intent i = new Intent(this, EditorActivity.class);
            i.putExtra(EditorActivity.EXTRA_PATH, target.getAbsolutePath());
            startActivity(i);
        }
    }

    @Override
    public void onBackPressed() {
        File parentDir = current.getParentFile();
        if (parentDir != null && !"/storage/emulated".equals(current.getAbsolutePath())) {
            navigate(parentDir);
        } else {
            super.onBackPressed();
        }
    }
}
