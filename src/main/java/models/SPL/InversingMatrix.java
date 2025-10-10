package models.SPL;

import datatypes.*;
import models.InverseMatrix.AugmentedMethod;
import models.Determinan.Determinan;

public class InversingMatrix {
    Operators op = new Operators();
    AugmentedMethod inv = new AugmentedMethod();
    
    // M  Matriks Augmentasi [A|B]
    public Matrix InversingMethod(Matrix M)
    {
        System.out.println("======================================================================");
        System.out.println("Memulai Penyelesaian SPL menggunakan Metode Invers");
        
        // 1. Pisahkan A dan B
        System.out.println("Memisahkan Matriks Augmentasi [A|B] menjadi Matriks Koefisien A dan Matriks Hasil B.");
        Matrix M1 = op.removeLastColumn(M); // Matriks Koefisien (A)
        Matrix M2 = op.getLastColumn(M);    // Matriks Hasil (B)
        
        System.out.printf("   Matriks A: %d×%d. Matriks B: %d×%d.\n", M1.rowEff, M1.colEff, M2.rowEff, M2.colEff);

        //Cek Matriks Persegi
        if (!M1.isMatrixSquare(M1))
        {
            System.out.println("ERROR: Matriks koefisien A harus persegi (n×n) untuk metode invers.");
            System.out.println("Matriks saat ini: " + M1.rowEff + "×" + M1.colEff);
            return null;
        }

        //Cek Determinan (Singularitas)
        System.out.println("2. Memeriksa singularitas Matriks A (Det A).");
        Determinan det = new Determinan();
        
        double detValue = det.cofactorExpansion(M1);
        
        if (detValue == 0)
        {
            System.out.printf("ERROR: Matriks singular (det = %.3e), SPL tidak memiliki solusi unik.\n", detValue);
            return null;
        }
        
        //Hitung Invers
        System.out.println("Matriks non-singular. Menghitung Invers Matriks A (A_inv).");
        Matrix inverseM1 = inv.InverseMatrix(M1);
        
        if (inverseM1 == null)
        {
            System.out.println("ERROR: Gagal menghitung invers matriks.");
            return null;
        }
        System.out.printf("Invers Matriks A (%d×%d) berhasil diperoleh.\n", inverseM1.rowEff, inverseM1.colEff);
        
        // 5. Hitung Solusi
        System.out.println("Menghitung Solusi X = A_inv * B.");
        Matrix solution = op.multiplyMatrix(inverseM1, M2);

        return solution;
    }
}