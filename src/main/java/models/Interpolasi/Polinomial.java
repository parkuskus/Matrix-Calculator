package models.Interpolasi;
import datatypes.Matrix;
import models.SPL.Gauss;

public class Polinomial {
    
    // Fungsi ini menghitung koefisien polinomial interpolasi
    public double[] getListKoefiesien(Matrix points){
        int n = points.rowEff;
        Matrix augmentedMatrix = new Matrix(n, n + 1);
        
        
        // Matriks Augmentasi [A | B]
        // Baris i: [x_i^0, x_i^1, x_i^2, ..., x_i^(n-1) | y_i]
        for(int i = 0; i < n; i++){
            double x = points.matrix[i][0];
            double y = points.matrix[i][1];
            System.out.printf("-> Memproses titik data P%d (x=%.3f, y=%.3f):\n", i + 1, x, y);

            for(int j = 0; j < n; j++){
                // Kolom j (j=0 adalah x^0=1, j=1 adalah x^1, dst.)
                augmentedMatrix.matrix[i][j] = Math.pow(x, j);
            }
            // Kolom terakhir (n) adalah nilai y
            augmentedMatrix.matrix[i][n] = y;
        }
        
        System.out.printf("   Matriks Augmentasi %dx%d berhasil dibentuk.\n", n, n + 1);

        //Menyelesaikan SPL [A | B] menggunakan metode Gauss
        System.out.println("Menyelesaikan SPL untuk mencari koefisien Polinomial c0, c1, ...");
        // Koefisien yang dikembalikan adalah [c0, c1, ..., c(n-1)]
        Gauss gauss = new Gauss();
        double[] coefficients = gauss.gaussMethod(augmentedMatrix);
        
        System.out.println("Koefisien Polinomial berhasil diperoleh.");
        
        return coefficients;
    }
    
    
    // Fungsi interpolasiPolinomial yang sudah ada (diperbarui untuk menggunakan getListKoefiesien)
    public Matrix interpolasiPolinomial(Matrix points, Double predictX){
        int n = points.rowEff;
        
        // Menggunakan fungsi baru untuk mendapatkan koefisien
        double[] coefficients = getListKoefiesien(points); 
        
        System.out.println("==================================================");
        System.out.printf("Langkah Prediksi: Evaluasi Polinomial pada X = %.3f\n", predictX);
        
        // 1. Evaluasi nilai Y (hasil)
        double result = 0.0;
        for(int i = 0; i < n; i++){
            double term = coefficients[i] * Math.pow(predictX, i);
            // result = c0*x^0 + c1*x^1 + ...
            System.out.printf("-> Menambahkan Term c%d (%.3f) * (%.3f)^%d = %.3f\n", i, coefficients[i], predictX, i, term);
            result += term;
        }
        System.out.printf("Hasil Prediksi Y untuk X = %.3f adalah: %.3f\n", predictX, result);
        System.out.println("==================================================");

        //Menggabungkan koefisien dan hasil prediksi ke dalam Matrix output
        
        // Buat matriks hasil yang berukuran n x 2
        Matrix resultMatrix = new Matrix(n, 2);
        
        for(int i = 0; i < n; i++) {
            // Kolom 0 menyimpan Koefisien c_i
            resultMatrix.matrix[i][0] = coefficients[i];
        }
        
        // Baris 0, Kolom 1 menyimpan hasil prediksi Y
        resultMatrix.matrix[0][1] = result;
        
        
        return resultMatrix;
    }
}