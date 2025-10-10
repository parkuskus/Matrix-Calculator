package controller;

import datatypes.Matrix;
import helpers.MonomialHelper;
import models.RegresiBerganda.PolynomialRegression;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;


public class RegresiController {
    MonomialHelper mh = new MonomialHelper();
    PolynomialRegression regresiModel = new PolynomialRegression();

    public Matrix buildMatrixX (Matrix M, int degree){
        int n = M.rowEff;
        int k = M.colEff;

        List<int[]> exps = mh.generateMonomials(k, degree);
        int p = exps.size();

        Matrix X = new Matrix(n,p);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < p; j++) {
                int[] e = exps.get(j);
                double val = 1.0;
                for (int l = 0; l < k; l++){
                    val *= Math.pow(M.matrix[i][l], e[l]);
                }
                X.matrix[i][j] = val;
            }
        }
        return X;
    }
    // Inner class untuk menyimpan hasil regresi
    public class RegresiResult {
        public String equation;
        public List<int[]> basis;
        public double[] coefficients;
        public String[] variables;
    }

    // Inner class untuk menyimpan data yang dibaca dari file input
    public class FileData {
        public Matrix M;      // variabel independen
        public Matrix b;      // variabel dependen
        public int degree;    // derajat polinomial
    }
    
    //Metode Utama Perhitungan Regresi
    public RegresiResult calculateRegression(Matrix M, Matrix b, int degree) throws Exception {
        System.out.println("Tahap 1: Membangun Matriks Koefisien X (Basis Monomial)");
        Matrix X = buildMatrixX(M, degree);
        
        System.out.println("Tahap 2: Menghitung Matriks Solusi Koefisien 'a'");
        Matrix a = regresiModel.PolynomRegCoff(X, b);
        
        double[] coeffs = new double[a.rowEff];
        for (int i = 0; i < a.rowEff; i++) {
            coeffs[i] = a.matrix[i][0];
        }

        List<int[]> basis = mh.generateMonomials(M.colEff, degree);
        
        String[] vars = IntStream.range(1, M.colEff + 1)
                            .mapToObj(i -> "x" + i)
                            .toArray(String[]::new);
        
        System.out.println("Tahap 3: Membangun Persamaan Regresi Polinomial");
        String equation = buildEquation(coeffs, basis, vars);
        
        RegresiResult result = new RegresiResult();
        result.equation = "y = " + equation;
        result.basis = basis;
        result.coefficients = coeffs;
        result.variables = vars;

        return result;
    }

    // Metode untuk melakukan prediksi menggunakan model regresi yang sudah dihitung
    public double predict(RegresiResult result, double[] x) {
        System.out.println("Tahap 4: Melakukan Prediksi untuk input: " + Arrays.toString(x));
        return regresiModel.predict(result.coefficients, result.basis, x);
    }
    
    // Metode untuk membangun string persamaan dari koefisien dan basis monomial
    public String buildEquation(double[] coeffs, List<int[]> basis, String[] vars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < coeffs.length; i++) {
            double c = coeffs[i];
            if (Math.abs(c) == 0) continue; // skip klo coeff 0

            if (sb.length() > 0) {
                sb.append(c >= 0 ? " + " : " - ");
            } else {
                if (c < 0) sb.append("-");
            }

            sb.append(String.format("%.3f", Math.abs(c))); 

            int[] exp = basis.get(i);
            boolean isConstant = true;
            for (int j = 0; j < exp.length; j++) {
                if (exp[j] > 0) {
                    isConstant = false;
                    sb.append("*").append(vars[j]);
                    if (exp[j] > 1) sb.append("^").append(exp[j]);
                }
            }
            if (i == 0 && isConstant && sb.length() > 0) {
            }
        }
        return sb.toString();
    }
}
