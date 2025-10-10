package models.RegresiBerganda;

import controller.RegresiController;
import datatypes.Matrix;
import helpers.MonomialHelper;
import helpers.IOHelper;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import helpers.IOHelper.FileData;

public class driverPolynomialRegression {
    public static void main(String[] args) {
        RegresiController rc = new RegresiController();
        MonomialHelper mh = new MonomialHelper();
        IOHelper io = new IOHelper();

        try {
            //Baca file input
            String filename = "test/PolynomialRegression/regresi_input.txt";
            FileData data = io.parseFileRegression(filename);

            //Bangun matriks X
            List<int[]> basis = mh.generateMonomials(data.M.colEff, data.degree);
            Matrix X = rc.buildMatrixX(data.M, data.degree);

            //Hitung koefisien
            PolynomialRegression pr = new PolynomialRegression();
            Matrix a = pr.PolynomRegCoff(X, data.b);

            //Ambil hasil koefisien ke array double
            double[] coeffs = new double[a.rowEff];
            for (int i = 0; i < a.rowEff; i++) {
                coeffs[i] = a.matrix[i][0];
            }

            //5. Bangun persamaan regresi
            String[] vars = new String[data.M.colEff];
            for (int i = 0; i < vars.length; i++) vars[i] = "x" + (i+1);

            String equation = rc.buildEquation(coeffs, basis, vars);

            // Tampilin ke layar
            System.out.println("Persamaan regresi:");
            System.out.println("y = " + equation);

            // === 7. Simpan ke file output ===
            try (FileWriter fw = new FileWriter("test/PolynomialRegression/regresi_output.txt")) {
                fw.write("Input data (n = " + data.M.rowEff + ", k = " + data.M.colEff + ", degree = " + data.degree + ")\n");
                fw.write("Persamaan regresi:\n");
                fw.write("y = " + equation + "\n");
            }

            System.out.println("\nHasil sudah disimpan ke regresi_output.txt");

            // === 8. Opsional: prediksi nilai baru ===
            Scanner input = new Scanner(System.in);
            System.out.print("\nMasukkan nilai x (dipisahkan spasi): ");
            String[] parts = input.nextLine().trim().split("\\s+");
            double[] x = new double[parts.length];
            for (int i = 0; i < parts.length; i++) x[i] = Double.parseDouble(parts[i]);

            double ypred = pr.predict(coeffs, basis, x);
            System.out.println("Prediksi y = " + ypred);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
