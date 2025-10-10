package GUI;

import javafx.application.Platform;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority; // Tambahkan import ini
import javafx.stage.FileChooser;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.DoubleStream;
import java.util.stream.Collectors;

// Import Controller dan Model 
import controller.MatrixController;
import controller.InversController;
import controller.InterpolasiController;
import controller.RegresiController; 
import controller.RegresiController.RegresiResult; 
import controller.SPLController; 
import controller.SPLController.SPLSolution; 
import controller.MatrixModel;
import datatypes.Matrix;

import java.io.File;
//Import IO Helper
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import helpers.IOHelper;

public class CalculationPresenter {
    // Usestate (anjay)
    private String currentFeature = "Determinan";
    private String detMethod = "Kofaktor";
    private String invMethod = "Adjoint";
    private String interMethod = "Polinomial";
    private String splMethod = "Gauss";
    private String lastSearchMethod = "";
    private String lastInputMethod = "GUI Input";
    private String lastResult = "";

    // Dependecysss
    private final MainLayout view; 
    private MatrixController controllerMatrix; // TIDAK final (akan di-reassign)
    private final InversController controllerInverse;
    private final InterpolasiController interpolasiController; 
    private final RegresiController regresiController; 
    private final SPLController splController; 
    private final IOHelper ioHelper;

    public CalculationPresenter(
        MainLayout view, 
        MatrixController mc, 
        InversController ic, 
        InterpolasiController interpolasiC, 
        RegresiController rc, 
        SPLController sc,
        IOHelper io
    ) {
        this.view = view;
        this.controllerMatrix = mc;
        this.controllerInverse = ic;
        this.interpolasiController = interpolasiC; 
        this.regresiController = rc;
        this.splController = sc;
        this.ioHelper = io;
    }

    // Settersss
    public void setCurrentFeature(String feature) { this.currentFeature = feature; }
    public void setDetMethod(String method) { this.detMethod = method; }
    public void setInvMethod(String method) { this.invMethod = method; }
    public void setInterMethod(String method) { this.interMethod = method; }
    public void setSPLMethod(String method) { this.splMethod = method; }

    // Fungsi untuk mereset state dan view
    public void handleReset() {
        // Reset state
        this.currentFeature = "Determinan";
        this.detMethod = "Kofaktor";
        this.invMethod = "Adjoint";
        this.interMethod = "Polinomial";
        this.splMethod = "Gauss";
        this.lastSearchMethod = "";
        this.lastInputMethod = "GUI Input";
        this.lastResult = "";
        
        // Reset view (clear input dan log)
        Platform.runLater(() -> {
            view.clearInput();
            updateView();
        });
        
        System.out.println("Sistem direset. Log dan Input dikosongkan.");
    }

    public void updateView() {
        //Memanggil metode publik di View
        view.updateView(currentFeature, detMethod, invMethod, interMethod, splMethod);
    }
    
