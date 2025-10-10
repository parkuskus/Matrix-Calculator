package models.Interpolasi;

import java.util.Scanner;
import datatypes.Matrix;
import datatypes.Operators;
import models.SPL.GaussJordan;
import models.InverseMatrix.AdjointMatrix;

public class BezierInterpolation {
    public Operators op = new Operators();
    public GaussJordan gj = new GaussJordan();
    public AdjointMatrix ad = new AdjointMatrix();
    public Scanner input = new Scanner(System.in);
    
    public Matrix[] buildBezierSPL(Matrix samples) {
        int n = samples.getRowCount();  // jumlah titik sampel (S0, S1, ..., Sn)
        int m = n - 1;                  // jumlah titik kontrol internal yang dicari (B1, ..., B{n-1})

        System.out.printf("Memulai Pembentukan SPL Bezier (N=%d titik sampel, M=%d persamaan/variabel).\n", n, m);

        //Matriks T (Tridiagonal)
        System.out.printf("Membangun Matriks Koefisien Tridiagonal T (%dx%d).\n", m, m);
        Matrix T = new Matrix(m, m);
        for (int i = 0; i < m; i++) {
            System.out.printf("-> Mengisi Baris ke-%d: ", i + 1);
            if (i > 0) {
                T.setElmt(i, i - 1, 1);
                System.out.print("Sub-diagonal=1, ");
            }
            T.setElmt(i, i, 4);
            System.out.print("Diagonal=4, ");
            if (i < m - 1) {
                T.setElmt(i, i + 1, 1);
                System.out.print("Super-diagonal=1");
            }
            System.out.println();
        }

        //Membangun Matriks Hasil (Sisi Kanan)
        System.out.println("Membangun Matriks Hasil Sx (Absis) dan Sy (Ordinat).");
        // Pisah absis dan ordinat titik sampel
        Matrix Sx = new Matrix(m, 1);
        Matrix Sy = new Matrix(m, 1);

        for (int i = 0; i < m; i++) {
            double valX, valY;
            
            if (i == 0) {
                // Baris pertama: 6*S1 - S0
                valX = (6 * samples.matrix[1][0]) - samples.matrix[0][0];
                valY = (6 * samples.matrix[1][1]) - samples.matrix[0][1];
                System.out.printf("-> Baris 1: 6*S1 - S0. (Sx = %.3f, Sy = %.3f)\n", valX, valY);
            } else if (i == m - 1) {
                // baris terakhir: 6*S{n-2} - S{n-1}
                valX = (6 * samples.matrix[n - 2][0]) - samples.matrix[n - 1][0];
                valY = (6 * samples.matrix[n - 2][1]) - samples.matrix[n - 1][1];
                System.out.printf("-> Baris %d: 6*S%d - S%d. (Sx = %.3f, Sy = %.3f)\n", m, n - 2, n - 1, valX, valY);
            } else {
                // baris tengah: 6*Si
                valX = 6 * samples.matrix[i + 1][0];
                valY = 6 * samples.matrix[i + 1][1];
                System.out.printf("-> Baris %d: 6*S%d. (Sx = %.3f, Sy = %.3f)\n", i + 1, i + 1, valX, valY);
            }
            Sx.setElmt(i, 0, valX);
            Sy.setElmt(i, 0, valY);
        }

        return new Matrix[]{T, Sx, Sy};
    }

    // Fungsi utama untuk mendapatkan titik kontrol B
    public Matrix getControlPoints(Matrix samples) {
        System.out.println("Memulai Perhitungan Titik Kontrol Internal B (B1 hingga B" + (samples.getRowCount() - 1) + ")");
        
        Matrix[] BezierSPL = buildBezierSPL(samples);
        Matrix T = BezierSPL[0];
        Matrix Sx = BezierSPL[1];
        Matrix Sy = BezierSPL[2];
        
        System.out.println("Menyelesaikan SPL: [T] * [B] = [S]. Menggunakan metode Invers [B] = [T_inv] * [S]");
        
        System.out.println("-> Mencari Invers Matriks T...");
        Matrix Tinv = ad.inverseMatrix(T);
        System.out.printf("   Invers T (%dx%d) berhasil diperoleh.\n", Tinv.getRowCount(), Tinv.getColCount());
        
        System.out.println("Menghitung Titik Kontrol Absis (Bx) = T_inv * Sx...");
        Matrix Bx = op.multiplyMatrix(Tinv, Sx);
        
        System.out.println("Menghitung Titik Kontrol Ordinat (By) = T_inv * Sy...");
        Matrix By = op.multiplyMatrix(Tinv, Sy);
        
        System.out.println("Menggabungkan Bx dan By menjadi matriks Titik Kontrol B.");
        Matrix B = op.mergeColumn(Bx, By);

        // Membuat output segmen lengkap
        int numSamples = samples.getRowCount();
        int numSegments = numSamples - 1;
        
        System.out.println("\n=== Menyusun Output Segmen Bezier ===");
        System.out.printf("Jumlah Segmen: %d\n", numSegments);
        
        // Setiap segmen memiliki 3 titik (P_i, B_i, P_{i+1})
        // Jadi total baris = numSegments * 3
        Matrix segmentOutput = new Matrix(numSegments * 3, 2);
        
        for (int i = 0; i < numSegments; i++) {
            int baseRow = i * 3;
            
            // P_i (titik awal segmen)
            segmentOutput.matrix[baseRow][0] = samples.matrix[i][0];
            segmentOutput.matrix[baseRow][1] = samples.matrix[i][1];
            
            // B_i (titik kontrol internal)
            segmentOutput.matrix[baseRow + 1][0] = B.matrix[i][0];
            segmentOutput.matrix[baseRow + 1][1] = B.matrix[i][1];
            
            // P_{i+1} (titik akhir segmen)
            segmentOutput.matrix[baseRow + 2][0] = samples.matrix[i + 1][0];
            segmentOutput.matrix[baseRow + 2][1] = samples.matrix[i + 1][1];
            
            System.out.printf("Segmen %d: P%d(%.3f, %.3f) -> B%d(%.3f, %.3f) -> P%d(%.3f, %.3f)\n",
                i, i, segmentOutput.matrix[baseRow][0], segmentOutput.matrix[baseRow][1],
                i, segmentOutput.matrix[baseRow + 1][0], segmentOutput.matrix[baseRow + 1][1],
                i + 1, segmentOutput.matrix[baseRow + 2][0], segmentOutput.matrix[baseRow + 2][1]);
        }
        
        return segmentOutput;
    }

    // Fungsi untuk input titik sampel
    public Matrix inputSamples() {
        System.out.print("Masukkan jumlah titik sampel : ");
        int n = input.nextInt();
        System.out.println("Masukkan nilai basis dan ordinat tiap sampel (x y) : ");
        Matrix samples = new Matrix(n, 2);
        samples.readMatrix(n, 2);

        return samples;
    }
}