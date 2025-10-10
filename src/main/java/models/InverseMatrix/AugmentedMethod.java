package models.InverseMatrix;

import datatypes.*;
import helpers.OBE;

public class AugmentedMethod {
    Operators op = new Operators();
    OBE obe = new OBE();
    
    private static final double EPSILON = 1e-10;

    public Matrix InverseMatrix(Matrix M) {
        System.out.println("Memulai Perhitungan Invers Matriks A menggunakan Metode Matriks Augmentasi [A | I].");

        int m = M.rowEff;
        Matrix augmented = new Matrix(m, 2*m);
        Matrix identity = op.makeIdentityMatrix(m);

        //Bentuk [A | I]
        System.out.println("Membangun Matriks Augmentasi [A | I].");
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                augmented.matrix[i][j] = M.matrix[i][j];
                augmented.matrix[i][j + m] = identity.matrix[i][j];
            }
        }
        System.out.printf("Matriks Augmentasi awal: %d x %d.\n", m, 2*m);

        //Eliminasi Gauss-Jordan Manual
        System.out.println("Melakukan Eliminasi Gauss-Jordan pada [A | I].");
        Matrix res = op.copyMatrix(augmented);
        
        // Forward Elimination dengan Partial Pivoting
        for (int col = 0; col < m; col++) {
            System.out.printf("\n--- Memproses kolom %d ---\n", col);
            
            // Cari pivot terbesar di current column 
            int pivotRow = col;
            double maxPivot = Math.abs(res.matrix[col][col]);
            
            for (int row = col + 1; row < m; row++) {
                if (Math.abs(res.matrix[row][col]) > maxPivot) {
                    maxPivot = Math.abs(res.matrix[row][col]);
                    pivotRow = row;
                }
            }
            
            // Cek apakah pivot nol (matriks singular)
            if (Math.abs(maxPivot) < EPSILON) {
                System.out.printf("ERROR: Pivot di kolom %d adalah nol (%.10e).\n", col, maxPivot);
                System.out.println("Matriks singular, tidak dapat diinvers.");
                return null;
            }
            
            // Swap baris jika perlu
            if (pivotRow != col) {
                System.out.printf("Menukar baris %d dengan baris %d (pivot = %.6f)\n", 
                                col + 1, pivotRow + 1, maxPivot);
                res = obe.swapRows(res, col, pivotRow);
            }
            
            // Normalisasi baris pivot (membuat pivot = 1)
            double pivot = res.matrix[col][col];
            System.out.printf("Normalisasi baris %d (dibagi %.6f)\n", col + 1, pivot);
            for (int j = 0; j < 2 * m; j++) {
                res.matrix[col][j] /= pivot;
            }
            
            // Eliminasi baris di bawah pivot (Forward)
            for (int row = col + 1; row < m; row++) {
                double factor = res.matrix[row][col];
                if (Math.abs(factor) > EPSILON) {
                    System.out.printf("Eliminasi baris %d: R%d = R%d - (%.3f) * R%d\n", 
                                    row + 1, row + 1, row + 1, factor, col + 1);
                    res = obe.subMultiplyRow(res, row, col, factor);
                }
            }
        }
        
        System.out.println("\n--- Forward Elimination selesai, memulai Backward Elimination ---");
        
        // Backward Elimination 
        for (int col = m - 1; col >= 0; col--) {
            System.out.printf("\n--- Eliminasi kolom %d (backward) ---\n", col);
            
            // Eliminasi baris di atas pivot
            for (int row = col - 1; row >= 0; row--) {
                double factor = res.matrix[row][col];
                if (Math.abs(factor) > EPSILON) {
                    System.out.printf("Eliminasi baris %d: R%d = R%d - (%.3f) * R%d\n", 
                                    row + 1, row + 1, row + 1, factor, col + 1);
                    res = obe.subMultiplyRow(res, row, col, factor);
                }
            }
        }
        
        System.out.println("\n--- Gauss-Jordan selesai ---");

        
        System.out.println("Memverifikasi bahwa bagian kiri adalah matriks identitas.");
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                double expected = (i == j) ? 1.0 : 0.0;
                double actual = res.matrix[i][j];
                
                if (Math.abs(actual - expected) > EPSILON) {
                    System.out.printf("WARNING: Elemen [%d][%d] = %.10e (seharusnya %.1f)\n", 
                                    i, j, actual, expected);
                }
            }
        }
        System.out.println("Verifikasi selesai.");

        //Ekstrak Matriks Invers 
        System.out.println("Mengekstrak bagian kanan (Invers A) dari Matriks [I | A_inv].");
        Matrix inverse = new Matrix(m, m);
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                inverse.matrix[i][j] = res.matrix[i][j + m];
            }
        }

        //Pembulatan error
        op.errorRounding(inverse);
        
        System.out.println("Invers matriks berhasil dihitung.");
        return inverse;
    }
}