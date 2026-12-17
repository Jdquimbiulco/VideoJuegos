# Migración fiel C# (WinForms) -> Java (Android) - WinAppLaberynth

## 1) Análisis del código original (antes de migrar)

### Clases y responsabilidades
- `Program` (static, Program.cs): punto de entrada WinForms. Llama `Application.Run(new frmMenu())`.
- `Direction` (enum, en NonPlayerCharacter.cs): `Up, Down, Left, Right`.
- `Walker` (Walker.cs): lógica de movimiento manual y por voz sobre una matriz `int[,]`.
  - Campos: `mMatrix`, `mRow`, `mColumn`, `mM`, `mN`, `mTable` (Choices), `mElements` (Grammar).
  - Métodos: `CreateMatrix`, `InitializeMatrix`, `InitializeRoad`, `LocalizeStart`, `MoveRightSide/LeftSide/UpSide/DownSide`, `InitializeGrammar`, `ControlMovesInLaberynth`, `ControlSpeechMoves`.
- `NonPlayerCharacter` (NonPlayerCharacter.cs): NPC con IA (regla tipo "wall follower"/decisión por observación) sobre matriz.
  - Campos: `mMatrix`, `mRow`, `mColumn`, `mM`, `mN`, `mDirection`, `mMiliseconds` (100).
  - Métodos: `CreateMatrix`, `InitializeMatrix`, `InitializeRoad`, `LocalizeStart`, movimientos, `DetermineStartDirection`, `InitializeRapidMovement`, `InitializePausedMovement`, `DetermineFinishDirection`, `Observe*Side`, `RapidMovementWithAI`, `PausedMovementWithAI`.
- `frmMenu` (Form): menú con 3 botones (manual, automático derecha, salir) y un `button1` en Designer ("Mano Izquierda") **sin handler conectado** en el code-behind.
- `frmBeginnerManual` (Form): modo manual con teclado y voz (System.Speech). Usa `Walker` y la misma matriz 19x19.
- `frmBeginnerAutomaticRight` (Form): modo automático. Usa `NonPlayerCharacter`, `Timer` (tmrBeginner, Interval 50). En tick llama `RapidMovementWithAI` y luego `DetermineFinishDirection`.
- `frmBeginnerAutomaticLeft` (Form): existe pero **está vacío** (handlers vacíos, sin matriz, sin NPC). Se conserva tal cual.

### Dependencias clave (C# / WinForms)
- `System.Windows.Forms` (Form, PictureBox, TextBox, Button, Timer, MessageBox, KeyEventArgs, Keys).
- `System.Drawing`.
- `System.Speech.Synthesis` y `System.Speech.Recognition` (en Walker/frmBeginnerManual).
- Recursos en `Properties.Resources` (Laberinto1, raton_perez, ima_queso) y una imagen de walker en resx.

## 2) Diferencias C# -> Java/Android (y adaptación aplicada)

1. **WinForms (Form, PictureBox, TextBox, Timer, MessageBox)**
   - No existe en Android. Se adaptó a: `AppCompatActivity` (pantallas), `ImageView` (PictureBox), `TextView` (TextBox de salida), `Handler`+`Runnable` (Timer), `Toast` (MessageBox).
   - *Lógica conservada*: mismos métodos, mismos nombres, mismas condiciones.

2. **Coordenadas/movimiento**
   - C#: `picWalker.Left/Top` en píxeles WinForms. Android: `ImageView.setX/setY`.
   - Se conserva el incremento/decremento de `25` y la actualización de `mRow/mColumn` exactamente igual.

3. **Eventos de teclado**
   - C#: `KeyEventArgs` + `Keys.Right/Left/Up/Down`. Android: `onKeyDown` + `KeyEvent.KEYCODE_DPAD_*`.
   - Se agregaron botones Up/Down/Left/Right en la UI manual porque en móviles no hay teclado físico; estos botones llaman a la misma lógica `ControlMovesInLaberynth` (adaptación de entrada, no de algoritmo).

4. **System.Speech (SpeechRecognitionEngine/Grammar/Choices/SpeechSynthesizer)**
   - No existe en Android. Se adaptó a `RecognizerIntent` (voz del sistema). 
   - `InitializeGrammar()` conserva la lista de comandos (`right,left,up,down`).
   - `ControlSpeechMoves` recibe el `String` reconocido (en vez de `SpeechRecognizedEventArgs`) y compara igual. 
   - *Esto es una adaptación necesaria de plataforma*; la lógica de decisión se mantiene.

5. **Thread.Sleep en UI**
   - `PausedMovementWithAI`/`InitializePausedMovement` usan `Thread.Sleep` en C#. En Java se usa `Thread.sleep` con try/catch.
   - **Advertencia**: en Android, dormir el hilo UI congela la pantalla. Se conserva por fidelidad, pero el flujo recomendado (y el que usa el original automático) es el basado en Timer/Handler (`RapidMovementWithAI` + tick).

6. **Matrices `int[,]`**
   - C# usa matriz rectangular `int[,]`. Java usa `int[][]`. Se conserva el mismo contenido y acceso por índices `[i][j]`.

