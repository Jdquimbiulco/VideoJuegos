package com.example.winapplaberynth;

import android.view.KeyEvent;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Context;

public class Walker
{
    private int[][] mMatrix;
    private int mRow, mColumn;
    private int mM, mN;

    // Adaptación Android (UI): tamaño de paso en píxeles calculado según el tamaño real del laberinto en pantalla.
    // En el original C# era fijo 25. Se conserva 25 como valor por defecto para no alterar la lógica.
    private float mStep = 25f;
    public void setStep(float step) { this.mStep = step; }
    public float getStep() { return mStep; }
    public int getRow() { return mRow; }
    public int getColumn() { return mColumn; }

    // En C# original: Choices mTable; Grammar mElements; (System.Speech.Recognition)
    // En Android no existe System.Speech con Grammar/Choices de escritorio.
    // Se conserva el método InitializeGrammar() como adaptación mínima y
    // ControlSpeechMoves recibe el texto reconocido (String) en lugar de SpeechRecognizedEventArgs.
    private String[] mTable;
    private String[] mElements;

    public String[] getTable() { return mTable; }
    public void setTable(String[] mTable) { this.mTable = mTable; }
    public String[] getElements() { return mElements; }
    public void setElements(String[] mElements) { this.mElements = mElements; }

    public Walker()
    {
        mRow = 0; mColumn = 0;
        mM = 0; mN = 0;
    }

    public void CreateMatrix(int r, int c)
    {
        mMatrix = new int[r][c];
        mM = r; mN = c;
    }

    public void InitializeMatrix(int[][] a)
    {
        int i, j;

        for (i = 0; i < mM; i++)
        {
            for (j = 0; j < mN; j++)
            {
                mMatrix[i][j] = a[i][j];
            }
        }
    }

    public void InitializeRoad()
    {
        mRow = 0; mColumn = 0;
    }

    public void LocalizeStart()
    {
        int i, j;

        for (i = 0; i < mM; i++)
        {
            for (j = 0; j < mN; j++)
            {
                if (mMatrix[i][j] == 2)
                {
                    mRow = i; mColumn = j;
                    return;
                }
            }
        }
    }

    // Adaptación Android: en C# se usaba PictureBox.Left/Top (píxeles de WinForms).
    // En Android se usa ImageView.setX/setY (píxeles/densidad de la vista).
    // Se conserva el desplazamiento de 25 unidades como en el original.
    public void MoveRightSide(ImageView picWalker)
    {
        picWalker.setX(picWalker.getX() + mStep);
        mColumn++;
    }

    public void MoveLeftSide(ImageView picWalker)
    {
        picWalker.setX(picWalker.getX() - mStep);
        mColumn--;
    }

    public void MoveUpSide(ImageView picWalker)
    {
        picWalker.setY(picWalker.getY() - mStep);
        mRow--;
    }

    public void MoveDownSide(ImageView picWalker)
    {
        picWalker.setY(picWalker.getY() + mStep);
        mRow++;
    }

    public void InitializeGrammar()
    {
        // Adaptación: en C# se cargaban Choices/Grammar para SpeechRecognitionEngine.
        // En Android se conserva la lista de comandos como arreglo de strings.
        mTable = new String[] { "right",
                                  "left",
                                  "up",
                                  "down" };
        mElements = mTable;
    }

    // Adaptación Android: KeyEvent.KEYCODE_* en lugar de Keys.* de WinForms.
    // Se conserva la misma lógica y condiciones.
    public void ControlMovesInLaberynth(ImageView picWalker, int keyCode, Context context)
    {
        if (mMatrix[mRow][mColumn] != 3)
        {
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT)
            {
                if (mMatrix[mRow][mColumn + 1] != 0)
                {
                    MoveRightSide(picWalker);
                }
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT)
            {
                if (mMatrix[mRow][mColumn - 1] != 0)
                {
                    MoveLeftSide(picWalker);
                }
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP)
            {
                if (mMatrix[mRow - 1][mColumn] != 0)
                {
                    MoveUpSide(picWalker);
                }
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN)
            {
                if (mMatrix[mRow + 1][mColumn] != 0)
                {
                    MoveDownSide(picWalker);
                }
            }
            if (mMatrix[mRow][mColumn] == 3)
            {
                Toast.makeText(context, "Felicitaciones, buen trabajo.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Adaptación Android: en C# recibía (PictureBox, TextBox, SpeechRecognizedEventArgs).
    // Aquí recibe el texto reconocido (recognizedText) para conservar la misma lógica de comparación.
    public void ControlSpeechMoves(ImageView picWalker,
                                   TextView txtData,
                                   String recognizedText)
    {
        if (recognizedText.equals("right"))
        {
            if (mMatrix[mRow][mColumn + 1] != 0)
            {
                MoveRightSide(picWalker);
            }
        }
        else if (recognizedText.equals("left"))
        {
            if (mMatrix[mRow][mColumn - 1] != 0)
            {
                MoveLeftSide(picWalker);
            }
        }
        else if (recognizedText.equals("up"))
        {
            if (mMatrix[mRow - 1][mColumn] != 0)
            {
                MoveUpSide(picWalker);
            }
        }
        else if (recognizedText.equals("down"))
        {
            if (mMatrix[mRow + 1][mColumn] != 0)
            {
                MoveDownSide(picWalker);
            }
        }
        else
        {
            txtData.setText(txtData.getText().toString() + " " + recognizedText);
        }
    }

}
