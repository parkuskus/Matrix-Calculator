package controller;
import java.util.Scanner;
import datatypes.Matrix;
import models.Interpolasi.BezierInterpolation;
import models.Interpolasi.Polinomial;

public class InterpolasiController {
    public Scanner input = new Scanner(System.in);
    public BezierInterpolation bi = new BezierInterpolation();
    Polinomial polinomial = new Polinomial();

    // Metode utama untuk memilih metode interpolasi dan melakukan perhitungan
    public Matrix calculateInterpolasi(Matrix points, double predictX) {
        if (Double.isNaN(predictX)) {
            // Metode Bezier dipilih (Tidak memerlukan nilai X prediksi)
            System.out.println("Metode dipilih: Bezier (Menghitung Titik Kontrol)");
            Matrix result = bi.getControlPoints(points);
            return result;
        } else {
            // metode polinomial
            System.out.println("Metode dipilih: Polinomial/Lagrange (dengan X Prediksi = " + predictX + ")");
            
            // Panggil fungsi Polinomial
            Matrix result = polinomial.interpolasiPolinomial(points, predictX);
            return result;
        }
    }

    // buat menampung titik data
    public Matrix inputSamples () {
        System.out.print("Masukkan jumlah titik sampel : ");
        int n = input.nextInt();

        System.out.println("Masukkan nilai basis dan ordinat tiap sampel (x y) : ");
        Matrix samples = new Matrix(n, 2);
        samples.readMatrix(n, 2);
        return samples;
    }
    // Fungsi untuk mengubah koefisien interpolasi menjadi string persamaan
    public String createPolynomialEquationString(double[] koefisienArray) {
        if (koefisienArray == null || koefisienArray.length == 0) {
            return "y(x) = Tidak ada persamaan koefisien.";
        }
        
        int n = koefisienArray.length;
        StringBuilder sb = new StringBuilder();
        boolean firstTermFound = false;
        final double EPSILON = 1e-9; // Toleransi untuk memeriksa nol

        // Iterasi dari suku berderajat tertinggi (x^(n-1)) ke suku konstanta (x^0)
        for (int i = n - 1; i >= 0; i--) {
            double koef = koefisienArray[i]; 
            
            // Hanya tampilkan jika koefisien tidak mendekati nol
            if (Math.abs(koef) > EPSILON) { 
                
                // Tambahkan tanda (+) atau (-)
                if (firstTermFound) {
                    String sign = koef > 0 ? " + " : " - ";
                    sb.append(sign);
                } else if (koef < 0) {
                     // Suku pertama negatif
                     sb.append("-");
                }
                
                double absKoef = Math.abs(koef);
                String koefString;
                
                if (i == 0) { // Suku konstanta
                    // Tampilkan konstanta dengan format 3 desimal
                    koefString = String.format("%.3f", absKoef); 
                } 
                else if (Math.abs(absKoef - 1.0) < EPSILON) { 
                    // Koefisien adalah 1 atau -1
                    koefString = ""; 
                } 
                else { 
                    // Tampilkan koefisien dengan format 3 desimal
                    koefString = String.format("%.3f", absKoef);
                }
                
                sb.append(koefString);

                // Tambahkan x^i
                if (i == 1) {
                    sb.append("x");
                } else if (i > 1) {
                    sb.append("x^").append(i);
                }
                
                firstTermFound = true;
            }
        }
        
        // Penanganan kasus jika semua koefisien nol
        if (!firstTermFound) {
             return "y(x) = 0.000";
        }
        

        return "y(x) = " + sb.toString();
    }

    public double[] getKoefList (Matrix m){
        return polinomial.getListKoefiesien(m);
    }
}