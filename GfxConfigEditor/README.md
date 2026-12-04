# GFX Config Editor

Aplikasi Android non-root untuk melihat dan mengedit file konfigurasi game di penyimpanan Anda sendiri (resolusi, FPS, kualitas grafis — tergantung struktur config masing-masing game).

**PERINGATAN:** Mengubah file konfigurasi game dapat melanggar Ketentuan Layanan game tersebut dan berisiko akun dibanned. Gunakan dengan tanggung jawab sendiri. Aplikasi ini tidak berafiliasi dengan developer game mana pun.

## Fitur

- Akses "All files access" (Android 11+) / storage permission (Android 6–10), **tanpa root**
- File browser untuk menjelajah `Android/data/<paket.game>/`
- Editor teks config dengan pencarian key
- Preset cepat: 30/60/90/120 FPS, Smooth/Balanced/HD (dicocokkan otomatis ke key yang ada di file)
- Backup otomatis (`file.bak`) sebelum menyimpan + tombol restore
- 100% offline, tanpa ijin internet

## Struktur

```
app/src/main/
├── AndroidManifest.xml
├── java/com/vibe/gfxconfigeditor/
│   ├── MainActivity.java   # akses storage + info
│   ├── BrowseActivity.java # file browser
│   ├── EditorActivity.java # editor + preset
│   └── FilesHelper.java    # IO + backup
└── res/                    # layout & strings
```

## Build

APK debug siap install: `build/apk/GfxConfigEditor-debug.apk` (signed dengan debug keystore).

Build manual (tanpa Gradle):

```bash
BT=$ANDROID_HOME/build-tools/34.0.0
PLAT=$ANDROID_HOME/platforms/android-34/android.jar

$BT/aapt2 compile --dir app/src/main/res -o build/res.zip
$BT/aapt2 link -o build/base.apk -I $PLAT \
  --manifest app/src/main/AndroidManifest.xml \
  --java build/gen --auto-add-overlay build/res.zip
javac --release 8 -classpath $PLAT -d build/obj \
  $(find build/gen app/src/main/java -name "*.java")
$BT/d8 --release --lib $PLAT --min-api 24 --output build/dex \
  $(find build/obj -name "*.class")
cd build/apk && cp ../dex/classes.dex .
zip -qj unsigned.apk classes.dex
$BT/zipalign -f 4 unsigned.apk aligned.apk
$BT/apksigner sign --ks debug.keystore --out app.apk aligned.apk
```
