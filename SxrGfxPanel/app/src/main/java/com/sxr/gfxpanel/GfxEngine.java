package com.sxr.gfxpanel;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GfxEngine {

    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;
    private static final int MAX_FILES = 4000;

    private static final String[] FPS_KEYS = {
            "FPS", "fps", "TargetFps", "target_fps", "FrameRate", "frame_rate",
            "framesPerSecond", "FramerateLimit", "FPSLimit", "fps_limit"
    };
    private static final String[] QUALITY_KEYS = {
            "Quality", "quality", "GraphicsQuality", "graphics_quality",
            "RenderQuality", "render_quality", "Graphics", "graphics",
            "VisualQuality", "visual_quality", "ResolutionQuality"
    };

    private GfxEngine() {
    }

    public static void applyToGameDir(File dir, String quality, String fps, int[] out) {
        List<File> files = new ArrayList<>();
        collectTextFiles(dir, files, 0);
        int changed = 0;
        int backups = 0;
        for (File f : files) {
            try {
                int c = applyToFile(f, quality, fps);
                if (c > 0) {
                    changed++;
                    backups += backupOnce(f) ? 1 : 0;
                }
            } catch (IOException ignored) {
            }
        }
        out[0] = changed;
        out[1] = backups;
    }

    static int applyToFile(File f, String quality, String fps) throws IOException {
        if (f.length() == 0 || f.length() > MAX_FILE_SIZE) return 0;
        String text = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        String modified = text;
        if (fps != null) {
            for (String key : FPS_KEYS) {
                modified = replaceKey(modified, key, fps);
            }
        }
        if (quality != null) {
            for (String key : QUALITY_KEYS) {
                modified = replaceKey(modified, key, quality);
            }
        }
        if (!modified.equals(text)) {
            Files.write(f.toPath(), modified.getBytes(StandardCharsets.UTF_8));
            return 1;
        }
        return 0;
    }

    private static String replaceKey(String text, String key, String value) {
        Pattern p = Pattern.compile("(?m)^(\\s*(?:\"|')?" + Pattern.quote(key)
                + "(?:\"|')?\\s*[:=]\\s*)(\"|')?[^\\n\"']*(\"|')?");
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();
        boolean any = false;
        while (m.find()) {
            String quote = m.group(2) != null ? m.group(2)
                    : (m.group(3) != null ? m.group(3) : "");
            m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + quote + value + quote));
            any = true;
        }
        if (any) {
            m.appendTail(sb);
            return sb.toString();
        }
        return text;
    }

    private static boolean backupOnce(File f) throws IOException {
        File backup = new File(f.getParentFile(), f.getName() + ".bak");
        if (backup.exists()) return false;
        Files.copy(f.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return true;
    }

    private static void collectTextFiles(File dir, List<File> out, int depth) {
        if (depth > 8 || out.size() > MAX_FILES || dir == null || !dir.canRead()) return;
        File[] entries = dir.listFiles();
        if (entries == null) return;
        for (File f : entries) {
            if (out.size() > MAX_FILES) return;
            if (f.isDirectory()) {
                collectTextFiles(f, out, depth + 1);
            } else if (f.length() > 0 && f.length() <= MAX_FILE_SIZE && isTextLike(f.getName())) {
                out.add(f);
            }
        }
    }

    private static boolean isTextLike(String name) {
        String n = name.toLowerCase();
        return n.endsWith(".ini") || n.endsWith(".cfg") || n.endsWith(".conf")
                || n.endsWith(".json") || n.endsWith(".xml") || n.endsWith(".txt")
                || n.endsWith(".properties");
    }
}
