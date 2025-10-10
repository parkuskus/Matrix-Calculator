package models.RegresiBerganda;

import datatypes.Matrix;
import datatypes.Operators;
import models.InverseMatrix.AugmentedMethod;
import java.util.*;

public class PolynomialRegression {
    
    // Memprediksi nilai Y untuk input X menggunakan koefisien regresi polinomial
    public double predict (double[] coeffs, List<int[]> basis, double[] x) {
        System.out.println("==================================================");
        System.out.printf("Memulai Prediksi Y untuk X = %s\n", Arrays.toString(x));
        
        double res = 0.0;
        for (int i = 0; i < coeffs.length; i++) {
            double term = coeffs[i];
            int[] exp = basis.get(i);
            
            // Catat istilah awal (koefisien)
            System.out.printf("-> Term %d (Koefisien a%d = %.3f): ", i, i, coeffs[i]);

            // Hitung basis (X^p)
            StringBuilder basisString = new StringBuilder();
            for (int j = 0; j < exp.length; j++) {
                if (exp[j] > 0) {
                    double xVal = x[j];
                    term *= Math.pow(xVal, exp[j]);
                    basisString.append(String.format("(%.3f)^%d * ", xVal, exp[j]));
                }
            }
            
            // Menghapus " * " terakhir jika ada basis selain konstanta
            String finalBasis = basisString.length() > 0 ? basisString.substring(0, basisString.length() - 3) : "1";
            
            System.out.printf("%.3f * (%s) = %.3f\n", coeffs[i], finalBasis, term);
            
            res += term;
        }
        
        System.out.printf("Hasil Prediksi Y (Total) = %.3f\n", res);
        return res;
    }

    // Fungsi untuk menghitung koefisien regresi polinomial
    public Matrix PolynomRegCoff(Matrix X, Matrix b){
        System.out.println("Memulai Perhitungan Koefisien Regresi Polinomial (Metode Least Squares).");
        System.out.printf("Matriks Koefisien X: %dx%d. Matriks Hasil b: %dx%d.\n", X.rowEff, X.colEff, b.rowEff, b.colEff);

        Operators op = new Operators();
        AugmentedMethod aug = new AugmentedMethod(); 

        //Hitung X^T
        System.out.println("Menghitung Transpose Matriks X (X^T).");
        Matrix Xt = op.transposeMatrix(X) ;
        
        //Hitung X^T * X
        System.out.println("Menghitung X^T * X.");
        Matrix XtX = op.multiplyMatrix(Xt, X) ;
        Matrix XtX_inv = aug.InverseMatrix(XtX) ;
        Matrix XtX_inv_Xt = op.multiplyMatrix(XtX_inv, Xt) ;
        
        //Hitung a = (X^T * X)^-1 * X^T * b
        System.out.println("Menghitung Koefisien Regresi Akhir a = [ (X^T * X)^-1 * X^T ] * b.");
        Matrix a = op.multiplyMatrix(XtX_inv_Xt, b) ;
        

        return a ;
    }
}