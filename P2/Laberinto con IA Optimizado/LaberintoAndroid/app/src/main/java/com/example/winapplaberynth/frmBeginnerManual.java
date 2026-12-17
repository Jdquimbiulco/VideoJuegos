package com.example.winapplaberynth;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class frmBeginnerManual extends AppCompatActivity {

    private Walker ObjectWalker = new Walker();

    // Adaptación Android: en C# se usaban SpeechSynthesizer/PromptBuilder/SpeechRecognitionEngine (System.Speech).
    // En Android se usa RecognizerIntent (speech-to-text del sistema) y opcionalmente TextToSpeech.
    // Se mantienen los nombres de campos para conservar la estructura del original.
    private Object mSynthesizer = null;
    private Object mPrompt = null;
    private Object mRecognition = null;

    private static final int REQ_SPEECH = 1001;

    private int[][] mMatrix = new int[][] {
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0},
            {0,0,1,1,1,1,1,1,1,1,1,1,1,1,1,0,1,0,0},
            {0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0},
            {0,0,1,1,1,1,1,0,1,1,1,1,1,1,1,1,1,0,0},
            {0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0},
            {0,0,1,0,1,1,1,1,1,1,1,1,1,1,1,1,1,0,0},
            {0,0,1,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,1,0,1,1,1,1,1,1,1,1,1,1,1,1,1,0,0},
            {0,0,1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0},
            {0,0,1,0,1,1,1,1,1,1,0,1,1,1,1,1,1,0,0},
            {0,0,1,0,0,0,0,0,0,1,0,0,0,0,1,0,0,0,0},
            {0,0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0,0},
            {0,0,1,0,0,0,0,0,0,1,0,0,0,0,0,0,1,0,0},
            {0,0,1,0,1,1,1,1,1,1,0,1,1,1,1,1,1,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}
    };

    private ImageView picWalker;
    private TextView txtData;
    private ImageView picLaberynth;

    // Ajuste de escala para que el tablero (475x475 del original) y el paso (25) encajen en pantalla.
    private float mScale = 1f;
    private int mStartRow = 0;
    private int mStartCol = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_frm_beginner_manual);

        picWalker = findViewById(R.id.picWalker);
        txtData = findViewById(R.id.txtData);
        picLaberynth = findViewById(R.id.picLaberynth);

        // Equivalente a frmLaberynth_Load
        frmLaberynth_Load();
        setupBoardScaling();

        // Botones de dirección: adaptación necesaria en Android (no hay teclado físico por defecto).
        // Conservan la lógica original llamando a ControlMovesInLaberynth con el KeyCode equivalente.
        Button btnUp = findViewById(R.id.btnUp);
        Button btnDown = findViewById(R.id.btnDown);
        Button btnLeft = findViewById(R.id.btnLeft);
        Button btnRight = findViewById(R.id.btnRight);
        Button btnSpeech = findViewById(R.id.btnSpeech);

        btnUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectWalker.ControlMovesInLaberynth(picWalker, KeyEvent.KEYCODE_DPAD_UP, frmBeginnerManual.this);
            }
        });
        btnDown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectWalker.ControlMovesInLaberynth(picWalker, KeyEvent.KEYCODE_DPAD_DOWN, frmBeginnerManual.this);
            }
        });
        btnLeft.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectWalker.ControlMovesInLaberynth(picWalker, KeyEvent.KEYCODE_DPAD_LEFT, frmBeginnerManual.this);
            }
        });
        btnRight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectWalker.ControlMovesInLaberynth(picWalker, KeyEvent.KEYCODE_DPAD_RIGHT, frmBeginnerManual.this);
            }
        });

        btnSpeech.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StartSpeech();
            }
        });
    }

    private void StartSpeech() {
        ObjectWalker.InitializeGrammar();

        // Adaptación: en C# se configuraba SpeechRecognitionEngine con Grammar y RecognizeAsync.
        // En Android se lanza RecognizerIntent. El resultado llega en onActivityResult
        // y se procesa con la misma lógica de ControlSpeechMoves.
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say: right, left, up, down");
            startActivityForResult(intent, REQ_SPEECH);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Speech recognition no disponible en este dispositivo.", Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            return;
        }
    }

    // Equivalente a MRecognition_SpeechRecognized
    private void MRecognition_SpeechRecognized(String recognizedText) {
        ObjectWalker.ControlSpeechMoves(picWalker, txtData, recognizedText);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                // Tomamos el primer resultado y lo normalizamos a minúsculas para comparar con la gramática original.
                String recognizedText = results.get(0).toLowerCase(Locale.ENGLISH).trim();
                MRecognition_SpeechRecognized(recognizedText);
            }
        }
    }

    private void frmLaberynth_Load() {
        ObjectWalker.CreateMatrix(19, 19);
        ObjectWalker.InitializeMatrix(mMatrix);
        ObjectWalker.InitializeRoad();
        ObjectWalker.LocalizeStart();

        // Localizar inicio para posicionar el walker en la celda correcta (valor 2) al escalar.
        mStartRow = 0; mStartCol = 0;
        for (int i = 0; i < 19; i++) {
            for (int j = 0; j < 19; j++) {
                if (mMatrix[i][j] == 2) {
                    mStartRow = i; mStartCol = j;
                }
            }
        }

        // En el original se llamaba StartSpeech() al cargar.
        // En Android no se lanza automáticamente para no abrir el diálogo de voz sin acción del usuario;
        // se mantiene disponible mediante el botón btnSpeech. (Adaptación de plataforma.)
    }

    private void setupBoardScaling() {
        final View board = findViewById(R.id.board);
        board.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                board.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                int available = board.getWidth();
                if (available <= 0) return;

                // Ajustar el laberinto a un cuadrado que quepa en el ancho disponible (19 celdas).
                int size = available;
                ViewGroup.LayoutParams mazeLp = picLaberynth.getLayoutParams();
                mazeLp.width = size;
                mazeLp.height = size;
                picLaberynth.setLayoutParams(mazeLp);

                final int finalSize = size;
                picLaberynth.post(new Runnable() {
                    @Override
                    public void run() {
                        // Escala respecto al diseño original (475x475) => 19 celdas * 25px.
                        mScale = finalSize / 475f;
                        float step = finalSize / 19f; // mismo resultado (475/19=25)
                        ObjectWalker.setStep(step);

                        // Ajustar tamaño del walker proporcionalmente (25x25 original)
                        ViewGroup.LayoutParams lp = picWalker.getLayoutParams();
                        lp.width = Math.max(1, Math.round(25f * mScale));
                        lp.height = Math.max(1, Math.round(25f * mScale));
                        picWalker.setLayoutParams(lp);

                        // Posicionar walker alineado a la celda de inicio (col,row) dentro del tablero.
                        float startX = picLaberynth.getX() + (mStartCol * step);
                        float startY = picLaberynth.getY() + (mStartRow * step);
                        picWalker.setX(startX);
                        picWalker.setY(startY);
                    }
                });
            }
        });
    }

    // Equivalente a frmLaberynth_KeyDown (para teclados físicos / emulador)
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                || keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
            ObjectWalker.ControlMovesInLaberynth(picWalker, keyCode, this);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void picWalker_Click(View v) {
        // Conservado del original (vacío)
    }
}
