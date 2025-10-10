package controller;

import datatypes.*;
import helpers.RankHelper;
import models.SPL.*;
import java.util.List;
import java.util.ArrayList;

public class SPLController {
    RankHelper rh = new RankHelper();
    Gauss gauss = new Gauss();
    GaussJordan gj = new GaussJordan();
    CramerRule cramer = new CramerRule();
    InversingMatrix inv = new InversingMatrix();

    /** Inner class untuk menampung hasil SPL */
    public class SPLSolution {
        public int type; // 0: No Sol, 1: Single Sol, 2: Infinite Sol (Richard)
        public String solutionType;
        public double[] singleSolution; // Untuk Solusi Tunggal
        public List<String> parametricSolutions; // Untuk Solusi Tak Hingga (Persamaan parametrik)
        public String methodUsed;

        public SPLSolution(String methodUsed) {
            this.methodUsed = methodUsed;
            this.parametricSolutions = new ArrayList<>();
        }
    }

    public SPLSolution solveSPL(Matrix augmented, int method) throws IllegalArgumentException {
        String methodName;
        switch (method) {
            case 1: methodName = "Gauss Elimination"; break;
            case 2: methodName = "Gauss-Jordan Elimination"; break;
            case 3: methodName = "Cramer's Rule"; break;
            case 4: methodName = "Inverse Matrix"; break;
            default: throw new IllegalArgumentException("Metode penyelesaian SPL tidak dikenali");
        }
        
        System.out.println("Mencoba menyelesaikan SPL menggunakan metode: " + methodName);

        int type = rh.classifySolution(augmented);
        SPLSolution result = new SPLSolution(methodName);

        // Jenis2 solusi
        if (type == 0) {
            result.type = 0;
            result.solutionType = " Solusi Tidak Ada";
            System.out.println("SPL tidak memiliki solusi.");
            return result;
        }

        if (type == 1) {
            result.type = 1;
            result.solutionType = "Solusi Tunggal";
            System.out.println("SPL memiliki solusi tunggal.");
            
            double[] sol = null;

            switch (method) {
                case 1: // Gauss
                    // Tetap panggil gaussMethod yang mengembalikan double[]
                    sol = gauss.gaussMethod(augmented); 
                    break;

                case 2: // Gauss-Jordan
                    // Gunakan Gauss-Jordan untuk mendapatkan RREF
                    Matrix reduced = gj.gaussJordanMethod(augmented); 
                    
                    // Ekstraksi solusi dari RREF (Kolom terakhir)
                    int n = reduced.rowEff;
                    sol = new double[n];
                    for (int i = 0; i < n; i++) {
                        sol[i] = reduced.matrix[i][n];
                    }
                    break;

                case 3: // Cramer
                    Matrix resCramer = cramer.cramerRule(augmented);
                    sol = new double[resCramer.rowEff];
                    for (int i = 0; i < resCramer.rowEff; i++) {
                        sol[i] = resCramer.matrix[i][0];
                    }
                    break;

                case 4: // Invers
                    Matrix solMat = inv.InversingMethod(augmented);
                    sol = new double[solMat.rowEff];
                    for (int i = 0; i < solMat.rowEff; i++) {
                        sol[i] = solMat.matrix[i][0];
                    }
                    break;
            }

            result.singleSolution = sol;
            
            // Log Solusi
            System.out.println("Solusi tunggal:");
            for (int i = 0; i < sol.length; i++) {
                System.out.printf("x%d = %.3f%n", i + 1, sol[i]);
            }
            
            return result;

        } else if (type == 2) {
            result.type = 2;
            result.solutionType = "Tak Hingga Banyak Solusi";
            
            if (method == 1 || method == 2) {
                result.parametricSolutions = getParametricSolution(augmented);
                System.out.println("SPL memiliki tak hingga solusi (Solusi parametrik berhasil dihitung).");
            }
            else {
                // Metode Cramer dan Invers tidak valid untuk solusi tak hingga
                result.solutionType = "Tak Hingga Banyak Solusi (Metode " + methodName + " Tidak Berlaku)";
                System.out.println("SPL memiliki tak hingga solusi, tidak dapat memakai metode " + methodName);
            }
            return result;
        }
        
        throw new RuntimeException("Klasifikasi solusi SPL tidak valid.");
    }

    /** * Mengembalikan solusi parametrik sebagai List<String>.
     * Menggunakan Gauss-Jordan elimination agar dalam bentuk eselon tereduksi.
     */
    private List<String> getParametricSolution(Matrix augmented) {
        Matrix reduced = gj.gaussJordanMethod(augmented);
        int rows = reduced.rowEff;
        int cols = reduced.colEff;
        int n = cols - 1; // Jumlah variabel

        boolean[] pivot = new boolean[n];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < n; j++) {
                if (Math.abs(reduced.matrix[i][j]) != 0) {
                    pivot[j] = true;
                    break;
                }
            }
        }

        List<String> solutions = new ArrayList<>();
        // Variabel bebas (parameter)
        String[] paramNames = new String[n];
        int paramIdx = 0;
        for (int i = 0; i < n; i++) {
            if (!pivot[i]) {
                // Assign parameter name
                String pName;
                if (paramIdx < 26) {
                    // Pakai s, t, u, ...
                    pName = String.valueOf((char) ('s' + paramIdx));
                } else {
                    // Pakai s1, s2, ...
                    pName = "s" + (paramIdx - 25);
                }
                paramNames[i] = pName;
                solutions.add(String.format("x%d = %s (Parameter Bebas)", i + 1, pName));
                paramIdx++;
            }
        }
        
        // Cetak solusi tiap variabel SPL (Pivot variables)
        for (int i = 0; i < rows; i++) {
            // cari kolom pivot sebenarnya (karena bisa bukan di diagonal)
            int pivotCol = -1;
            for (int j = 0; j < n; j++) {
                if (Math.abs(reduced.matrix[i][j]) != 0) {
                    pivotCol = j;
                    break;
                }
            }
            if (pivotCol == -1) continue; // baris kosong

            double constant = reduced.matrix[i][n];
            StringBuilder expr = new StringBuilder();
            boolean firstTerm = true;

            if (Math.abs(constant) != 0) {
                expr.append(String.format("%.3f", constant));
                firstTerm = false;
            }

            // Sisanya: variabel bebas
            for (int j = pivotCol + 1; j < n; j++) {
                if (Math.abs(reduced.matrix[i][j]) != 0) {
                    double coef = -reduced.matrix[i][j];
                    String var = paramNames[j];
                    if (var != null) {
                        if (!firstTerm) expr.append(coef >= 0 ? " + " : " - ");
                        else if (coef < 0) expr.append("-");
                        expr.append(String.format("%.3f*%s", Math.abs(coef), var));
                        firstTerm = false;
                    }
                }
            }

            if (expr.length() == 0) expr.append("0");
            solutions.add(String.format("x%d = %s", pivotCol + 1, expr));
        }
        return solutions;
    }
}
