#!/bin/bash
# Recompila el APK de "Mi Rutina" en Mac después de cambiar algo en www/
# Uso:  ./build-apk.sh
set -e
cd "$(dirname "$0")"

# Java que trae Android Studio y SDK en su ubicación por defecto en Mac
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
BT="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"

npx cap sync android
(cd android && ./gradlew assembleDebug)

APK=android/app/build/outputs/apk/debug/app-debug.apk

# Revisiones antes de entregarlo: firma válida, sin "solo pruebas" y alineado a 16 KB.
"$BT/apksigner" verify "$APK"
if "$BT/aapt2" dump xmltree "$APK" --file AndroidManifest.xml | grep -q testOnly; then
  echo "ERROR: el APK quedó marcado como testOnly (solo pruebas); un celular no lo va a instalar."; exit 1
fi
"$BT/zipalign" -c -P 16 4 "$APK"

cp "$APK" MiRutina.apk
cp "$APK" "$HOME/Desktop/MiRutina.apk"
echo ""
echo "Listo: MiRutina.apk (también en el Escritorio) · $(stat -f%z MiRutina.apk) bytes = $(echo "scale=1; $(stat -f%z MiRutina.apk)/1000000" | bc | tr . ,) MB (como lo muestran el Mac y Android)"
