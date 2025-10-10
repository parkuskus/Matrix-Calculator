package datatypes;

import java.util.Scanner;
import helpers.IOHelper;

public class Matrix {
    public Scanner input = new Scanner(System.in);
    public IOHelper io = new IOHelper();
    public int rowEff;
    public int colEff;
    public double [] [] matrix;

    public int getRowCount()
    {
        return this.rowEff;
    }

    public int getColCount()
    {
        return this.colEff;
    }

    public void setElmt(int row, int col, double val)
    {
        if (row >= 0 && row < this.rowEff && col >= 0 && col < this.colEff)
        {
            this.matrix[row][col] = val;
        }
        else
        {
            System.out.println("Error: Indeks di luar batas matrix.");
        }
    }

    /*Konstruktor*/
    public Matrix (int mRow, int nCol)
    {
        this.rowEff = mRow;
        this.colEff = nCol;
        this.matrix = new double[mRow][nCol];
    }

    public Matrix()
    {
        //Input manual <= 11x11
        //Input txt <= 1001x1001
        this.matrix = new double[1001][1001];
        this.rowEff = 0;
        this.colEff = 0;
    }

    private boolean isValidRowInput(String[] rowElmts, int nCol) {
        if (rowElmts.length != nCol) {
            System.out.println("Jumlah input tidak sesuai banyak kolom, masukkan " + nCol + " buah bilangan.");
            return false;
        }

        try {
            for (String element : rowElmts){
                io.parseToDouble(element);
            }
        }

        catch (NumberFormatException e) {
            System.out.println("Ada input yang tidak valid. Ulangi input");
            return false;
        }

        return true;
    }

    /* IO */
    public void readMatrix(int mRow, int nCol) {
        // Membaca matriks dari input user
        this.rowEff = mRow;
        this.colEff = nCol;

        for (int row = 0; row < mRow; row++) {
            boolean valid = false;
            do {
                String line = input.nextLine();
                String[] rowElmts = line.split(" ");

                if (isValidRowInput(rowElmts, this.colEff)) {
                    for (int col = 0; col < this.colEff; col++) {
                        this.matrix[row][col] = io.parseToDouble(rowElmts[col]);
                    }
                    valid = true;
                }
            }
            while (!valid);
        }
    }

    public void writeMatrix(Matrix M){
        for (int i = 0; i < M.rowEff; i++) {
            for (int j = 0; j < M.colEff; j++) {
                System.out.printf("%.3f",M.matrix [i][j]);
                System.out.print(" ");
            }
            System.out.println();
        }
    }

    /*Predicate*/
    public Boolean isMatrixSquare(Matrix M)
    {
        return M.colEff == M.rowEff;
    }

    public Boolean isMatrixIdentity(Matrix M)
    {
        if (!isMatrixSquare(M))
        {
            return false;
        }
        else
        {
            for (int i = 0; i < M.rowEff; i++)
            {
                for (int j = 0; j < M.colEff; j++)
                {
                    if (i == j && M.matrix [i][j] != 1)
                    {
                        return false;
                    }
                    else if (i != j && M.matrix [i][j] != 0)
                    {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public Boolean isMatrixEqual(Matrix M1, Matrix M2) {
        return (M1.rowEff == M2.rowEff && M1.colEff == M2.colEff);
    }

    public Boolean isMatrixZero (Matrix M) {
        int m = M.rowEff;
        int n = M.colEff;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (M.matrix[i][j] != 0) {
                    return false;
                }
            }
        }
        return true;
    }
}


