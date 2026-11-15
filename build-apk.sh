#!/bin/bash
# Recompila los APK de "Mi Rutina" en Mac después de cambiar algo en www/ o en android/
#   MiRutina.apk        → celular
#   MiRutina-Reloj.apk  → reloj Wear OS (misma firma: necesario para que se comuniquen)
# Uso:  ./build-apk.sh
set -e
cd "$(dirname "$0")"

# Java que trae Android Studio y SDK en su ubicación por defecto en Mac
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
BT="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"

npx cap sync android
# Celular: debug (como siempre). Reloj: release optimizada con R8 (en debug Compose va lento),
# firmada con la misma llave de desarrollo que el celular.
(cd android && ./gradlew :app:assembleDebug :wear:assembleRelease)

# Revisiones antes de entregarlo: firma válida, sin "solo pruebas" y alineado a 16 KB.
revisar() {
  "$BT/apksigner" verify "$1"
  if "$BT/aapt2" dump xmltree "$1" --file AndroidManifest.xml | grep -q testOnly; then
    echo "ERROR: $1 quedó marcado como testOnly (solo pruebas); el dispositivo no lo va a instalar."; exit 1
  fi
  "$BT/zipalign" -c -P 16 4 "$1"
}
mb() { echo "$(echo "scale=1; $(stat -f%z "$1")/1000000" | bc | tr . ,) MB"; }

APK=android/app/build/outputs/apk/debug/app-debug.apk
RELOJ=android/wear/build/outputs/apk/release/wear-release.apk
revisar "$APK"
revisar "$RELOJ"

cp "$APK" MiRutina.apk
cp "$APK" "$HOME/Desktop/MiRutina.apk"
cp "$RELOJ" MiRutina-Reloj.apk
cp "$RELOJ" "$HOME/Desktop/MiRutina-Reloj.apk"
echo ""
echo "Listo (también en el Escritorio; MB como los muestran el Mac y Android):"
echo "  MiRutina.apk        · $(mb MiRutina.apk)  → celular"
echo "  MiRutina-Reloj.apk  · $(mb MiRutina-Reloj.apk)  → reloj (adb install, ver CLAUDE.md)"
