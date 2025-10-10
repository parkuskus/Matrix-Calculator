package helpers;

import datatypes.Matrix;
import datatypes.Operators;

public class OBE {
    Operators op = new Operators();
    // Operasi Baris Elementer (OBE)
    public Matrix swapRows (Matrix M, int row1, int row2)
    {
        Matrix res = op.copyMatrix(M);

        double[] temp = res.matrix[row1];
        res.matrix[row1] = res.matrix[row2];
        res.matrix[row2] = temp;

        return res;
    }
    // Mengalikan baris dengan konstanta
    public Matrix multiplyRowByConst (Matrix M, int row, double x)
    {
        Matrix res = op.copyMatrix(M);

        for (int j = 0; j < res.colEff; j++)
        {
            res.matrix[row][j] *= x;
        }

        return res;
    }
    // Mengurangi baris1 dengan baris2 dikali konstanta
    public Matrix subMultiplyRow (Matrix M, int row1, int row2, double x)
    {
        Matrix res = op.copyMatrix(M);

        for (int j = 0; j < res.colEff; j++)
        {
            res.matrix[row1][j] -= res.matrix[row2][j] * x;
        }
        return res;
    }
    // Memindahkan baris dengan pivot 0 ke bawah
   public Matrix pivotZeroRows(Matrix M) {
       Matrix res = op.copyMatrix(M);

       int row = 0;
       for (int col = 0; col < res.colEff && row < res.rowEff; col++) {
           if (res.matrix[row][col] == 0) {
               for (int r = row + 1; r < res.rowEff; r++) {
                   if (res.matrix[r][col] != 0) {
                       res = swapRows(res, row, r);
                       break;
                   }
               }
           }

           if (res.matrix[row][col] != 0) {
               row++;
           }
       }
       return res;
   }
}
