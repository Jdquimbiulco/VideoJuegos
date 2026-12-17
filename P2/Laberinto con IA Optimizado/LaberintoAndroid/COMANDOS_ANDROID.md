# Comandos para compilar e instalar (LaberintoAndroid)

Proyecto:
`/home/juanito/Documents/Materias/Videojuegos/P2/VideoJuegos/P2/Laberinto con IA Optimizado/LaberintoAndroid`

## 1) Compilar solo el APK (lo más simple)

```bash
cd "/home/juanito/Documents/Materias/Videojuegos/P2/VideoJuegos/P2/Laberinto con IA Optimizado/LaberintoAndroid"
./run_android.sh --no-install
```

APK generado:
```text
app/build/outputs/apk/debug/app-debug.apk
```

Ruta completa:
```text
/home/juanito/Documents/Materias/Videojuegos/P2/VideoJuegos/P2/Laberinto con IA Optimizado/LaberintoAndroid/app/build/outputs/apk/debug/app-debug.apk
```

## 2) Pasar el APK al celular (método que te funcionó)

Puedes copiar/enviar el archivo `app-debug.apk` al celular (USB, WhatsApp, Drive, etc.) y luego instalarlo.

En el celular normalmente debes permitir:
- instalar apps de origen desconocido (para ese método), o
- aceptar la instalación del paquete.

## 3) Instalar en celular físico por USB (con ADB)

### En el celular
1. Activar **Opciones de desarrollador**.
2. Activar **Depuración USB**.
3. Conectar el celular por USB.
4. Aceptar la huella/permiso de depuración en la pantalla del celular.

### En la PC
Verificar que el celular fue detectado:

```bash
~/.cache/opencode-android-sdk/platform-tools/adb devices
```

Debe aparecer algo como:
```text
ABC123XYZ    device
```

Instalar el APK manualmente:

```bash
cd "/home/juanito/Documents/Materias/Videojuegos/P2/VideoJuegos/P2/Laberinto con IA Optimizado/LaberintoAndroid"
~/.cache/opencode-android-sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Lanzar la app:

```bash
~/.cache/opencode-android-sdk/platform-tools/adb shell am start -n com.example.winapplaberynth/.frmMenu
```

## 4) Usar el script (automático)

### Compilar + instalar + lanzar en el dispositivo conectado (emulador o celular)

```bash
cd "/home/juanito/Documents/Materias/Videojuegos/P2/VideoJuegos/P2/Laberinto con IA Optimizado/LaberintoAndroid"
./run_android.sh
```

### Compilar + iniciar emulador + instalar + lanzar

```bash
cd "/home/juanito/Documents/Materias/Videojuegos/P2/VideoJuegos/P2/Laberinto con IA Optimizado/LaberintoAndroid"
./run_android.sh --start-avd --avd TicTacToe
```

### Solo compilar

```bash
cd "/home/juanito/Documents/Materias/Videojuegos/P2/VideoJuegos/P2/Laberinto con IA Optimizado/LaberintoAndroid"
./run_android.sh --no-install
```

## 5) ¿El script detecta celular físico?

Sí. El script detecta **cualquier dispositivo Android** que ADB vea en estado `device` (puede ser emulador o celular físico).

Para que funcione con celular físico:
- Debe estar conectado por USB.
- Debe tener **Depuración USB** activada.
- Debes aceptar el permiso de depuración en el celular.

Nota: si hay más de un dispositivo conectado a la vez (por ejemplo emulador + celular), `adb` puede necesitar que se indique cuál usar (`-s ID_DISPOSITIVO`). En ese caso conviene desconectar uno o instalar manualmente con `adb -s ID_DISPOSITIVO install -r ...`.

## 6) Problema común: emulador tarda en arrancar

Si aparece un error como:
`cmd: Can't find service: package`

significa que el emulador aún no terminó de iniciar Android. Espera a que cargue el escritorio y vuelve a ejecutar:

```bash
./run_android.sh
```

(El script ya incluye espera de arranque, pero si el emulador estaba recién abierto puede tardar.)
