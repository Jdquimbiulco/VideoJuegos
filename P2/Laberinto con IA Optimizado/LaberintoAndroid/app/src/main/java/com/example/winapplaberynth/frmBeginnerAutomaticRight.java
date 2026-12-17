package com.example.winapplaberynth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.appcompat.app.AppCompatActivity;

public class frmBeginnerAutomaticRight extends AppCompatActivity {

    private NonPlayerCharacter ObjectNPC = new NonPlayerCharacter();
    private int[][] mMatrix = new int[][] {
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // fil=0; col=0;
            {0,0,2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // fil = 1; col = 2;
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
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0},//fil = 17; col = 16;
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}
    };

    private ImageView picWalker;
    private TextView txtData;
    private TextView txtDirection;
    private Button btnSolve;
    private Button btnExit;
    private ImageView picLaberynth;

    // Ajuste de escala para que el tablero (475x475 del original) y el paso (25) encajen en pantalla.
    private float mScale = 1f;
    private int mStartRow = 0;
    private int mStartCol = 0;

    // Adaptación Android: en WinForms se usaba Timer (tmrBeginner) de System.Windows.Forms.
    // En Android se usa Handler + Runnable para ejecutar en el hilo UI de forma periódica.
    // Se conserva el nombre tmrBeginner (como campo) y el intervalo de 50 ms del original.
    private Handler tmrBeginner = new Handler(Looper.getMainLooper());
    private boolean tmrBeginnerEnabled = false;
    private final int tmrBeginnerInterval = 50;
    private final Runnable tmrBeginner_Tick = new Runnable() {
        @Override
        public void run() {
            if (!tmrBeginnerEnabled) {
                return;
            }
            // Lógica original del tick:
            ObjectNPC.RapidMovementWithAI(picWalker);
            if (ObjectNPC.DetermineFinishDirection(picWalker)) {
                tmrBeginnerEnabled = false;
                Toast.makeText(frmBeginnerAutomaticRight.this, "Haz llegado al final", Toast.LENGTH_SHORT).show();
                return;
            }
            tmrBeginner.postDelayed(this, tmrBeginnerInterval);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_frm_beginner_automatic_right);

        picWalker = findViewById(R.id.picWalker);
        txtData = findViewById(R.id.txtData);
        txtDirection = findViewById(R.id.txtDirection);
        btnSolve = findViewById(R.id.btnSolve);
        btnExit = findViewById(R.id.btnExit);
        picLaberynth = findViewById(R.id.picLaberynth);

        // Equivalente a frmBeginnerAutomatic_Load
        frmBeginnerAutomatic_Load(null);
        setupBoardScaling();

        btnSolve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnSolve_Click(v);
            }
        });

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnExit_Click(v);
            }
        });
    }

    private void frmBeginnerAutomatic_Load(Bundle savedInstanceState) {
        ObjectNPC.CreateMatrix(19, 19);
        ObjectNPC.InitializeMatrix(mMatrix);
        ObjectNPC.InitializeRoad();

        // Localizar inicio para posicionar el walker en la celda correcta (valor 2) al escalar.
        mStartRow = 0; mStartCol = 0;
        for (int i = 0; i < 19; i++) {
            for (int j = 0; j < 19; j++) {
                if (mMatrix[i][j] == 2) {
                    mStartRow = i; mStartCol = j;
                }
            }
        }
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
                        float step = finalSize / 19f;
                        ObjectNPC.setStep(step);

                        // Ajustar tamaño del walker proporcionalmente (25x25 original)
                        ViewGroup.LayoutParams lp = picWalker.getLayoutParams();
                        lp.width = Math.max(1, Math.round(25f * mScale));
                        lp.height = Math.max(1, Math.round(25f * mScale));
                        picWalker.setLayoutParams(lp);

                        // Posicionar walker alineado a la celda de inicio (col,row) dentro del tablero.
                        resetWalkerToStart();
                    }
                });
            }
        });
    }

    private void resetWalkerToStart() {
        float step = (picLaberynth.getWidth() > 0) ? (picLaberynth.getWidth() / 19f) : (25f * mScale);
        float startX = picLaberynth.getX() + (mStartCol * step);
        float startY = picLaberynth.getY() + (mStartRow * step);
        picWalker.setX(startX);
        picWalker.setY(startY);
    }

    private void btnSolve_Click(View v) {
        // Reinicio visual/lógico al inicio para que la simulación sea consistente (adaptación de UI).
        tmrBeginnerEnabled = false;
        tmrBeginner.removeCallbacks(tmrBeginner_Tick);
        resetWalkerToStart();

        ObjectNPC.LocalizeStart();
        ObjectNPC.InitializeRapidMovement(picWalker);
        // tmrBeginner.Enabled = true; (original)
        tmrBeginnerEnabled = true;
        tmrBeginner.postDelayed(tmrBeginner_Tick, tmrBeginnerInterval);

        //ObjectNPC.LocalizeStart();

        //ObjectNPC.InitializeRapidMovement(picWalker);
        //do
        //{
        //    ObjectNPC.RapidMovementWithAI(picWalker);
        //} while (!ObjectNPC.DetermineFinishDirection(picWalker));

        //ObjectNPC.InitializePausedMovement(txtDirection, picWalker);
        //do
        //{
        //    ObjectNPC.PausedMovementWithAI(txtDirection, picWalker);
        //} while (!ObjectNPC.DetermineFinishDirection(picWalker));
    }

    private void btnExit_Click(View v) {
        // Close(); (original WinForms)
        tmrBeginnerEnabled = false;
        tmrBeginner.removeCallbacks(tmrBeginner_Tick);
        finish();
    }

    private void txtDirection_TextChanged() {
        // Conservado del original (vacío)
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Asegura detener el "timer" al destruir la Activity (adaptación de ciclo de vida Android).
        tmrBeginnerEnabled = false;
        tmrBeginner.removeCallbacks(tmrBeginner_Tick);
    }
}