    //Pindah ke Background Thread
    public void handleImportFile(String filePath) {
        try {
            String content = Files.readString(Paths.get(filePath));
            
            // Parse file untuk deteksi format regresi
            String[] lines = content.trim().split("\\n");
            
            // Filter baris kosong
            List<String> nonEmptyLines = Arrays.stream(lines)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
            
            if (nonEmptyLines.isEmpty()) {
                Platform.runLater(() -> view.showErrorDialog("File Kosong", "File tidak berisi data."));
                return;
            }
            

            String lastLine = nonEmptyLines.get(nonEmptyLines.size() - 1);
            String[] lastLineParts = lastLine.trim().split("\\s+");
            
            boolean isRegressionFile = false;
            String degreeValue = "";
            StringBuilder matrixContent = new StringBuilder();
            
            if (lastLineParts.length == 1) {
                try {
                    Integer.parseInt(lastLineParts[0]);
                    isRegressionFile = true;
                    degreeValue = lastLineParts[0];
                    
                    for (int i = 0; i < nonEmptyLines.size() - 1; i++) {
                        matrixContent.append(nonEmptyLines.get(i));
                        if (i < nonEmptyLines.size() - 2) {
                            matrixContent.append("\n");
                        }
                    }
                } catch (NumberFormatException e) {
                    isRegressionFile = false;
                }
            }
            
            if (!isRegressionFile) {
                matrixContent = new StringBuilder(content);
            }
            final boolean finalIsRegressionFile = isRegressionFile;
            final String finalDegreeValue = degreeValue;
            final String finalMatrixContent = matrixContent.toString();
            
            Platform.runLater(() -> {
                view.clearLog();
                System.out.println("File berhasil diimpor: " + filePath);
                
                if (finalIsRegressionFile) {
                    System.out.println("Terdeteksi sebagai file REGRESI");
                    System.out.println("Derajat Polinomial: " + finalDegreeValue);
                    
                    view.matrixInputArea.setText(finalMatrixContent);
                    
                    view.setDegreeInput(finalDegreeValue);
                    
                    setCurrentFeature("Regresi");
                    updateView();
                    
                    System.out.println("Data matriks dan derajat telah dipisahkan.");
                } else {
                    System.out.println("File diimpor sebagai matriks biasa");
                    view.matrixInputArea.setText(finalMatrixContent);
                }
                
                lastInputMethod = "File: " + Paths.get(filePath).getFileName().toString();
            });
            
        } catch (IOException e) {
            Platform.runLater(() -> view.showErrorDialog("Gagal Membaca File", "Tidak dapat membaca file: " + filePath));
            e.printStackTrace(System.out);
        }
    }