7. **`frmBeginnerAutomaticLeft` vacío en el original**
   - Se migró vacío igualmente, sin inventar lógica.

8. **`button1` del menú sin handler en C#**
   - En el Designer existe pero no estaba cableado en `frmMenu.cs`. En Android se conectó a `frmBeginnerAutomaticLeft` para que el botón visible funcione; se documenta esta mínima adaptación.

## 3) Qué se conservó vs. qué se adaptó

### Conservado (fiel)
- Nombres de clases: `Program` (representado por punto de entrada Android), `Walker`, `NonPlayerCharacter`, `Direction`, `frmMenu`, `frmBeginnerManual`, `frmBeginnerAutomaticRight`, `frmBeginnerAutomaticLeft`.
- Nombres de métodos y campos (incluyendo `mMatrix`, `mRow`, `mColumn`, `mM`, `mN`, `mDirection`, `mMiliseconds`, `mTable`, `mElements`, `ObjectWalker`, `ObjectNPC`).
- Matriz del laberinto 19x19 (mismos valores).
- Lógica de movimiento, observadores y decisión de `RapidMovementWithAI` / `PausedMovementWithAI` (condiciones y orden).
- Flujo de resolución automática con timer (intervalo 50 ms) y mensaje final.
- Textos visibles ("Resolver", "Salir", mensajes).

### Adaptado (solo lo necesario para Android)
- UI WinForms -> layouts XML + Activities.
- PictureBox/TextBox/MessageBox/Timer -> ImageView/TextView/Toast/Handler.
- Entrada por teclado físico -> `onKeyDown` + botones en pantalla.
- SpeechRecognitionEngine (desktop) -> RecognizerIntent (Android).
- Punto de entrada `Program.Main` -> `frmMenu` como LAUNCHER en Manifest.

## 4) Estructura del proyecto Android (dónde colocar cada archivo)

Copiar la carpeta `AndroidPort/app/src/main/` dentro de un proyecto Android Studio (Empty Views Activity) con el mismo package `com.example.winapplaberynth`, o usar `AndroidPort` como base.

```
AndroidPort/
  app/
    src/main/
      AndroidManifest.xml
      java/com/example/winapplaberynth/
        Direction.java
        Walker.java
        NonPlayerCharacter.java
        frmMenu.java
        frmBeginnerManual.java
        frmBeginnerAutomaticRight.java
        frmBeginnerAutomaticLeft.java
      res/
        layout/
          activity_frm_menu.xml
          activity_frm_beginner_manual.xml
          activity_frm_beginner_automatic_right.xml
          activity_frm_beginner_automatic_left.xml
        drawable/
          laberinto1.jpg        (copiado de bin/Debug/Resources/Laberinto1.jpg)
          raton_perez.jpg       (copiado de bin/Debug/Resources/raton perez.jpg)
          ima_queso.gif         (copiado de bin/Debug/Resources/ima_queso.gif)
          megaman_moving.gif    (copiado de bin/Debug/Resources/megaman-moving.gif)
```

### Notas para Android Studio
- Package: `com.example.winapplaberynth`.
- `minSdk` recomendado 24+.
- Dependencia: `androidx.appcompat:appcompat` (para `AppCompatActivity`).
- Los drawables ya fueron copiados en `AndroidPort/app/src/main/res/drawable/`.
- La posición inicial del `picWalker` en los layouts es una aproximación visual del original; la lógica del movimiento es la que manda (se mueve en incrementos de 25 como en C#). Para un ajuste píxel-perfecto, alinear `picWalker` con la celda de inicio (valor 2 en la matriz) según el tamaño renderizado del laberinto en pantalla.

## 5) Errores/limitaciones esperadas y revisión

- **Tamaño fijo (25 px)**: el original usa 25 píxeles fijos. En Android, 25 px se verán distintos según densidad. Para fidelidad visual exacta se podría convertir a `dp` o calcular por tamaño de celda; no se hizo para no alterar la lógica original.
- **Speech en español/inglés**: el original reconoce "right/left/up/down" (inglés). El Intent se configura en `Locale.ENGLISH`.
- **`PausedMovementWithAI` / `InitializePausedMovement`**: contienen `Thread.sleep` (como el original). Si se ejecutan en el hilo UI, la UI se congelará. El original ya prefería el modo con Timer (`RapidMovementWithAI` + `tmrBeginner_Tick`), que es el que está cableado.
- **frmBeginnerAutomaticLeft**: vacío como en el original (no resuelve). Si quieres, puedo migrar/implementar la variante "mano izquierda" siguiendo la misma estructura que `frmBeginnerAutomaticRight` pero con el algoritmo espejo — **solo si me lo confirmas explícitamente**, porque eso modificaría/añadiría lógica respecto al original.
- **Compilación**: verificar en Android Studio (Gradle sync). Los imports son estándar de AndroidX.

## 6) Revisión realizada
- Se verificó que los métodos de IA (`RapidMovementWithAI`, `PausedMovementWithAI`, observadores, `DetermineStartDirection`, `DetermineFinishDirection`) mantienen las mismas condiciones y el mismo orden que el C# original.
- Se verificó que las matrices son idénticas.
- Se verificó que los nombres de clases/métodos/campos se conservaron.
