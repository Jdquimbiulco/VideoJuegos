package com.example.winapplaberynth;

import android.widget.ImageView;
import android.widget.TextView;

public class NonPlayerCharacter // NPC (Computer AI)
{
    // Data Members - Atributes.
    private int[][] mMatrix;
    private int mRow, mColumn;
    private int mM, mN;

    private Direction mDirection;
    private int mMiliseconds;

    // Adaptación Android (UI): tamaño de paso en píxeles calculado según el tamaño real del laberinto en pantalla.
    // En el original C# era fijo 25. Se conserva 25 como valor por defecto para no alterar la lógica.
    private float mStep = 25f;
    public void setStep(float step) { this.mStep = step; }
    public float getStep() { return mStep; }
    public int getRow() { return mRow; }
    public int getColumn() { return mColumn; }

    // Constructor without parameters.
    public NonPlayerCharacter()
    {
        mRow = 0; mColumn = 0;
        mM = 0; mN = 0;
        // 1000 milisegundos = 1 seg
        // 100 milisegundos = 1/10 seg
        mMiliseconds = 100;
    }
    // ObjectNPC.CreateMatrix(19, 19);
    // r = 19; c = 19;
    public void CreateMatrix(int r, int c)
    {
        mMatrix = new int[r][c];
        mM = r; mN = c;
    }

    // ObjectNPC.InitializeMatrix(mMatrix);
    // a = mMatrix;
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

    // ObjectWalker.InitializeRoad();
    public void InitializeRoad()
    {
        mRow = 0; mColumn = 0;
    }

