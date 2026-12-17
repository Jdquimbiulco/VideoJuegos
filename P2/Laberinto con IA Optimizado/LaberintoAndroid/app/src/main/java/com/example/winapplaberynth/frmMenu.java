package com.example.winapplaberynth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class frmMenu extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_frm_menu);

        // Equivalente a frmMenu_Load
        frmMenu_Load();

        Button btnBeginnerManual = findViewById(R.id.btnBeginnerManual);
        Button btnBeginnerAutomatic = findViewById(R.id.btnBeginnerAutomatic);
        Button btnExit = findViewById(R.id.btnExit);
        Button button1 = findViewById(R.id.button1);

        btnBeginnerManual.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnBeginnerManual_Click(v);
            }
        });

        btnBeginnerAutomatic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnBeginnerAutomatic_Click(v);
            }
        });

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnExit_Click(v);
            }
        });

        // El original tiene button1 (Regla de la Mano Izquierda) en el Designer pero sin handler en frmMenu.cs.
        // Se conserva el botón; se conecta a frmBeginnerAutomaticLeft para respetar la intención visible en el menú.
        // (Diferencia explicada: en C# no había wiring; en Android se añade el listener para que el botón sea funcional,
        // manteniendo la clase frmBeginnerAutomaticLeft como destino.)
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(frmMenu.this, frmBeginnerAutomaticLeft.class);
                startActivity(intent);
            }
        });
    }

    private void frmMenu_Load() {
        // Conservado del original (vacío)
    }

    private void btnBeginnerManual_Click(View v) {
        Intent intent = new Intent(frmMenu.this, frmBeginnerManual.class);
        startActivity(intent);
    }

    private void btnBeginnerAutomatic_Click(View v) {
        Intent intent = new Intent(frmMenu.this, frmBeginnerAutomaticRight.class);
        startActivity(intent);
    }

    private void btnExit_Click(View v) {
        // En WinForms: Application.Exit();
        // En Android se cierra la Activity (adaptación necesaria de plataforma).
        finishAffinity();
    }
}
