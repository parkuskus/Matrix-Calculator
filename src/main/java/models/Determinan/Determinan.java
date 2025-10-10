package models.Determinan;
import datatypes.Matrix;
import helpers.FormatOBEGauss;
import models.SPL.Gauss;

public class Determinan {
    public double determinanOBE (Matrix matrix) {
        
        // Kasus basis: Matriks 1x1
        if (matrix.rowEff == 1 && matrix.colEff == 1) {
            System.out.println("-> Basis Eliminasi: Matriks 1x1. Determinan = elemen diagonal.");
            return matrix.matrix[0][0];
        }
        
        Gauss gauss = new Gauss();
        FormatOBEGauss hasilFormat = new FormatOBEGauss(matrix, new double[matrix.rowEff], 0,0);
        
        System.out.println("-> Melakukan Eliminasi Gauss (OBE) untuk mendapatkan Matriks Segitiga Atas...");
        hasilFormat = gauss.forwardElimination(matrix);
        
        double sign;
        int switchCount = hasilFormat.getCountSwitch();

        // Menghitung determinan dari matriks segitiga atas
        System.out.printf("-> Mengecek jumlah pertukaran baris: %d kali.\n", switchCount);
        if (switchCount % 2 == 0) {
            sign = 1;
            System.out.println("   (Tanda determinan = +1)");
        }
        else {
            sign = -1;
            System.out.println("   (Tanda determinan = -1)");
        }
        
        double det = 1;
        System.out.println("-> Mengalikan elemen diagonal Matriks Segitiga Atas:");
        for (int i = 0; i < hasilFormat.getHasilMatrix().rowEff; i++) {
            double diagonalValue = hasilFormat.getHasilMatrix().matrix[i][i];
            System.out.printf("   Det saat ini: %.3f x %.3f\n", det, diagonalValue);
            det *= diagonalValue;
        }
        
        System.out.printf("-> Hasil Kali Diagonal: %.3f\n", det);
        
        det = det * sign ;
        System.out.printf("-> Det Akhir (dikali tanda): %.3f\n", det);

        // Mengatasi -0.0 
        if (det == -0.0) {
            det = 0.0;
        }
        
        System.out.printf("Determinan dari matriks ini adalah: %.3f\n", det);
        return det;
    }

    public Double cofactorExpansion (Matrix m){
        Double det = 0.00 ;
        CofactorExpansion ce = new CofactorExpansion() ;
        
        
        for (int j = 0 ; j < m.colEff ; j++){
            double element = m.matrix[0][j];
            System.out.printf("Langkah Ekspansi: Elemen a[1][%d] (%.3f) * Kofaktor C[1][%d]...\n", j + 1, element, j + 1);
            
            double term = element * ce.cofactorOne(m, 0, j);
            
            det += term;
            
            System.out.printf("Total Det sementara: %.3f\n", det);
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("Ekspansi Kofaktor Selesai. Hasil Akhir Determinan: %.3f\n", det);
        
        if (det == -0.0) {
            det = 0.0;
        }
        return det ;
    }
}