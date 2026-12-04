# GFX FrameMax Pro 3.0

Gaming Optimizer Android **non-root** berbasis **Shizuku**. Semua fitur shell dieksekusi lewat Shizuku UserService/AIDL (`IFrameMaxShell`), bukan `Runtime.exec` biasa — jadi perintah berjalan dengan privilege shell (ADB) tanpa root.

- Package: `com.sxr.framemax`
- Min SDK 26 (Android 8.0) · Target SDK 34 (Android 14) — diuji untuk Android 9–15
- Bahasa: Java · UI: programmatic dark theme `#0B0B0D` / aksen merah `#E50914`, tanpa emoji

## Fitur

**Dashboard**
- Hero card status overlay (Start/Stop floating HUD)
- Live FPS line graph real-time
- Quick access: Metrics, Appearance, Performance, Shizuku, Advanced Tweaks
- Thermal Diagnostics: suhu baterai/CPU, clock per core, thermal zones
- Session Logs: riwayat eksekusi shell lengkap status sukses/gagal

**Advanced Tweaks** (semua ada rollback)
- Bypass Thermal Throttling: `cmd thermalservice override-status 0` (rollback: `reset`)
- Phantom Process Killer: `device_config put activity_manager max_phantom_processes 2147483647` (rollback: `32`)
- Fixed Performance Governor: `cmd power set-fixed-performance-mode-enabled true/false`
- Peak/Min Refresh Rate Lock: `settings put system peak_refresh_rate / min_refresh_rate`
- Netpolicy & Doze firewall, trim-memory, cgroup priority

**Performance Engine**
- 4 indikator status: Shizuku / Write / DND / Notification
- Hardware suite switches (power, touch, gyro, scheduler) + fallback universal
- Add All Games (deteksi game terinstal), Compile All (`cmd package compile -m speed -f`)
- Touch & Gyro Calibrator: jitter (px), deadzone radius, gyro stability/drift ("Not Supported" jika tanpa gyro)
- Swipe-to-action: Boost Memory, Check Ping (1.1.1.1 / 8.8.8.8), Reset Device Defaults
- Game Launcher + Boost on Launch, App Whitelist, Deep Freeze (`pm suspend` / `pm unsuspend`)
- Activate/Deactivate Gaming Mode dengan ringkasan "Applied X · Y Failed"

**Floating Overlay**
- Foreground Service (specialUse), drag bebas, mini-HUD FPS/suhu/CPU/RAM
- FPS dibaca via Shizuku `dumpsys SurfaceFlinger --latency` (bukan Choreographer)

## Instalasi

1. Instal `apk/FrameMaxPro-v3.apk` (izinkan instal dari sumber tidak dikenal).
2. Instal **Shizuku** dari Play Store atau https://shizuku.rikka.jp
3. Aktifkan Shizuku:
   - **Wireless debugging (Android 11+):** Developer Options → Wireless debugging → pasangkan lewat aplikasi Shizuku.
   - **ADB (Android 9–10):** `adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh` (atau PC: `adb shell sh /storage/emulated/0/Android/data/moe.shizuku.privileged.api/start.sh`).
4. Buka FrameMax Pro → menu Shizuku → grant permission → mulai pakai.

⚠️ Perintah seperti thermal bypass menyebabkan panas berlebih bila dipakai lama. Gunakan rollback bila perangkat terlalu panas. Mengubah parameter sistem dapat melanggar garansi/ToS di sebagian perangkat — risiko ditanggung pengguna.

## Build

Gradle (Android Studio / AndroidIDE): buka folder ini, sync, build. Dependencies: `dev.rikka.shizuku:api:13.1.5`, `dev.rikka.shizuku:provider:13.1.5`.

Pipeline manual (tanpa Gradle) ada di `build_manual.sh` — aapt2 → aidl → javac → d8 (classpath Shizuku) → zipalign → apksigner.

## Struktur

```
app/src/main/
  AndroidManifest.xml
  aidl/com/sxr/framemax/IFrameMaxShell.aidl
  java/com/sxr/framemax/
    App.java
    shizuku/   ShizukuManager, ShellService (AIDL), Shell
    permission/ Permissions, AppOpsCheck
    tweak/     Tweak, Tweaks, GamingMode
    core/      FpsReader, Metrics, Ping, AppScanner
    view/      LineGraphView, SwipeActionButton, TouchTestView
    overlay/   OverlayService, HudView
    ui/        MainActivity, TweaksActivity, PerformanceActivity, ...
    util/      Prefs, SessionLog
  res/
apk/FrameMaxPro-v3.apk
framemax.keystore        (pass: framemax2024, alias: framemax)
```
