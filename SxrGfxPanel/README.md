# SXR GFX Panel v2.0

Aplikasi Android **non-root** ala panel GFX premium: atur kualitas grafis & FPS game lewat file config milik Anda sendiri, booster RAM, preset sensitivitas, dan config manager lengkap. 100% offline.

**PERINGATAN:** Mengubah file config game dapat melanggar ToS game dan berisiko akun dibanned. Aplikasi ini TIDAK menyediakan config curang (aimbot/headshot/injektor). Gunakan dengan tanggung jawab sendiri.

## Fitur

### Tab GFX
- Pilih game: Free Fire, Free Fire MAX, PUBG Mobile/KR, Mobile Legends
- Kualitas grafis: Smooth / Balanced / HD / UltraHD
- Target FPS: 30 / 60 / 90 / 120
- **TERAPKAN GFX** - scan otomatis folder Android/data/<game>/ (maks. depth 8, file teks <= 2 MB), ganti key FPS & Quality yang cocok (ini/cfg/conf/json/xml/txt/properties), backup otomatis .bak

### Tab SENSI
- Preset sensitivitas: Casual / Ranked / Agresif (nilai slider in-game resmi)
- Salin ke clipboard -> masukkan manual di settings game (aman dari banned)

### Tab BOOSTER
- Monitor RAM terpakai + progress bar
- **BOOST SEKARANG** - bersihkan proses background (API resmi killBackgroundProcesses, tanpa root)

### Tab CONFIG
- File browser + editor teks config dengan pencarian key (autocomplete)
- Preset cepat di editor: 30/60/90/120 FPS, Smooth/Balanced/HD
- Backup otomatis sebelum simpan + tombol Pulihkan Backup

### Tampilan
- Splash screen SXR, tema dark premium ungu-cyan, ikon launcher PNG 5 resolusi
- Header status akses file (hijau/merah)

## Install

1. Download SxrGfxPanel/apk/SxrGfxPanel-v2.apk
2. Install (izinkan unknown sources). Catatan: package baru com.sxr.gfxpanel - tidak konflik dengan GFX Config Editor v1
3. Buka akses file saat diminta (All files access)

## Build manual

    BT=$ANDROID_HOME/build-tools/34.0.0
    PLAT=$ANDROID_HOME/platforms/android-34/android.jar
    $BT/aapt2 compile --dir app/src/main/res -o build/res.zip
    $BT/aapt2 link -o build/base.apk -I $PLAT --manifest app/src/main/AndroidManifest.xml \
      --java build/gen --auto-add-overlay build/res.zip
    javac --release 8 -classpath $PLAT -d build/obj $(find build/gen app/src/main/java -name "*.java")
    $BT/d8 --release --lib $PLAT --min-api 24 --output build/dex $(find build/obj -name "*.class")
    cd build/apk && cp ../dex/classes.dex . && cp ../base.apk unsigned.apk
    zip -qj unsigned.apk classes.dex
    $BT/zipalign -f 4 unsigned.apk aligned.apk
    $BT/apksigner sign --ks ../../sxr.keystore --ks-pass pass:sxrpanel123 --out SxrGfxPanel-v2.apk aligned.apk

Keystore: sxr.keystore (alias sxr, pass sxrpanel123) - simpan untuk update selanjutnya.
