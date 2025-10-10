package helpers;
import datatypes.Matrix; 


public class FormatOBEGauss {
    
    // Atribut
    private final Matrix outputMatrix;
    private final double[] multiplierList;
    private final int countSwitch;
    private final int countMultiply;

    // Konstruktor
    public FormatOBEGauss(Matrix outputMatrix, double[] multiplierList, int countSwitch, int countMultiply) {
        this.outputMatrix = outputMatrix;
        this.multiplierList = multiplierList;
        this.countSwitch = countSwitch;
        this.countMultiply = countMultiply;
    }

    // Getter
    public Matrix getHasilMatrix() {
        return outputMatrix;
    }
    public double[] getMultiplierList() {
        return multiplierList;
    }
    public int getCountSwitch() {
        return countSwitch;
    }
    public int getCountMultiply() {
        return countMultiply;
    }
}