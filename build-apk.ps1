# Recompila el APK de "Mi Rutina" después de cambiar algo en www/
# Uso:  powershell -ExecutionPolicy Bypass -File build-apk.ps1
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# Java que trae Android Studio (Gradle descarga solo el JDK 21 que piden los plugins)
$env:JAVA_HOME   = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

npx cap sync android
Push-Location android
& .\gradlew.bat assembleDebug
Pop-Location

Copy-Item android\app\build\outputs\apk\debug\app-debug.apk MiRutina.apk -Force
Write-Host "`nListo: MiRutina.apk" -ForegroundColor Green
