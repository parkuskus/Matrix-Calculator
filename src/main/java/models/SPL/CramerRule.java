package models.SPL;
import datatypes.Matrix;
import models.Determinan.Determinan;

public class CramerRule {

    /* Matriks Konstanta
    Deskripsi : Mengambil kolom terakhir dari matriks augmented A (matriks konstanta b)
    */
    public Matrix constantMatrix(Matrix m){
        System.out.println("-> Mengekstrak Matriks Konstanta b (kolom terakhir).");
        Matrix result = new Matrix (m.rowEff, 1) ;
        for (int i = 0 ; i < m.rowEff; i++){
            result.matrix[i][0] = m.matrix[i][m.colEff - 1];
        }
        return result ;
    }


    /* Switch Kolom
    Deskrispi : Penggantian kolom ke-i dari matriks A dengan matriks konstanta b
    */
    public Matrix switchColumn(Matrix m, Matrix n, int column_m){
        System.out.printf("-> Membangun Matriks A_%d: Mengganti kolom %d dengan Matriks Konstanta b.\n", column_m + 1, column_m + 1);
        Matrix result = new Matrix (m.rowEff, m.colEff);
        for (int i = 0 ; i < m.rowEff; i++){
            for (int j = 0 ; j < m.colEff; j++){
                if (j == column_m){
                    result.matrix[i][j] = n.matrix[i][0];
                } else{
                    result.matrix[i][j] = m.matrix[i][j];
                }
            }
        }
        return result ;
    }

    /* Implementasi Aturan Cramer (Cramer Rule)
    */
    public Matrix cramerRule (Matrix m){
        System.out.println("======================================================================");
        System.out.println("Memulai Penyelesaian SPL menggunakan Aturan Cramer.");

        int n = m.rowEff;
        Matrix result = new Matrix (n, 1);
        Matrix spl = new Matrix (n, m.colEff - 1);
        
        //Ekstraksi Matriks Koefisien A
        System.out.println("Mengekstrak Matriks Koefisien A dari Matriks Augmentasi.");
        for (int i = 0 ; i< n ; i++){
            for (int j = 0 ; j < m.colEff - 1 ; j++){
                spl.matrix[i][j] = m.matrix[i][j];
            }
        }
        
        //Ekstraksi Matriks Konstanta b
        Matrix konstanta = constantMatrix(m);
        
        Determinan det = new Determinan() ;
        System.out.println("Menghitung Determinan Matriks Koefisien A (det(A)).");
        double detA = det.determinanOBE(spl);
        
        System.out.printf("   Nilai det(A) = %.3f\n", detA);
        
        //Cek Singularitas
        if (Math.abs(detA) < 1e-12) {
             System.out.println("ERROR: Matriks Koefisien A singular (det(A) = 0). Aturan Cramer tidak dapat memberikan solusi unik.");
             return null;
        }

        // Hitung setiap variabel Xi
        System.out.println("Menghitung setiap variabel X_i menggunakan X_i = det(A_i) / det(A).");
        for (int i = 0 ; i < n ; i++){
            System.out.printf(">> Menghitung variabel x_%d:\n", i + 1);
            
            //Membangun A_i
            Matrix temp = switchColumn(spl, konstanta, i);
            
            //Hitung det(A_i)
            System.out.printf("   Menghitung det(A_%d)...\n", i + 1);
            double detAi = det.determinanOBE(temp);
            
            //Hitung Xi
            double Xi = detAi / detA;
            result.matrix[i][0] = Xi;
            
            System.out.printf("det(A_%d) = %.3f\n", i + 1, detAi);
            System.out.printf("Solusi x_%d = %.3f / %.3f = %.3f\n", i + 1, detAi, detA, Xi);
        }
        
        return result ;
    }
}