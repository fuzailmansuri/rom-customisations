#!/bin/bash
# Builds the preview APK with the tools already in the Lineage tree. Never touches its out/.
set -euo pipefail
T=${ROM_TREE:-$(cd "$(dirname "$0")/../.." && pwd)/lineage}; A=$(cd "$(dirname "$0")" && pwd); B=$A/build; M=$T/prebuilts/sdk/current/androidx/m2repository/androidx
J=$T/prebuilts/jdk/jdk21/linux-x86/bin; export JAVA_HOME=$T/prebuilts/jdk/jdk21/linux-x86 PATH=$J:$PATH
SDK=$T/prebuilts/sdk/current/public/android.jar; L=$T/prebuilts/sdk/tools/linux; KL=$T/external/kotlinc/lib
mkdir -p "$B"
if [ ! -f "$B/deps.ok" ]; then
  rm -rf "$B/aar"; mkdir -p "$B/aar"
  find $M/{compose/{runtime,ui,foundation,animation},activity,lifecycle,savedstate,core/{core,core-ktx,core-viewtree},collection,annotation,customview,versionedparcelable,arch/core,startup,profileinstaller,emoji2,tracing/{tracing-android,tracing-ktx},interpolator,concurrent,autofill,graphics/graphics-path,navigationevent} \( -name '*.aar' -o -name '*.jar' \) \
    | grep -vE 'sources|samples|test|lint|tooling|benchmark|google-fonts|emoji2-bundled|runtime-tracing' > "$B/deps.txt"
  while read -r f; do n=$(basename "$f"); d=$B/aar/${n%.*}; mkdir -p "$d"; case $f in *.aar) unzip -qo "$f" -d "$d";; *) cp "$f" "$d/classes.jar";; esac; done < "$B/deps.txt"
  touch "$B/deps.ok"
fi
CP=$(find "$B/aar" -name classes.jar | tr '\n' ':')$KL/kotlin-stdlib.jar:$KL/kotlinx-coroutines-core-jvm.jar
# resources
rm -rf "$B/gen"; mkdir -p "$B/res" "$B/gen"
$L/bin/aapt2 compile --dir "$A/res" -o "$B/res/app.zip"
R=(); P=(); for d in "$B"/aar/*/; do n=$(basename "$d"); [ -n "$(find "$d/res" -type f 2>/dev/null | head -1)" ] && { [ -f "$B/res/$n.zip" ] || $L/bin/aapt2 compile --dir "$d/res" -o "$B/res/$n.zip"; R+=(-R "$B/res/$n.zip"); }
  [ -f "$d/AndroidManifest.xml" ] && [ -f "$d/R.txt" ] && P+=("$(grep -o 'package="[^"]*"' "$d/AndroidManifest.xml" | head -1 | cut -d'"' -f2)"); done
X=$(printf '%s\n' "${P[@]}" | sort -u | paste -sd:)
$L/bin/aapt2 link -I $SDK --manifest "$A/AndroidManifest.xml" -A "$A/assets" --auto-add-overlay "${R[@]}" -R "$B/res/app.zip" --java "$B/gen" --extra-packages "$X" -o "$B/base.apk" --min-sdk-version 33 --target-sdk-version 36
# code
[ -f "$B/co.jar" ] || java -Xmx2g -cp "$KL/*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -nowarn -jvm-target 17 -cp "$SDK:$CP" -Xfriend-paths=$KL/kotlinx-coroutines-core-jvm.jar -opt-in=kotlinx.coroutines.InternalCoroutinesApi,kotlinx.coroutines.ExperimentalCoroutinesApi $T/external/kotlinx.coroutines/ui/kotlinx-coroutines-android/src/*.kt -d "$B/co.jar"
java -Xmx3g -cp "$KL/*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 17 -Xplugin=$KL/compose-compiler-plugin.jar -cp "$SDK:$CP" "$A"/src/com/android/systemui/qs/chrome/*.kt -d "$B/app.jar" &
KPID=$!
rm -rf "$B/rc"; mkdir "$B/rc"; javac -nowarn --release 17 -cp $SDK -d "$B/rc" $(find "$B/gen" -name '*.java'); jar cf "$B/r.jar" -C "$B/rc" .
wait $KPID
# dex, shrunk
mkdir -p "$B/svc/META-INF/services"; echo kotlinx.coroutines.android.AndroidDispatcherFactory > "$B/svc/META-INF/services/kotlinx.coroutines.internal.MainDispatcherFactory"; jar cf "$B/svc.jar" -C "$B/svc" .
cat > "$B/keep.pro" <<K
-keep class com.android.systemui.qs.chrome.ChromeActivity { <init>(); }
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }
-keep class * implements androidx.startup.Initializer { <init>(); }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontobfuscate
-ignorewarnings
K
PG=(); for p in $(find "$B/aar" -name proguard.txt); do PG+=(--pg-conf "$p"); done
rm -rf "$B/dex"; mkdir "$B/dex"
java -Xmx3g -cp $T/prebuilts/r8/r8.jar com.android.tools.r8.R8 --release --min-api 33 --lib $SDK --pg-conf "$B/keep.pro" "${PG[@]}" --output "$B/dex" "$B/app.jar" "$B/co.jar" "$B/r.jar" "$B/svc.jar" $(echo "$CP" | tr ':' '\n') > "$B/r8.log" 2>&1 || { tail -30 "$B/r8.log"; exit 1; }
cp "$B/base.apk" "$B/u.apk"; (cd "$B/dex" && zip -qr ../u.apk .)
for d in "$B"/aar/*/jni/arm64-v8a "$B"/aar/*/jni/x86_64; do [ -d "$d" ] && { a=$(basename "$d"); mkdir -p "$B/lib/$a"; cp "$d"/*.so "$B/lib/$a/"; }; done
[ -d "$B/lib" ] && (cd "$B" && zip -q0r u.apk lib)
$T/prebuilts/build-tools/linux-x86/bin/zipalign -f -P 16 4 "$B/u.apk" "$B/a.apk"
# A throwaway key made here, only for this preview.
[ -f "$A/preview.jks" ] || keytool -genkeypair -keystore "$A/preview.jks" -storepass preview -keypass preview -alias p -keyalg RSA -keysize 2048 -validity 3650 -dname CN=Preview >/dev/null 2>&1
java -jar $L/lib/apksigner.jar sign --ks "$A/preview.jks" --ks-pass pass:preview --out "$A/chrome-preview.apk" "$B/a.apk"
java -jar $L/lib/apksigner.jar verify "$A/chrome-preview.apk" && ls -l "$A/chrome-preview.apk"