    // Metode untuk memformat matriks menjadi string
    public void handleExportFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Matriks ke File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        File saveFile = fileChooser.showSaveDialog(null);
        if (saveFile != null) {
            try {
                Files.writeString(Paths.get(saveFile.getAbsolutePath()), view.getMatrixInputText());
                Platform.runLater(() -> System.out.println("File berhasil disimpan ke: " + saveFile.getAbsolutePath()));
            } catch (IOException e) {
                Platform.runLater(() -> view.showErrorDialog("Gagal Menyimpan File", e.getMessage()));
            }
        }
    }

    // Metode untuk mengekspor hasil perhitungan ke file
    public void handleExportResult() {
        if (lastResult.isEmpty()) {
            Platform.runLater(() -> view.showErrorDialog("Tidak Ada Hasil", "Belum ada hasil perhitungan untuk diekspor."));
            return;
        }
        
        new Thread(() -> {
            try {
                ioHelper.outputFile(lastSearchMethod, lastInputMethod, lastResult);
                Platform.runLater(() -> System.out.println("Hasil berhasil diekspor ke file."));
            } catch (IOException e) {
                Platform.runLater(() -> view.showErrorDialog("Gagal Ekspor", "Gagal menyimpan hasil: " + e.getMessage()));
                e.printStackTrace(System.out);
            }
        }).start();
    }

    // Handler untuk tombol lihat log
    public void handleShowLog() {
        Platform.runLater(() -> {
            view.showLogWindow();
        });
    }

    public void handleCalculate() {
        view.clearLog(); 
        
        // Memastikan perhitungan berat tidak memblokir GUI Thread (Kemarin error soalnya)
        new Thread(() -> {
            try {
                processCalculation();
            } catch (NumberFormatException e) {
                Platform.runLater(() -> view.showErrorDialog("Input Angka Invalid", e.getMessage()));
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                Platform.runLater(() -> view.showErrorDialog("Error Input Matriks", e.getMessage()));
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Gagal Menghitung: " + e.getMessage());
                e.printStackTrace(System.out); 
                Platform.runLater(() -> view.showErrorDialog("Gagal Menghitung", "Gagal menghitung operasi " + currentFeature + ". Detail di Log Area."));
            }
        }).start();
    }

    private void processCalculation() throws Exception {
        String selectedOperation = currentFeature;
        String selectedMethod = getSelectedMethod();

        System.out.println("==================================================");
        System.out.println("Mulai perhitungan: " + selectedOperation + " (" + selectedMethod + ")");

        double[][] data = parseMatrixInput(view.getMatrixInputText());
        int rowEff = data.length;
        int colEff = data[0].length;
        
        Matrix inputMatrix = createInputMatrix(data, rowEff, colEff, selectedOperation);
        
        // Reassign controllerMatrix jika perlu
        if (selectedOperation.equals("Determinan") || selectedOperation.equals("Invers")) {
            MatrixModel model = new MatrixModel(rowEff, colEff);
            model.setMatrixData(data); 
            this.controllerMatrix = new MatrixController(model); 
        }

        System.out.println("Input Data: "+ "\n" + Arrays.deepToString(data).replace("],", "]\n"));
        System.out.println("Dimensi: " + rowEff + "x" + colEff);

        switch (selectedOperation) {
            case "Determinan":
                handleDeterminant(inputMatrix, selectedMethod, rowEff, colEff);
                break;
            case "Invers":
                handleInverse(inputMatrix, selectedMethod, rowEff, colEff);
                break;
            case "Interpolasi":
                handleInterpolation(inputMatrix, selectedMethod, colEff);
                break;
            case "Regresi": 
                handleRegresi(data, rowEff, colEff);
                break;
            case "SPL": 
                handleSPL(inputMatrix, selectedMethod, rowEff, colEff);
                break;
            default:
                Platform.runLater(() -> view.showErrorDialog("Error", "Operasi tidak dikenal.")); 
                break;
        }

    }
    
    //Fungsi yang menerima inputan matrix
    private Matrix createInputMatrix(double[][] data, int rowEff, int colEff, String selectedOperation) throws IllegalArgumentException {
        if (selectedOperation.equals("Regresi")) return null;
        Matrix inputMatrix = new Matrix(rowEff, colEff);
        inputMatrix.matrix = data;
        return inputMatrix;
    }

    // aplikasi handle eror perfitur
    private void handleDeterminant(Matrix inputMatrix, String selectedMethod, int rowEff, int colEff) { // FIX: Menghilangkan typo 'int' berlebih
        if (rowEff != colEff) {
            Platform.runLater(() -> view.showErrorDialog("Error Dimensi", "Determinan hanya untuk matriks persegi.")); return;
        }
        double det = controllerMatrix.calculateDeterminant(inputMatrix, selectedMethod);
        
        //Simpan hasil untuk export file
        lastSearchMethod = "Determinan - Metode " + selectedMethod;
        lastResult = String.format("Nilai Determinan : %.3f", det);
        
        Platform.runLater(() -> {
            GridPane detResult = view.createSingleResultGrid("Nilai Determinan", det);
            view.setupResultScene(detResult, currentFeature + " (" + selectedMethod + ")");
        });
    }

    private void handleInverse(Matrix inputMatrix, String selectedMethod, int rowEff, int colEff) {
        if (rowEff != colEff) {
            Platform.runLater(() -> view.showErrorDialog("Error Dimensi", "Invers hanya untuk matriks persegi.")); return; 
        }
        System.out.println("Memeriksa determinan matriks menggunakan metode OBE...");
        double detMatrix = controllerMatrix.calculateDeterminant(inputMatrix, "OBE"); 
        if (Math.abs(detMatrix) == 0) {
            Platform.runLater(() -> view.showErrorDialog("Error Invers", "Matriks tidak memiliki invers karena determinannya nol.")); return; 
        }
        System.out.printf("Determinan Matriks %.3f ≠ 0. Melanjutkan perhitungan invers.\n", detMatrix);
        Matrix inversResult = controllerInverse.calculateInverse(inputMatrix, selectedMethod);
        
        if (inversResult == null) {
            Platform.runLater(() -> view.showErrorDialog("Error Internal", "Perhitungan invers gagal. Cek log.")); return;
        }
        
        // Simpan hasil untuk export
        lastSearchMethod = "Invers - Metode " + selectedMethod;
        lastResult = "Matriks Invers:\n" + formatMatrix(inversResult.matrix);

        Platform.runLater(() -> {
            javafx.scene.control.TextArea invResultArea = view.createResultMatrixArea(inversResult.matrix);
            
            // Masukkan TextArea ke GridPane agar sesuai dengan setupResultScene
            GridPane resultGridWrapper = new GridPane();
            resultGridWrapper.add(invResultArea, 0, 0);
            GridPane.setHgrow(invResultArea, Priority.ALWAYS); // Tambahkan Hgrow
            
            view.setupResultScene(resultGridWrapper, currentFeature + " (" + selectedMethod + ")");
        });
    }

    // Metode untuk menangani interpolasi
    private void handleInterpolation(Matrix inputMatrix, String selectedMethod, int colEff) throws NumberFormatException, IllegalArgumentException {
        if (colEff != 2) {
            Platform.runLater(() -> view.showErrorDialog("Error Dimensi", "Interpolasi memerlukan matriks N x 2 (X dan Y).")); return;
        }
        final Double predictX; 
        boolean computeCoefficientsOnly = false;

        if (selectedMethod.equals("Bezier")) {
            predictX = Double.NaN;
            System.out.println("Menghitung Titik Kontrol Bezier (tidak memerlukan X Prediksi).");
        } else {
            String xInputText = view.getPredictXInputText().trim();
            if (xInputText.isEmpty()) {
                predictX = null;
                computeCoefficientsOnly = true;
                System.out.println("Prediksi X dikosongkan: hanya menghitung koefisien polinomial.");
            } else {
                predictX = ioHelper.parseToDouble(xInputText);
                System.out.println("Nilai X Prediksi: " + predictX);
            }
        }

        Matrix interpolasiResult = null;
        if (selectedMethod.equals("Bezier")) {
            interpolasiResult = interpolasiController.calculateInterpolasi(inputMatrix, Double.NaN);
        } else if (computeCoefficientsOnly) {
            double[] coeffs = interpolasiController.getKoefList(inputMatrix);
            interpolasiResult = new Matrix(inputMatrix.rowEff, 2);
            for (int i = 0; i < coeffs.length; i++) interpolasiResult.matrix[i][0] = coeffs[i];
        } else {
            interpolasiResult = interpolasiController.calculateInterpolasi(inputMatrix, predictX);
        }

        // Ambil nilai akhir untuk export
        final boolean coefficientsOnly = (!selectedMethod.equals("Bezier") && predictX == null);
        final double[] finalCoeffs = selectedMethod.equals("Bezier") ? null : interpolasiController.getKoefList(inputMatrix);
        final String finalEquation = (!selectedMethod.equals("Bezier") && finalCoeffs != null) ? interpolasiController.createPolynomialEquationString(finalCoeffs) : null;
        final Double finalPredictedY = (!selectedMethod.equals("Bezier") && !coefficientsOnly) ? interpolasiResult.matrix[0][1] : null;
        final double xMin = (!selectedMethod.equals("Bezier")) ? Arrays.stream(inputMatrix.matrix).mapToDouble(row -> row[0]).min().orElse(Double.NaN) : Double.NaN;
        final double xMax = (!selectedMethod.equals("Bezier")) ? Arrays.stream(inputMatrix.matrix).mapToDouble(row -> row[0]).max().orElse(Double.NaN) : Double.NaN;

        if (!selectedMethod.equals("Bezier") && !coefficientsOnly) {
            if (predictX < xMin || predictX > xMax) {
                throw new IllegalArgumentException("Nilai X prediksi berada di luar domain interpolasi [" + xMin + ", " + xMax + "].");
            } else {
                System.out.println("Nilai X prediksi berada dalam domain interpolasi [" + xMin + ", " + xMax + "].");
            }
        }

        final double[][] bezierMatrix = selectedMethod.equals("Bezier") ? interpolasiResult.matrix : null;

        if (selectedMethod.equals("Bezier")) {
            lastResult = "Titik Kontrol Bezier:\n" + formatMatrix(bezierMatrix);
        } else if (coefficientsOnly) {
            lastResult = "Titik Sampel:\n" + formatMatrix(inputMatrix.matrix) + "\n\nPersamaan Polinomial:\n" + finalEquation;
        } else {
            String domain = "[" + xMin + ", " + xMax + "]";
            lastResult = "Titik Sampel:\n" + formatMatrix(inputMatrix.matrix) + 
                        "\n\nDomain Interpolasi= " + domain +
                        "\n\nPersamaan Polinomial:\n" + finalEquation +
                        "\n\nPrediksi untuk X = " + predictX + ": Y = " + String.format("%.3f", finalPredictedY);
        }

        final String equation = finalEquation;

        Platform.runLater(() -> {
            if (selectedMethod.equals("Bezier")) {
                javafx.scene.control.TextArea bResultArea = view.createResultMatrixArea(bezierMatrix);
                GridPane resultGridWrapper = new GridPane();
                resultGridWrapper.add(new javafx.scene.control.Label("Titik Kontrol Bezier:"), 0, 0);
                resultGridWrapper.add(bResultArea, 0, 1);
                GridPane.setHgrow(bResultArea, Priority.ALWAYS);
                view.setupResultScene(resultGridWrapper, currentFeature + " (Bezier - Titik Kontrol)");
            } else if (coefficientsOnly) {
                GridPane mainResultGrid = new GridPane();
                String pembuka = "Persamaan interpolasi y(x) dengan metode " + selectedMethod;
                mainResultGrid.add(new javafx.scene.control.Label(pembuka), 0, 0);
                mainResultGrid.add(new javafx.scene.control.Label(equation), 0, 1);
                view.setupResultScene(mainResultGrid, currentFeature + " (" + selectedMethod + ")");
            } else {
                GridPane mainResultGrid = new GridPane();
                String pembuka = "Persamaan interpolasi y(x) dengan metode " + selectedMethod;
                String keyText = "Nilai Y untuk X=" + String.format("%.3f", predictX) + " adalah " +String.format("%.3f", finalPredictedY);
                mainResultGrid.add(new javafx.scene.control.Label(pembuka), 0, 0);
                mainResultGrid.add(new javafx.scene.control.Label(equation), 0, 1);
                mainResultGrid.add(new javafx.scene.control.Label("Hasil Prediksi:"), 0, 2);
                mainResultGrid.add(new javafx.scene.control.Label(keyText),0,3);
                view.setupResultScene(mainResultGrid, currentFeature + " (" + selectedMethod + ")");
            }
        });
    }

    private void handleRegresi(double[][] data, int rowEff, int colEff) throws NumberFormatException, IllegalArgumentException, Exception {
        if (rowEff < 2 || colEff < 2) throw new IllegalArgumentException("Regresi memerlukan minimal 2 data point, dengan format (x1 x2 ... y).");
        
        String degreeText = view.getDegreeInputText().trim();
        if (degreeText.isEmpty()) throw new IllegalArgumentException("Masukkan Derajat Polinomial (misal: 1 atau 2).");
        final int degree = Integer.parseInt(degreeText);
        if (degree < 1) throw new NumberFormatException("Derajat harus bilangan bulat positif (>= 1).");
        
        int numVarX = colEff - 1; 
        Matrix M = new Matrix(rowEff, numVarX);
        Matrix b = new Matrix(rowEff, 1);
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < numVarX; j++) { M.matrix[i][j] = data[i][j]; }
            b.matrix[i][0] = data[i][numVarX]; 
        }
        
        RegresiResult regResult = regresiController.calculateRegression(M, b, degree);
        
        String predictXRegresiText = view.getPredictXRegresiInputText().trim();
        final double[] xPredict = parseRegressionPredictX(predictXRegresiText, numVarX);
        final int finalDegree = degree;

        // Simpan hasil untuk export
        lastSearchMethod = "Regresi Linear - Derajat " + degree;
        StringBuilder resultBuilder = new StringBuilder();
        resultBuilder.append("Persamaan Regresi:\n").append(regResult.equation).append("\n");
        if (xPredict != null) {
            double predictedY = regresiController.predict(regResult, xPredict);
            resultBuilder.append("\nPrediksi untuk X = ").append(Arrays.toString(xPredict))
                            .append(": Y = ").append(String.format("%.3f", predictedY));
        }
        lastResult = resultBuilder.toString();

        Platform.runLater(() -> {
            GridPane regresiResultGrid = createRegressionResultGrid(regResult, finalDegree, xPredict);
            view.setupResultScene(regresiResultGrid, currentFeature + " (Least Squares)");
        });
    }

    //Fungsi yang membuat grid baru khusus regresi
    private GridPane createRegressionResultGrid(RegresiResult regResult, int degree, double[] xPredict) {
        GridPane regresiResultGrid = new GridPane();
        regresiResultGrid.add(new javafx.scene.control.Label("Persamaan Regresi (Derajat " + degree + "):"), 0, 0);
        regresiResultGrid.add(new javafx.scene.control.Label(regResult.equation), 0, 1);

        if (xPredict != null) {
            double predictedY = regresiController.predict(regResult, xPredict);
            regresiResultGrid.add(new javafx.scene.control.Label("Hasil Prediksi:"), 0, 2);
            regresiResultGrid.add(view.createSingleResultGrid("Y Prediksi", predictedY), 0, 3);
        }
        return regresiResultGrid;
    }

    private void handleSPL(Matrix inputMatrix, String selectedMethod, int rowEff, int colEff) {
        int methodCode;
        methodCode = switch (selectedMethod) {
            case "Gauss" -> 1;
            case "Gauss-Jordan-SPL" -> 2;
            case "Cramer" -> 3;
            case "Invers" -> 4;
            default -> throw new IllegalArgumentException("Metode SPL tidak valid.");
        };

        SPLSolution splResult = splController.solveSPL(inputMatrix, methodCode);
        
        // Simpan hasil untuk export
        lastSearchMethod = "SPL - Metode " + splResult.methodUsed;
        StringBuilder resultBuilder = new StringBuilder();
        resultBuilder.append("Tipe Solusi: ").append(splResult.solutionType).append("\n\n");
        
        if (splResult.type == 1) {
            resultBuilder.append("Solusi:\n");
            for (int i = 0; i < splResult.singleSolution.length; i++) {
                resultBuilder.append(String.format("x%d = %.3f\n", i + 1, splResult.singleSolution[i]));
            }
        } else if (splResult.type == 2 && (selectedMethod.equals("Gauss") || selectedMethod.equals("Gauss-Jordan-SPL"))) {
            resultBuilder.append("Solusi Parametrik:\n");
            for (String sol : splResult.parametricSolutions) {
                resultBuilder.append(sol).append("\n");
            }
        }
        lastResult = resultBuilder.toString();

        Platform.runLater(() -> {
            // Bungkus VBox dalam GridPane
            GridPane splResultGridWrapper = new GridPane();
            splResultGridWrapper.add(createSPLResultGrid(splResult, selectedMethod), 0, 0);
            view.setupResultScene(splResultGridWrapper, currentFeature + " (" + splResult.methodUsed + ")");
        });
    }

    //Fungsi yang membuat VBox baru khusus SPL
    private javafx.scene.layout.VBox createSPLResultGrid(SPLSolution splResult, String selectedMethod) {
        javafx.scene.layout.VBox splResultBox = new javafx.scene.layout.VBox(10);
        
        if (splResult.type == 1) {
            List<String> solutions = new ArrayList<>();
            for (int i = 0; i < splResult.singleSolution.length; i++) {
                solutions.add(String.format("x%d = %.3f", i + 1, splResult.singleSolution[i]));
            }
            splResultBox.getChildren().add(view.createSolutionBox(splResult.solutionType + " (x1, x2, ...):", solutions));
        } else if (splResult.type == 2 && (selectedMethod.equals("Gauss") || selectedMethod.equals("Gauss-Jordan-SPL"))) {
            splResultBox.getChildren().add(view.createSolutionBox(splResult.solutionType + " (Solusi Parametrik):", splResult.parametricSolutions));
        } else {
            GridPane statusGrid = new GridPane(); // Gunakan GridPane untuk menampilkan status singkat
            statusGrid.add(new javafx.scene.control.Label("Status:"), 0, 0);
            statusGrid.add(new javafx.scene.control.Label(splResult.solutionType), 1, 0);
            splResultBox.getChildren().add(statusGrid);
        }
        return splResultBox;
    }

    // utilsss
    private String getSelectedMethod() {
        return switch (currentFeature) {
            case "Determinan" -> detMethod;
            case "Invers" -> invMethod;
            case "SPL" -> splMethod;
            default -> interMethod; 
        };
    }

    // Fungsi ini diperlukan untuk createResultMatrixTextArea
    public String formatMatrix(double[][] matrix) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                sb.append(String.format("%.3f", matrix[i][j]));
                if (j < matrix[i].length - 1) sb.append("\t");
            }
            if (i < matrix.length - 1) sb.append("\n");
        }
        return sb.toString();
    }
    
    //Fungsi yang mengubah text menjadi matrix dengan menggunakan regex
    private double[][] parseMatrixInput(String text) throws NumberFormatException, IllegalArgumentException {

        String cleanedText = text.trim();
        if (cleanedText.isEmpty()) throw new IllegalArgumentException("Input matriks tidak boleh kosong.");
        String[] rows = cleanedText.split("\\n");
        rows = java.util.Arrays.stream(rows).filter(s -> !s.trim().isEmpty()).toArray(String[]::new);
        if (rows.length == 0) throw new IllegalArgumentException("Input matriks tidak valid atau kosong.");
        int numRows = rows.length; int numCols = -1;
        double[][] matrixData = new double[numRows][];

        // Parsing setiap baris
        for (int i = 0; i < numRows; i++) {
            // Membersihkan whitespace di awal/akhir dan mengganti whitespace berturut-turut dengan spasi tunggal
            String lineClean = rows[i].trim().replaceAll("\\s+", " ");
            String[] elements = lineClean.split(" ");
            if (numCols == -1) {
                numCols = elements.length;
                if (numCols == 0) throw new IllegalArgumentException("Baris pertama kosong. Matriks tidak valid.");
                matrixData[i] = new double[numCols];
            } else if (elements.length != numCols) {
                throw new IllegalArgumentException("Jumlah kolom tidak konsisten antar baris. Baris " + (i + 1) + " memiliki " + elements.length + " kolom, seharusnya " + numCols + ".");
            } else {
                matrixData[i] = new double[numCols];
            }
            
            for (int j = 0; j < numCols; j++) {
                try {
                    matrixData[i][j] = ioHelper.parseToDouble(elements[j]);
                } catch (NumberFormatException e) {
                    throw new NumberFormatException("Elemen matriks di baris " + (i+1) + " kolom " + (j+1) + " ('" + elements[j] + "') bukan angka yang valid.");
                }
            }
        }
        return matrixData;
    }
    // Fungsi yang mengubah text menjadi array X untuk regresi
    private double[] parseRegressionPredictX(String predictXRegresiText, int numVarX) throws NumberFormatException, IllegalArgumentException {
        if (predictXRegresiText.isEmpty()) return null;
        
        double[] xPredict = DoubleStream.of(Arrays.stream(predictXRegresiText.split("\\s+"))
                .filter(s -> !s.isEmpty())
                .mapToDouble(ioHelper::parseToDouble).toArray()).toArray();
        
        if (xPredict.length != numVarX) {
            throw new IllegalArgumentException("Jumlah nilai X prediksi (" + xPredict.length + ") tidak sesuai dengan jumlah variabel independen (" + numVarX + ").");
        }
        return xPredict;
    }
}