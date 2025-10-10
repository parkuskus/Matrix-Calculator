package helpers;

import datatypes.*;
public class RankHelper {
    Operators op = new Operators();
    // Fungsi untuk menghitung rank matriks
    public int rank(Matrix M) {
        Matrix mat = op.copyMatrix(M);
        int rank = 0;
        int row = M.rowEff;
        int col = M.colEff;

        boolean[] rowSelected = new boolean[row];
        for (int i = 0; i < col; i++) {
            int j;
            for (j = 0; j < row; j++) {
                if (!rowSelected[j] && Math.abs(mat.matrix[j][i]) != 0.0)
                    break;
            }

            if (j != row) {
                rank++;
                rowSelected[j] = true;
                for (int p = 0; p < row; p++) {
                    if (p != j) {
                        double factor = mat.matrix[p][i] / mat.matrix[j][i];
                        for (int k = i; k < col; k++) {
                            mat.matrix[p][k] -= factor * mat.matrix[j][k];
                        }
                    }
                }
            }
        }
        return rank;
    }

    // Fungsi menentukan jenis solusi SPL
    public int classifySolution(Matrix augmented) {
        int rows = augmented.rowEff;
        int cols = augmented.colEff;
        int n = cols - 1;

        Matrix A = new Matrix(rows, n);
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < n; j++)
                A.matrix[i][j] = augmented.matrix[i][j];

        int rankA = rank(A);
        int rankAb = rank(augmented);

        if (rankA < rankAb) {
            //tidak ada solusi 
            return 0;
        } else if (rankA == n) {
            // solusi tunggal
            return 1;
        } else {
            //tak hingga solusi
            return 2;
        }
    }
}
