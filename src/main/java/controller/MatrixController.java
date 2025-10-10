package controller;
import datatypes.Matrix;
import models.Determinan.Determinan;

public class MatrixController {
    public MatrixModel model;
    private Determinan caraKofaktor = new Determinan();
    // OBE
    private Determinan caraOBE = new Determinan();

    public MatrixController(MatrixModel model) {
        this.model = model;
    }

    // Mendapatkan matriks dari model
    public double[][] getMatrix() {
        return model.getMatrix();
    }

    // Menghitung determinan matriks
    public double calculateDeterminant(Matrix matrix, String method) {
        // Kasus menggunakan OBE
        if (method.equals("OBE")) {
            return caraOBE.determinanOBE(matrix);
        }
        // Kasus menggunakan ekspansi kofaktor
        else if (method.equals("Kofaktor")) {
            return caraKofaktor.cofactorExpansion(matrix);
        } 
        else {
            throw new IllegalArgumentException("Metode determinan tidak dikenal: " + method);
        }
    }
}
