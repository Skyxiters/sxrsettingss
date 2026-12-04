package com.vibe.gfxconfigeditor;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class FilesHelper {

    private FilesHelper() {
    }

    public static boolean canWriteStorage(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return ctx.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static List<File> listDir(File dir) {
        List<File> out = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) out.add(f);
        }
        out.sort((a, b) -> {
            if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
            return a.getName().compareToIgnoreCase(b.getName());
        });
        return out;
    }

    public static String readText(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    public static void writeText(File file, String content) throws IOException {
        Path p = file.toPath();
        Files.write(p, content.getBytes(StandardCharsets.UTF_8));
    }

    public static File backupFile(File file) throws IOException {
        File dir = file.getParentFile();
        File backup = new File(dir, file.getName() + ".bak");
        Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return backup;
    }

    public static boolean hasBackup(File file) {
        return new File(file.getParentFile(), file.getName() + ".bak").exists();
    }

    public static void restoreBackup(File file) throws IOException {
        File backup = new File(file.getParentFile(), file.getName() + ".bak");
        if (!backup.exists()) throw new IOException("no backup");
        Files.copy(backup.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / 1024.0 / 1024.0);
    }
}
