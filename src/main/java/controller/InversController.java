package controller;
import datatypes.Matrix;
import models.InverseMatrix.AdjointMatrix;
import models.InverseMatrix.AugmentedMethod;
import models.Determinan.*;
public class InversController {
    public Matrix calculateInverse(Matrix matrix, String method) {
        AdjointMatrix adjointMatrix = new AdjointMatrix();
        AugmentedMethod augmentedMethod = new AugmentedMethod();
        Determinan cariDeterminan = new Determinan();
        if (cariDeterminan.determinanOBE(matrix) == 0 || cariDeterminan.cofactorExpansion(matrix) == 0) {
            System.out.println("Matriks tidak memiliki invers karena determinannya nol.");
            return null;
        }
        
        if (method.equals("Adjoint")) {
            return adjointMatrix.inverseMatrix(matrix);
        } else if (method.equals("Gauss-Jordan")) {
            return augmentedMethod.InverseMatrix(matrix);
        }
        else {
            throw new IllegalArgumentException("Metode invers tidak dikenal: " + method);
        }
    }
}
