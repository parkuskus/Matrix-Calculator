package controller;
import javafx.scene.control.TextField;
import datatypes.Matrix;
import helpers.IOHelper;

public class MatrixModel {

    private Matrix matrix;
    private int rows;
    private int cols;

    // Constructor untuk membuat matriks kosong dengan ukuran tertentu
    public MatrixModel(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.matrix = new Matrix(rows, cols);
    }

    // Mengonversi input dari TextField menjadi matriks
    public void setMatrixFromTextFields(TextField[][] matrixFields) {
        IOHelper io = new IOHelper();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                String text = matrixFields[i][j].getText().trim();

                try {
                    if (text.isEmpty()) {
                        matrix.matrix[i][j] = 0;
                    } else {
                        matrix.matrix[i][j] = io.parseToDouble(text);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Input tidak valid pada [" + i + "," + j + "]: " + text);
                    matrix.matrix[i][j] = 0;
                }
        }
    }
    }
    // Menampilkan matriks
    public double[][] getMatrix() {
        return matrix.matrix;
    }
    public double setMatrixData(int i, int j, double value) {
        return matrix.matrix[i][j] = value;
    }
    public void setMatrixData(double[][] data) {
        this.rows = data.length;
        this.cols = data[0].length;
        this.matrix = new Matrix(this.rows, this.cols);
        this.matrix.matrix = data;
    }
}

