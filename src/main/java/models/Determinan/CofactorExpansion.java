package models.Determinan;
import datatypes.Matrix;

public class CofactorExpansion {
    // Mendapatkan minor dengan menghilangkan baris dan kolom tertentu
    public Matrix getMinor (Matrix m, int row, int col){
        System.out.println("-> Membuat Minor Matriks dengan menghilangkan Baris ke-" + (row + 1) + " dan Kolom ke-" + (col + 1));
        Matrix minor = new Matrix (m.rowEff - 1, m.colEff - 1) ;
        int r = 0 ; 
        for (int i = 0 ; i < m.rowEff ; i++){
            if (i == row) continue ;
            int c = 0 ;
            for (int j = 0 ; j < m.colEff ; j++){
                if (j == col) continue ;
                minor.matrix[r][c] = m.matrix[i][j] ;
                c++ ;
            }
            r++ ;
        }
        return minor ;
    }
    // Menghitung kofaktor untuk elemen di baris dan kolom tertentu
    public Double cofactorOne (Matrix m, int row, int col){
        if (m.rowEff == 1 && m.colEff == 1){
            System.out.printf("-> Basis Rekursi tercapai. Matriks 1x1, Det Minor adalah %.3f.\n", m.matrix[0][0]);
            return m.matrix[0][0] ;
        }
        else {
            Determinan det = new Determinan() ;
            System.out.println("-> Memulai perhitungan Kofaktor untuk elemen Baris " + (row + 1) + ", Kolom " + (col + 1) + ".");
            Matrix minor = getMinor(m, row, col) ;
            
            System.out.println("-> Menghitung Determinan Minor (" + minor.rowEff + "x" + minor.colEff + ") menggunakan metode OBE...");
            Double detMinor = det.determinanOBE(minor) ; 
            
            Double sign = Math.pow(-1, row + col);
            System.out.printf("-> Tanda Kofaktor (Sign) adalah %.0f.\n", sign);
            System.out.printf("-> Hasil Kofaktor: %.3f * %.3f = %.3f\n", sign, detMinor, sign * detMinor);
            
            return sign * detMinor ;
        }
    }
    
    // Menghitung matriks kofaktor lengkap
    public Matrix cofactorMatrix (Matrix m){
        Matrix cofactor = new Matrix (m.rowEff, m.colEff) ;
        for (int i = 0 ; i < m.rowEff ; i++){
            for (int j = 0 ; j < m.colEff ; j++){
                System.out.printf("Proses elemen [%d][%d]...\n", i + 1, j + 1);
                cofactor.matrix[i][j] = cofactorOne(m, i, j) ;
                System.out.printf("Kofaktor C[%d][%d] = %.3f\n", i + 1, j + 1, cofactor.matrix[i][j]);
            }
        }

        return cofactor ;
    }
}