    // ObjectNPC.LocalizeStart();
    // mRow = 1; mColumn = 2;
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
                }
            }
        }
    }

    // Adaptación Android: PictureBox.Left/Top -> ImageView.setX/setY.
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

    public void DetermineStartDirection()
    {
        if (mMatrix[mRow][mColumn + 1] != 0)
        {
            mDirection = Direction.Right;
        }
        if (mMatrix[mRow][mColumn - 1] != 0)
        {
            mDirection = Direction.Left;
        }
        if (mMatrix[mRow - 1][mColumn] != 0)
        {
            mDirection = Direction.Up;
        }
        if (mMatrix[mRow + 1][mColumn] != 0)
        {
            mDirection = Direction.Down;
        }
    }

    public void InitializeRapidMovement(ImageView picWalker)
    {
        DetermineStartDirection();

        switch (mDirection)
        {
            case Down:
                MoveDownSide(picWalker);
                break;
            case Up:
                MoveUpSide(picWalker);
                break;
            case Right:
                MoveRightSide(picWalker);
                break;
            case Left:
                MoveLeftSide(picWalker);
                break;
        }
    }

    // ObjectNPC.InitializePausedMovement(txtDirection, picWalker);
    // txtDirection = txtDirection; picWalker = picWalker;
    // Adaptación Android: TextBox -> TextView. Thread.Sleep se conserva.
    // NOTA: Thread.Sleep en el hilo UI de Android bloquea la interfaz.
    // Se mantiene por fidelidad; el uso recomendado en Android es el Timer (tmrBeginner)
    // como ya hace frmBeginnerAutomaticRight.
    public void InitializePausedMovement(TextView txtDirection,
                                         ImageView picWalker)
    {
        DetermineStartDirection();

        switch (mDirection)
        {
            case Down:
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                txtDirection.setText(mDirection.toString());
                break;
            case Up:
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                txtDirection.setText(mDirection.toString());
                break;
            case Right:
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                txtDirection.setText(mDirection.toString());
                break;
            case Left:
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                txtDirection.setText(mDirection.toString());
                break;
        }
    }

    public boolean DetermineFinishDirection(ImageView picWalker)
    {
        if (mMatrix[mRow][mColumn + 1] == 3)
        {
            mDirection = Direction.Right;
            MoveRightSide(picWalker);
            return true;
        }
        else if (mMatrix[mRow][mColumn - 1] == 3)
        {
            mDirection = Direction.Left;
            MoveLeftSide(picWalker);
            return true;
        }
        else if (mMatrix[mRow - 1][mColumn] == 3)
        {
            mDirection = Direction.Up;
            MoveUpSide(picWalker);
            return true;
        }
        else if (mMatrix[mRow + 1][mColumn] == 3)
        {
            mDirection = Direction.Down;
            MoveDownSide(picWalker);
            return true;
        }
        else
            return false;
    }

    // Observers (Watchers) - Observadores (Vigilantes)
    public boolean ObserveRightSide()
    {
        if (mMatrix[mRow][mColumn + 1] != 0)
            return true;
        else
            return false;
    }

    public boolean ObserveLeftSide()
    {
        if (mMatrix[mRow][mColumn - 1] != 0)
            return true;
        else
            return false;
    }

    public boolean ObserveUpSide()
    {
        if (mMatrix[mRow - 1][mColumn] != 0)
            return true;
        else
            return false;
    }

    public boolean ObserveDownSide()
    {
        if (mMatrix[mRow + 1][mColumn] != 0)
            return true;
        else
            return false;
    }

    public void RapidMovementWithAI(ImageView picWalker)
    {
        if (mDirection == Direction.Right)
        {
            if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveUpSide() == true && ObserveDownSide() == false && ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveUpSide() == true && ObserveDownSide() == false && ObserveRightSide() == false)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
        }

        if (mDirection == Direction.Left)
        {
            if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == true && ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == true && ObserveLeftSide() == false)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveLeftSide() == false)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
        }

        if (mDirection == Direction.Up)
        {
            if (ObserveLeftSide() == false && ObserveRightSide() == false && ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveLeftSide() == true && ObserveRightSide() == false && ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveLeftSide() == true && ObserveUpSide() == false && ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveRightSide() == false && ObserveLeftSide() == false)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
        }

        if (mDirection == Direction.Down)
        {
            if (ObserveLeftSide() == false && ObserveRightSide() == false && ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveLeftSide() == false && ObserveRightSide() == true && ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveLeftSide() == false && ObserveDownSide() == false && ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveDownSide() == false && ObserveRightSide() == false && ObserveLeftSide() == false)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
        }

    }

    // ObjectNPC.PausedMovementWithAI(txtDirection, picWalker);
    // txtDirection = txtDirection; picWalker = picWalker;
    // Adaptación Android: TextBox -> TextView. Thread.Sleep -> Thread.sleep (con try/catch).
    // NOTA: bloquear el hilo UI en Android no es recomendable; se conserva por fidelidad.
    public void PausedMovementWithAI(TextView txtDirection,
                                     ImageView picWalker)
    {
        if (mDirection == Direction.Right)
        {
            if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == true && 
                ObserveDownSide() == false && 
                ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == true && 
                ObserveDownSide() == false && 
                ObserveRightSide() == false)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        if (mDirection == Direction.Left)
        {
            if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == true && 
                ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == true && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        if (mDirection == Direction.Up)
        {
            if (ObserveLeftSide() == false && 
                ObserveRightSide() == false && 
                ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == true && 
                ObserveRightSide() == false && 
                ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == true && 
                ObserveUpSide() == false && 
                ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveRightSide() == false && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        if (mDirection == Direction.Down)
        {
            if (ObserveLeftSide() == false && 
                ObserveRightSide() == false && 
                ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == false && 
                ObserveRightSide() == true && 
                ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == false && 
                ObserveDownSide() == false && 
                ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveDownSide() == false && 
                ObserveRightSide() == false && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        ////////////////////////
        ////////////////////////
    }

    // -------------------------------------------------------------------------
    // ADICIÓN (NO EXISTÍA EN EL CÓDIGO ORIGINAL C#):
    // El frmBeginnerAutomaticLeft original estaba vacío (sin lógica). A petición
    // explícita del usuario se implementa la variante "Regla de la Mano Izquierda"
    // como espejo de la lógica original de RapidMovementWithAI (Regla de la Mano
    // Derecha), conservando la misma estructura, nombres y estilo. No se modifica
    // ningún método original.
    // -------------------------------------------------------------------------
    public void RapidMovementWithAI_Left(ImageView picWalker)
    {
        if (mDirection == Direction.Right)
        {
            if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == true && ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == true && ObserveRightSide() == false)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
        }

        if (mDirection == Direction.Left)
        {
            if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveUpSide() == true && ObserveDownSide() == false && ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveUpSide() == true && ObserveDownSide() == false && ObserveLeftSide() == false)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveDownSide() == false && ObserveLeftSide() == false)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
        }

        if (mDirection == Direction.Up)
        {
            if (ObserveLeftSide() == false && ObserveRightSide() == false && ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveLeftSide() == false && ObserveRightSide() == true && ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
            else if (ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveLeftSide() == false && ObserveUpSide() == false && ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveUpSide() == false && ObserveRightSide() == false && ObserveLeftSide() == false)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
        }

        if (mDirection == Direction.Down)
        {
            if (ObserveLeftSide() == false && ObserveRightSide() == false && ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveLeftSide() == true && ObserveRightSide() == false && ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
            }
            else if (ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                MoveRightSide(picWalker);
            }
            else if (ObserveLeftSide() == true && ObserveDownSide() == false && ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                MoveLeftSide(picWalker);
            }
            else if (ObserveDownSide() == false && ObserveRightSide() == false && ObserveLeftSide() == false)
            {
                mDirection = Direction.Up;
                MoveUpSide(picWalker);
            }
        }

    }

    // ADICIÓN (NO EXISTÍA EN EL CÓDIGO ORIGINAL C#): variante mano izquierda de PausedMovementWithAI.
    public void PausedMovementWithAI_Left(TextView txtDirection,
                                          ImageView picWalker)
    {
        if (mDirection == Direction.Right)
        {
            if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == true && 
                ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == true && 
                ObserveRightSide() == false)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        if (mDirection == Direction.Left)
        {
            if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == true && 
                ObserveDownSide() == false && 
                ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == true && 
                ObserveDownSide() == false && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveDownSide() == false && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        if (mDirection == Direction.Up)
        {
            if (ObserveLeftSide() == false && 
                ObserveRightSide() == false && 
                ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == false && 
                ObserveRightSide() == true && 
                ObserveUpSide() == true)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == true)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == false && 
                ObserveUpSide() == false && 
                ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveUpSide() == false && 
                ObserveRightSide() == false && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        if (mDirection == Direction.Down)
        {
            if (ObserveLeftSide() == false && 
                ObserveRightSide() == false && 
                ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == true && 
                ObserveRightSide() == false && 
                ObserveDownSide() == true)
            {
                mDirection = Direction.Down;
                txtDirection.setText(mDirection.toString());
                MoveDownSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveRightSide() == true)
            {
                mDirection = Direction.Right;
                txtDirection.setText(mDirection.toString());
                MoveRightSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveLeftSide() == true && 
                ObserveDownSide() == false && 
                ObserveRightSide() == false)
            {
                mDirection = Direction.Left;
                txtDirection.setText(mDirection.toString());
                MoveLeftSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            else if (ObserveDownSide() == false && 
                ObserveRightSide() == false && 
                ObserveLeftSide() == false)
            {
                mDirection = Direction.Up;
                txtDirection.setText(mDirection.toString());
                MoveUpSide(picWalker);
                try { Thread.sleep(mMiliseconds); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
        }

        ////////////////////////
        ////////////////////////
    }

}
