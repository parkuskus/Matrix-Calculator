package view;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PrettyPrint {
    
    // Mencetak matriks dengan format rapi
    public static String printMatrix(double[][] matrix, int decimalPlaces) {
        if (matrix == null || matrix.length == 0) {
            return "[ Matriks Kosong ]";
        }
        
        StringBuilder result = new StringBuilder();
        int rows = matrix.length;
        int cols = matrix[0].length;
        
        int[] columnWidths = calculateColumnWidths(matrix, decimalPlaces);
        
        for (int row = 0; row < rows; row++) {

            if (rows == 1) {
                result.append("[");
            } else if (row == 0) {
                result.append("┌");
            } else if (row == rows - 1) {
                result.append("└");
            } else {
                result.append("|");
            }
            
            for (int col = 0; col < cols; col++) {
                BigDecimal bd = new BigDecimal(matrix[row][col])
                    .setScale(decimalPlaces, RoundingMode.HALF_UP)
                    .stripTrailingZeros();
                
                String formatted = String.format("%" + (columnWidths[col] + 2) + "s", 
                    bd.toPlainString());
                result.append(formatted);
            }
            
            if (rows == 1) {
                result.append("  ]");
            } else if (row == 0) {
                result.append("  ┐");
            } else if (row == rows - 1) {
                result.append("  ┘");
            } else {
                result.append("  |");
            }
            
            result.append("\n");
        }
        
        return result.toString();
    }
    // Overloaded method dengan default 3 desimal
    public static String printMatrix(double[][] matrix) {
        return printMatrix(matrix, 3);
    }
    
    // Menghitung lebar kolom untuk format rapi
    private static int[] calculateColumnWidths(double[][] matrix, int decimalPlaces) {
        int cols = matrix[0].length;
        int[] columnWidths = new int[cols];
        
        for (int col = 0; col < cols; col++) {
            int maxWidth = 0;
            for (int row = 0; row < matrix.length; row++) {
                BigDecimal bd = new BigDecimal(matrix[row][col])
                    .setScale(decimalPlaces, RoundingMode.HALF_UP)
                    .stripTrailingZeros();
                int width = bd.toPlainString().length();
                if (width > maxWidth) {
                    maxWidth = width;
                }
            }
            columnWidths[col] = maxWidth;
        }
        
        return columnWidths;
    }
    // Mencetak judul di atas matriks
    public static String printMatrixWithTitle(String title, double[][] matrix, int decimalPlaces) {
        StringBuilder result = new StringBuilder();
        result.append(title).append("\n");
        result.append(printMatrix(matrix, decimalPlaces));
        return result.toString();
    }
    // Fungsi overload dengan default 3 desimal
    public static String printMatrixWithTitle(String title, double[][] matrix) {
        return printMatrixWithTitle(title, matrix, 3);
    }
}