#!/usr/bin/env bash
set -euo pipefail

# Script para compilar e instalar/ejecutar la app desde terminal.
# Uso:
#   ./run_android.sh                 # compila e instala en emulador/dispositivo conectado
#   ./run_android.sh --start-avd     # inicia el AVD por defecto y luego instala
#   ./run_android.sh --avd Nombre    # inicia un AVD específico y luego instala
#   ./run_android.sh --no-install    # solo compila

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SDK_DIR="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/.cache/opencode-android-sdk}}"
ADB="$SDK_DIR/platform-tools/adb"
EMULATOR="$SDK_DIR/emulator/emulator"
GRADLE_BIN="${GRADLE_BIN:-}"
AVD_NAME="TicTacToe"
START_AVD=0
DO_INSTALL=1

while [[ $# -gt 0 ]]; do
  case "$1" in
    --avd)
      AVD_NAME="$2"; START_AVD=1; shift 2;;
    --start-avd)
      START_AVD=1; shift;;
    --no-install)
      DO_INSTALL=0; shift;;
    --sdk)
      SDK_DIR="$2"; ADB="$SDK_DIR/platform-tools/adb"; EMULATOR="$SDK_DIR/emulator/emulator"; shift 2;;
    -h|--help)
      sed -n '1,40p' "$0"; exit 0;;
    *)
      echo "Argumento no reconocido: $1" >&2; exit 1;;
  esac
done

cd "$PROJECT_DIR"

echo "[1/5] Verificando entorno..."
if [[ ! -d "$SDK_DIR" ]]; then
  echo "No se encontró Android SDK en: $SDK_DIR" >&2
  echo "Configura ANDROID_SDK_ROOT o usa --sdk /ruta/al/sdk" >&2
  exit 1
fi

# Verificar JDK (necesario para compilar). En tu sistema puede estar instalado solo el JRE.
if ! command -v javac >/dev/null 2>&1; then
  if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/javac" ]]; then
    export PATH="$JAVA_HOME/bin:$PATH"
  elif [[ -x "/usr/lib/jvm/java-21-openjdk/bin/javac" ]]; then
    export JAVA_HOME="/usr/lib/jvm/java-21-openjdk"
    export PATH="$JAVA_HOME/bin:$PATH"
  elif [[ -x "$HOME/.cache/jdk-21/bin/javac" ]]; then
    export JAVA_HOME="$HOME/.cache/jdk-21"
    export PATH="$JAVA_HOME/bin:$PATH"
  elif [[ -x "$HOME/.antigravity-ide/extensions/redhat.java-1.59.0-linux-x64/jre/25.0.5.1-linux-x86_64/bin/javac" ]]; then
    export JAVA_HOME="$HOME/.antigravity-ide/extensions/redhat.java-1.59.0-linux-x64/jre/25.0.5.1-linux-x86_64"
    export PATH="$JAVA_HOME/bin:$PATH"
  else
    # Último intento: buscar javac en ubicaciones comunes
    FOUND_JAVAC="$(find "$HOME/.cache" "$HOME/.jdks" "$HOME/.local" /usr/lib/jvm -type f -name javac 2>/dev/null | head -n 1 || true)"
    if [[ -n "$FOUND_JAVAC" ]]; then
      export JAVA_HOME="$(dirname "$(dirname "$FOUND_JAVAC")")"
      export PATH="$JAVA_HOME/bin:$PATH"
    else
      echo "No se encontró JDK (falta 'javac'). Parece que solo tienes JRE instalado." >&2
      echo "Instala el JDK y vuelve a ejecutar:" >&2
      echo "  sudo pacman -S jdk21-openjdk" >&2
      echo "O ejecuta con un JDK existente:" >&2
      echo "  JAVA_HOME=/ruta/a/tu/jdk ./run_android.sh" >&2
      exit 1
    fi
  fi
fi
echo "Java (javac): $(command -v javac)"

# Asegura local.properties (útil para Gradle/IDE)
if [[ ! -f local.properties ]]; then
  echo "sdk.dir=$SDK_DIR" > local.properties
  echo "Creado local.properties"
fi

# Detectar Gradle (o bootstrap automático local)
GRADLE_VERSION="8.7"
GRADLE_LOCAL_DIR="$PROJECT_DIR/.gradle-local"
GRADLE_LOCAL="$GRADLE_LOCAL_DIR/gradle-$GRADLE_VERSION/bin/gradle"

