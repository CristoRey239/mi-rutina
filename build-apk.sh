#!/bin/bash
# Recompila el APK de "Mi Rutina" en Mac después de cambiar algo en www/
# Uso:  ./build-apk.sh
set -e
cd "$(dirname "$0")"

# Java que trae Android Studio y SDK en su ubicación por defecto en Mac
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"

npx cap sync android
(cd android && ./gradlew assembleDebug)

cp android/app/build/outputs/apk/debug/app-debug.apk MiRutina.apk
echo ""
echo "Listo: MiRutina.apk"
