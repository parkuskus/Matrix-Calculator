package models.InverseMatrix;
import datatypes.Matrix;
import datatypes.Operators;
import models.Determinan.CofactorExpansion;
import models.Determinan.Determinan ;


public class AdjointMatrix {
    // Mencari Adjoint Matriks
    public Matrix adjointMatrix(Matrix m){
        System.out.println("======================================================================");
        System.out.println("Memulai Pencarian Invers Matriks dengan Adjoint Matriks.");
        CofactorExpansion cofactorExpansion = new CofactorExpansion();
        Operators op = new Operators();
        Matrix adjoint = cofactorExpansion.cofactorMatrix(m);
        adjoint = op.transposeMatrix(adjoint);
        return adjoint;
    }
    // Mencari Invers Matriks dengan Adjoint
    public Matrix inverseMatrix (Matrix m){
        Determinan determinan = new Determinan() ; 
        Operators op = new Operators() ;
        Matrix adjoint = adjointMatrix(m) ;
        Double det = determinan.cofactorExpansion(m) ;
        Matrix inverse = op.multiplyMatrixByX(adjoint, 1/det) ;

        op.errorRounding(inverse);
        return inverse ;
    }
}