bootstrap_gradle() {
  mkdir -p "$GRADLE_LOCAL_DIR"
  local zip="$GRADLE_LOCAL_DIR/gradle-$GRADLE_VERSION-bin.zip"
  local url="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
  echo "No se encontró Gradle instalado. Descargando Gradle $GRADLE_VERSION (una sola vez)..."
  if command -v curl >/dev/null 2>&1; then
    curl -fL --retry 3 -o "$zip" "$url"
  elif command -v wget >/dev/null 2>&1; then
    wget -O "$zip" "$url"
  else
    echo "Necesitas curl o wget para descargar Gradle automáticamente." >&2
    exit 1
  fi
  echo "Descomprimiendo Gradle..."
  rm -rf "$GRADLE_LOCAL_DIR/gradle-$GRADLE_VERSION"
  unzip -q "$zip" -d "$GRADLE_LOCAL_DIR"
  rm -f "$zip"
  chmod +x "$GRADLE_LOCAL_DIR/gradle-$GRADLE_VERSION/bin/gradle"
}

if [[ -x "./gradlew" ]]; then
  GRADLE_CMD="./gradlew"
elif [[ -n "$GRADLE_BIN" && -x "$GRADLE_BIN" ]]; then
  GRADLE_CMD="$GRADLE_BIN"
elif command -v gradle >/dev/null 2>&1; then
  GRADLE_CMD="gradle"
elif [[ -x "$GRADLE_LOCAL" ]]; then
  GRADLE_CMD="$GRADLE_LOCAL"
else
  bootstrap_gradle
  GRADLE_CMD="$GRADLE_LOCAL"
fi

echo "SDK: $SDK_DIR"
echo "Gradle: $GRADLE_CMD"

# Generar wrapper si no existe (comodidad futura)
if [[ ! -x "./gradlew" ]]; then
  echo "[2/5] Generando Gradle wrapper..."
  "$GRADLE_CMD" wrapper || echo "No se pudo generar wrapper (continuando)..."
  if [[ -x "./gradlew" ]]; then GRADLE_CMD="./gradlew"; fi
else
  echo "[2/5] Wrapper/Gradle listo."
fi

echo "[3/5] Compilando APK debug..."
"$GRADLE_CMD" assembleDebug

APK="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"
if [[ ! -f "$APK" ]]; then
  echo "No se encontró el APK compilado en: $APK" >&2
  exit 1
fi
echo "APK generado: $APK"

if [[ "$DO_INSTALL" -eq 0 ]]; then
  echo "[4/5] Instalación omitida (--no-install)."
  echo "[5/5] Listo."
  exit 0
fi

if [[ ! -x "$ADB" ]]; then
  echo "No se encontró adb en: $ADB" >&2
  exit 1
fi

start_avd_if_needed() {
  if [[ "$START_AVD" -eq 0 ]]; then return; fi
  if [[ ! -x "$EMULATOR" ]]; then
    echo "No se encontró emulator en: $EMULATOR" >&2
    exit 1
  fi
  echo "Iniciando AVD: $AVD_NAME"
  "$EMULATOR" -list-avds | sed 's/^/  AVD: /' || true
  nohup "$EMULATOR" -avd "$AVD_NAME" >/tmp/laberinto-emulator.log 2>&1 &
}

wait_for_device() {
  echo "Esperando dispositivo/emulador..."
  "$ADB" start-server >/dev/null
  # Si pedimos iniciar AVD, lo lanzamos
  start_avd_if_needed
  # Espera a que aparezca un device
  for i in {1..60}; do
    if "$ADB" devices | awk 'NR>1 && $2=="device" {found=1} END{exit !found}'; then
      break
    fi
    sleep 2
  done
  if ! "$ADB" devices | awk 'NR>1 && $2=="device" {found=1} END{exit !found}'; then
    echo "No se detectó ningún dispositivo/emulador en estado 'device'." >&2
    echo "Abre un emulador o conecta un celular con depuración USB." >&2
    echo "Tip: $0 --start-avd --avd TicTacToe" >&2
    exit 1
  fi

  echo "Esperando arranque completo de Android (package service)..."
  for i in {1..120}; do
    booted="$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
    if [[ "$booted" == "1" ]]; then
      if "$ADB" shell cmd package path android >/dev/null 2>&1 || "$ADB" shell pm path android >/dev/null 2>&1; then
        return 0
      fi
    fi
    sleep 2
  done
  echo "El dispositivo fue detectado, pero Android no terminó de arrancar (servicio 'package' no listo)." >&2
  echo "Espera unos segundos a que el emulador cargue y vuelve a ejecutar: ./run_android.sh" >&2
  exit 1
}

echo "[4/5] Instalando APK..."
wait_for_device
"$ADB" install -r "$APK"

echo "[5/5] Lanzando app..."
# Lanza la activity principal (frmMenu)
"$ADB" shell am start -n com.example.winapplaberynth/.frmMenu >/dev/null
echo "App lanzada: com.example.winapplaberynth/.frmMenu"
