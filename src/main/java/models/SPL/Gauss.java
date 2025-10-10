package models.SPL;
import datatypes.Matrix;
import datatypes.Operators;
import helpers.OBE;
import helpers.FormatOBEGauss;

public class Gauss {
    
    public FormatOBEGauss forwardElimination(Matrix matrix) {
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);
        int countMultiply = 0;
        int countSwitch = 0;
        double[] multiplierList = new double[res.rowEff];
        
        int currRow = 0;

        // Loop col
        // Print matrix awal
        System.out.println("======================================================================");
        System.out.println("Memulai Eliminasi Maju untuk mendapatkan bentuk Matriks Eselon Baris (REF)");
        System.out.println("Matriks Awal:");
        res.writeMatrix(res);
        for (int col = 0; col < res.colEff - 1 && currRow < res.rowEff; col++) {
            
            // Cari baris dgn elemen terbesar
            int rowMax = currRow;
            double maxEl = Math.abs(res.matrix[currRow][col]);
            
            for (int k = currRow + 1; k < res.rowEff; k++) {
                if (Math.abs(res.matrix[k][col]) > maxEl) {
                    maxEl = Math.abs(res.matrix[k][col]);
                    rowMax = k;
                }
            }
            //Skip jika semua di kolom nol
            if (Math.abs(maxEl) == 0) {
                System.out.println("Kolom " + col + " tidak memiliki pivot (variabel bebas)");
                continue;
            }
            
            // Swap rows
            if (rowMax != currRow) {
                res = obe.swapRows(res, currRow, rowMax);
                System.out.println("Menukar baris " + currRow + " dengan baris " + rowMax);
                res.writeMatrix(res);
                countSwitch++;
            }
            
            // Eliminasi baris di bawah pivot
            for (int k = currRow + 1; k < res.rowEff; k++) {
                double factor = res.matrix[k][col] / res.matrix[currRow][col];
                res = obe.subMultiplyRow(res, k, currRow, factor);
                System.out.printf("Mengurangi baris %d dengan baris %d dikali %.3f\n", k+1, currRow+1, factor);
                res.writeMatrix(res);
                countMultiply++;
            }
            
            currRow++; // Pindah ke baris berikutnya untuk pivot berikutnya
        }
        
        return new FormatOBEGauss(res, multiplierList, countSwitch, countMultiply);
    }
    
    public double[] backwardSubstitution(Matrix matrix) {
        Operators op = new Operators();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.colEff - 1]; // Jumlah variabel
        
        // Identifikasi posisi pivot untuk setiap baris
        int[] pivotCols = new int[res.rowEff];
        for (int i = 0; i < res.rowEff; i++) {
            pivotCols[i] = -1; // Default: tidak ada pivot
            for (int j = 0; j < res.colEff - 1; j++) {
                if (Math.abs(res.matrix[i][j]) > 1e-10) {
                    pivotCols[i] = j;
                    break;
                }
            }
        }
        
        // Backward substitution dari bawah ke atas
        for (int i = res.rowEff - 1; i >= 0; i--) {
            int pivotCol = pivotCols[i];
            if (pivotCol == -1) continue;
            
            solutions[pivotCol] = res.matrix[i][res.colEff - 1];
            
            for (int j = pivotCol + 1; j < res.colEff - 1; j++) {
                solutions[pivotCol] -= res.matrix[i][j] * solutions[j];
            }
            
            solutions[pivotCol] /= res.matrix[i][pivotCol];
        }
        
        return solutions;
    }

    public double[] gaussMethod(Matrix matrix) {
        Operators op = new Operators();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.colEff - 1];
        FormatOBEGauss hasil = forwardElimination(res);
        solutions = backwardSubstitution(hasil.getHasilMatrix());
        return solutions;
    } 
}