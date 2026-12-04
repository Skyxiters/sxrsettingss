set -e
cd /workspace/FrameMaxPro
export JAVA_HOME=/workspace/_sdk/jdk
export PATH=$JAVA_HOME/bin:$PATH
SDK=/workspace/_sdk/android
BT=$SDK/build-tools/34.0.0
PLAT=$SDK/platforms/android-34/android.jar
OUT=build
rm -rf $OUT/gen $OUT/obj $OUT/dex
mkdir -p $OUT/gen $OUT/obj $OUT/dex $OUT/apk

echo "== aapt2 compile =="
$BT/aapt2 compile --dir app/src/main/res -o $OUT/res.zip

echo "== aapt2 link =="
$BT/aapt2 link -o $OUT/base.apk -I $PLAT \
  --manifest app/src/main/AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --java $OUT/gen --auto-add-overlay $OUT/res.zip

echo "== aidl =="
$BT/aidl -o $OUT/gen app/src/main/aidl/com/sxr/framemax/IFrameMaxShell.aidl
for a in $(find app/src/main/aidl/moe -name "*.aidl"); do
  $BT/aidl -p $SDK/platforms/android-34/framework.aidl -I app/src/main/aidl -o $OUT/gen "$a"
done
find $OUT/gen -name "*.java" | wc -l

echo "== javac =="
find app/src/main/java $OUT/gen -name "*.java" > $OUT/sources.txt
javac --release 11 -Xlint:-options \
  -classpath $PLAT:/tmp/jx/api:/tmp/jx/prov \
  -d $OUT/obj @$OUT/sources.txt 2>&1 | grep -v "bootstrap class path\|system modules path" || true

if [ ! -f $OUT/obj/com/sxr/framemax/App.class ]; then
  echo "FATAL: javac produced no App.class"; exit 1
fi
echo "javac OK: $(find $OUT/obj -name '*.class' | wc -l) classes"

echo "== d8 =="
find $OUT/obj -name "*.class" > $OUT/dex-inputs.txt
echo /workspace/_aar/api/classes.jar >> $OUT/dex-inputs.txt
echo /workspace/_aar/provider/classes.jar >> $OUT/dex-inputs.txt
$BT/d8 --release --lib $PLAT --min-api 26 --output $OUT/dex @$OUT/dex-inputs.txt
ls -la $OUT/dex/classes.dex

echo "== package =="
cp $OUT/base.apk $OUT/unsigned.apk
cd $OUT/dex && $SDK/../_sdk/jdk/bin/jar -j0f ../withdex.apk classes.dex 2>/dev/null || zip -q -j ../withdex.apk classes.dex
cd /workspace/FrameMaxPro
# merge dex into apk using zip append
zip -q -j $OUT/unsigned.apk $OUT/dex/classes.dex

echo "== zipalign =="
$BT/zipalign -f 4 $OUT/unsigned.apk $OUT/aligned.apk

echo "== keystore =="
if [ ! -f framemax.keystore ]; then
  keytool -genkeypair -keystore framemax.keystore -storepass framemax2024 -keypass framemax2024 \
    -alias framemax -keyalg RSA -keysize 2048 -validity 10950 \
    -dname "CN=FrameMax Pro,O=SXR,C=ID"
fi

echo "== sign =="
$BT/apksigner sign --ks framemax.keystore --ks-pass pass:framemax2024 \
  --key-pass pass:framemax2024 --out $OUT/apk/FrameMaxPro-v3.apk $OUT/aligned.apk

echo "== verify =="
$BT/zipalign -c 4 $OUT/apk/FrameMaxPro-v3.apk && echo ALIGN_OK
$BT/apksigner verify $OUT/apk/FrameMaxPro-v3.apk && echo SIGN_OK
$BT/aapt dump badging $OUT/apk/FrameMaxPro-v3.apk | grep -E "^package|launchable|sdkVer|targetSdk"
ls -la $OUT/apk/
