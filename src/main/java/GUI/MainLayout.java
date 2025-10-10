package GUI;

import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import view.PrettyPrint;

import java.io.File;
import java.io.PrintStream;
import java.util.List;

public class MainLayout {

    // Field UI
    private StackPane rootStack = new StackPane();
    private GridPane initialGrid = new GridPane();
    public TextArea matrixInputArea = new TextArea();
    
    // Log Area akan menjadi bagian dari jendela terpisah
    private TextArea logArea = new TextArea();
    
    private TextField predictXInput = new TextField();
    private TextField degreeInput = new TextField("1"); 
    private TextArea predictXRegresiInput = new TextArea();
    
    // Tambahan: Kontainer VBox untuk menampung hasil
    private VBox resultContainer = new VBox();
    
    // Tombol & Label UI
    private final Button calculateButton = new Button("Hitung Operasi");
    private final Button backButton = new Button("Kembali ke Awal");
    private final Button showLogButton = new Button("Lihat Langkah-langkah"); 
    private final Label predictXLabel = new Label("Nilai X Prediksi:");
    private final Label degreeLabel = new Label("Derajat Polinomial:");
    private final Label predictXRegresiLabel = new Label("Nilai X Prediksi (pisahkan dengan spasi):");
    
    //Bagian metode input
    private final Button importButton = new Button("Import File") ;
    private final Button eksportButton = new Button("Eksport File");
    private final Button exportResultButton = new Button("Export Hasil");

    // Tombol Fitur (Sidebar)
    private final Button detButton = new Button("Determinan");
    private final Button invButton = new Button("Invers");
    private final Button interButton = new Button("Interpolasi");
    private final Button regresiButton = new Button("Regresi"); 
    private final Button splButton = new Button("SPL"); 

    // Tombol Metode Horizontal
    private final HBox methodButtonBox = new HBox(10);
    private final Button btnKofaktor = new Button("Kofaktor");
    private final Button btnOBE = new Button("OBE");
    private final Button btnAdjoint = new Button("Adjoint");
    private final Button btnGaussJordan = new Button("Gauss-Jordan");
    private final Button btnPolinomial = new Button("Polinomial");
    private final Button btnBezier = new Button("Bezier");
    private final Button btnSPLGauss = new Button("Gauss");
    private final Button btnSPLGaussJordan = new Button("Gauss-Jordan-SPL");
    private final Button btnSPLCramer = new Button("Cramer");
    private final Button btnSPLInvers = new Button("Invers");

    private CalculationPresenter presenter;
    private Stage primaryStage;
    
    private Stage logStage; // Referensi ke jendela log

    public MainLayout() {
        logArea.setEditable(false);
        setupMethodButtons();
    }

    // Sistem ridireksi konsol ke TextArea
    private class ConsoleRedirector extends PrintStream {
        private TextArea output;
        public ConsoleRedirector(TextArea output) {
            super(System.out); 
            this.output = output;
        }
        @Override
        public void write(byte[] buf, int off, int len) {
            String text = new String(buf, off, len);
            Platform.runLater(() -> {
                output.appendText(text);
            });
        }
    }
    
    public void applyConsoleRedirection() {
          System.setOut(new ConsoleRedirector(logArea));
          System.out.println("Sistem Kalkulator Matriks dimulai...");
    }
    
    // SETUP
    public void setPresenter(CalculationPresenter presenter) {
        this.presenter = presenter;

        calculateButton.setOnAction(e -> presenter.handleCalculate());
        
        // Panggil reset di Presenter saat Kembali ke Awal
        backButton.setOnAction(e -> { 
            presenter.handleReset();
            setupInitialScene(this.primaryStage); 
        }); 

        //Bind tombol log ke handler di presenter
        showLogButton.setOnAction(e -> presenter.handleShowLog());

        importButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Pilih File Matriks (.txt)");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
            File selectedFile = fileChooser.showOpenDialog(primaryStage);
            if (selectedFile != null) {
                presenter.handleImportFile(selectedFile.getAbsolutePath());
            }
        });

        eksportButton.setOnAction(e -> presenter.handleExportFile());
        exportResultButton.setOnAction(e -> presenter.handleExportResult());

        detButton.setOnAction(e -> { presenter.setCurrentFeature("Determinan"); presenter.updateView(); });
        invButton.setOnAction(e -> { presenter.setCurrentFeature("Invers"); presenter.updateView(); });
        interButton.setOnAction(e -> { presenter.setCurrentFeature("Interpolasi"); presenter.updateView(); });
        regresiButton.setOnAction(e -> { presenter.setCurrentFeature("Regresi"); presenter.updateView(); });
        splButton.setOnAction(e -> { presenter.setCurrentFeature("SPL"); presenter.updateView(); });

        btnKofaktor.setOnAction(e -> { presenter.setDetMethod("Kofaktor"); presenter.updateView(); });
        btnOBE.setOnAction(e -> { presenter.setDetMethod("OBE"); presenter.updateView(); });
        btnAdjoint.setOnAction(e -> { presenter.setInvMethod("Adjoint"); presenter.updateView(); });
        btnGaussJordan.setOnAction(e -> { presenter.setInvMethod("Gauss-Jordan"); presenter.updateView(); });
        btnPolinomial.setOnAction(e -> { presenter.setInterMethod("Polinomial"); presenter.updateView(); });
        btnBezier.setOnAction(e -> { presenter.setInterMethod("Bezier"); presenter.updateView(); });
        btnSPLGauss.setOnAction(e -> { presenter.setSPLMethod("Gauss"); presenter.updateView(); });
        btnSPLGaussJordan.setOnAction(e -> { presenter.setSPLMethod("Gauss-Jordan-SPL"); presenter.updateView(); });
        btnSPLCramer.setOnAction(e -> { presenter.setSPLMethod("Cramer"); presenter.updateView(); });
        btnSPLInvers.setOnAction(e -> { presenter.setSPLMethod("Invers"); presenter.updateView(); });
    }
    
    //Menampilkan Log di Jendela Baru
    public void showLogWindow() {
        if (logStage == null) {
            logStage = new Stage();
            logStage.setTitle("Langkah-Langkah Perhitungan");
            
            VBox logLayout = new VBox(10);
            logLayout.setPadding(new Insets(10));
            
            // Masukkan logArea (yang sudah menampung output System.out) ke layout baru
            logArea.setPrefSize(600, 400);
            logLayout.getChildren().addAll(
                new Label("Detail Langkah-Langkah Perhitungan:"),
                logArea
            );
            
            logStage.setScene(new Scene(logLayout));
            logStage.show();
        } else if (!logStage.isShowing()) {
            logStage.show();
        } else {
            logStage.requestFocus();
        }
    }
    
    private void setupMethodButtons() {
        methodButtonBox.getChildren().addAll(
            btnKofaktor, btnOBE, btnAdjoint, btnGaussJordan, 
            btnPolinomial, btnBezier,
            btnSPLGauss, btnSPLGaussJordan, btnSPLCramer, btnSPLInvers
        );
    }

    public void setupInitialScene(Stage stage) { 
        this.primaryStage = stage;
        
        initialGrid.setVgap(15); initialGrid.setHgap(20);
        initialGrid.setAlignment(Pos.TOP_LEFT); initialGrid.setPadding(new Insets(20));
        initialGrid.getChildren().clear(); 
        
        // Col Constraints
        ColumnConstraints colFeature = new ColumnConstraints(150); 
        ColumnConstraints colContent = new ColumnConstraints();
        colContent.setHgrow(Priority.ALWAYS); 
        initialGrid.getColumnConstraints().clear();
        initialGrid.getColumnConstraints().addAll(colFeature, colContent); 

        // Sidebar
        VBox featureBox = new VBox(10);
        featureBox.setPadding(new Insets(10));
        featureBox.setStyle("-fx-border-color: lightgray; -fx-background-color: #f4f4f4;");
        Label featureTitle = new Label("Fitur:"); featureTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14pt;");
        detButton.setMaxWidth(Double.MAX_VALUE); invButton.setMaxWidth(Double.MAX_VALUE);
        interButton.setMaxWidth(Double.MAX_VALUE); regresiButton.setMaxWidth(Double.MAX_VALUE);
        splButton.setMaxWidth(Double.MAX_VALUE); 
        featureBox.getChildren().addAll(featureTitle, detButton, invButton, interButton, regresiButton, splButton);
        initialGrid.add(featureBox, 0, 0, 1, 10); 
        GridPane.setVgrow(featureBox, Priority.ALWAYS);

        // Content
        int contentRow = 0;
        Label titleLabel = new Label("KALKULATOR MATRIKS"); titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18pt;");
        initialGrid.add(titleLabel, 1, contentRow++); GridPane.setHalignment(titleLabel, HPos.CENTER);
        
        Label methodTitle = new Label("Metode:"); methodTitle.setStyle("-fx-font-weight: bold;");
        VBox methodContainer = new VBox(5, methodTitle, methodButtonBox);
        initialGrid.add(methodContainer, 1, contentRow++); 

        HBox degreeBox = new HBox(10, degreeLabel, degreeInput); degreeBox.setAlignment(Pos.CENTER_LEFT);
        initialGrid.add(degreeBox, 1, contentRow++); GridPane.setHalignment(degreeBox, HPos.LEFT);
        
        Label inputLabel = new Label("Input Matriks (Spasi = Kolom, Enter = Baris):"); inputLabel.setStyle("-fx-font-weight: bold;");
        initialGrid.add(inputLabel, 1, contentRow++); GridPane.setHalignment(inputLabel, HPos.LEFT);
        
        matrixInputArea.setPromptText("Contoh: 1 2 3 [spasi kolom]\n4 5 6 [enter baris]");
        matrixInputArea.setPrefHeight(100); initialGrid.add(matrixInputArea, 1, contentRow++); 

        HBox fileBox = new HBox(10, importButton, eksportButton); fileBox.setAlignment(Pos.CENTER_LEFT);
        initialGrid.add(fileBox, 1, contentRow++); GridPane.setHalignment(fileBox, HPos.LEFT);
        
        // Tambahan Input Prediksi X untuk Interpolasi dan Regresi
        HBox predictXInterpBox = new HBox(10, predictXLabel, predictXInput); predictXInterpBox.setAlignment(Pos.CENTER_LEFT);
        predictXInput.setPromptText("Kosongkan untuk hanya menghitung koefisien (Polinomial). Isi untuk prediksi Y.");
        initialGrid.add(predictXInterpBox, 1, contentRow++); GridPane.setHalignment(predictXInterpBox, HPos.LEFT);
        HBox predictXRegresiBox = new HBox(10, predictXRegresiLabel, predictXRegresiInput); predictXRegresiBox.setAlignment(Pos.CENTER_LEFT);
        predictXRegresiInput.setPrefHeight(40);
        initialGrid.add(predictXRegresiBox, 1, contentRow++); GridPane.setHalignment(predictXRegresiBox, HPos.LEFT);
        
        GridPane.setMargin(calculateButton, new Insets(20, 0, 0, 0));
        initialGrid.add(calculateButton, 1, contentRow++); GridPane.setHalignment(calculateButton, HPos.CENTER); 
        
        // Sembunyikan tombol log saat setup awal 
        showLogButton.setVisible(false); showLogButton.setManaged(false);

        if (presenter != null) {
            presenter.updateView();
        }
        
        rootStack.getChildren().add(initialGrid);
        
        if (stage.getScene() == null) {
            Scene scene = new Scene(rootStack, 900, 750); 
            stage.setTitle("Kalkulator Matriks - Kami Perintis Bukan Pewaris");
            stage.setScene(scene);
        }
        stage.show();
    }
    
    // Fungsi untuk memperbarui tampilan berdasarkan fitur dan metode yang dipilih
    
    public void updateView(String currentFeature, String detMethod, String invMethod, String interMethod, String splMethod) {
        
        String selectedSubMethod = this.getSelectedMethod(currentFeature, detMethod, invMethod, interMethod, splMethod);

        // Mengatur Style Tombol Fitur (Sidebar ini yak)
        detButton.setStyle(currentFeature.equals("Determinan") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
        invButton.setStyle(currentFeature.equals("Invers") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
        interButton.setStyle(currentFeature.equals("Interpolasi") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
        regresiButton.setStyle(currentFeature.equals("Regresi") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
        splButton.setStyle(currentFeature.equals("SPL") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");

        //Mengatur Style dan Visibilitas Tombol Metode (Horizontal ini yak)
        boolean isRegresi = currentFeature.equals("Regresi");
        boolean isInterpolasi = currentFeature.equals("Interpolasi");
        boolean isSPL = currentFeature.equals("SPL");

        for (javafx.scene.Node node : methodButtonBox.getChildren()) {
            if (node instanceof Button btn) {
                String name = btn.getText();
                boolean selected = false;
                boolean visible = false;

                if (currentFeature.equals("Determinan")) {
                    visible = name.equals("Kofaktor") || name.equals("OBE");
                    if (visible && name.equals(detMethod)) selected = true;
                } else if (currentFeature.equals("Invers")) {
                    visible = name.equals("Adjoint") || name.equals("Gauss-Jordan");
                    if (visible && name.equals(invMethod)) selected = true;
                } else if (isInterpolasi) {
                    visible = name.equals("Polinomial") || name.equals("Bezier"); 
                    if (visible && name.equals(interMethod)) selected = true;
                } else if (isSPL) {
                    visible = name.equals("Gauss") || name.equals("Gauss-Jordan-SPL") || name.equals("Cramer") || name.equals("Invers");
                    if (visible && name.equals(splMethod)) selected = true;
                }

                btn.setVisible(visible);
                btn.setManaged(visible); 
                btn.setStyle(selected ? "-fx-font-weight: bold; -fx-background-color: #add8e6;" : "");
            }
        }
        
        //Kontrol Visibilitas Input
        degreeInput.setVisible(isRegresi); degreeInput.setManaged(isRegresi);
        degreeLabel.setVisible(isRegresi); degreeLabel.setManaged(isRegresi);

        predictXRegresiInput.setVisible(isRegresi); predictXRegresiInput.setManaged(isRegresi);
        predictXRegresiLabel.setVisible(isRegresi); predictXRegresiLabel.setManaged(isRegresi);
        
        boolean showPredictXInterp = isInterpolasi && !selectedSubMethod.equals("Bezier"); 
        predictXInput.setVisible(showPredictXInterp); predictXInput.setManaged(showPredictXInterp);
        predictXLabel.setVisible(showPredictXInterp); predictXLabel.setManaged(showPredictXInterp);
        
        // Update Input Data Label
        Label inputLabel = (Label) initialGrid.getChildren().stream()
            .filter(node -> GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) == 3 && GridPane.getColumnIndex(node) == 1)
            .findFirst().orElse(null);

        if (inputLabel != null) {
            if (isRegresi) {
                inputLabel.setText("Input Data (x1 x2 ... y):");
            } else if (isSPL) {
                inputLabel.setText("Input Matriks Augmentasi [A|B]:");
            } else {
                inputLabel.setText("Input Matriks (Spasi = Kolom, Enter = Baris):");
            }
        }
    }
    
    // Fungsi untuk mendapatkan metode yang dipilih berdasarkan fitur saat ini
    private String getSelectedMethod(String currentFeature, String detMethod, String invMethod, String interMethod, String splMethod) {
        if (currentFeature.equals("Determinan")) return detMethod;
        if (currentFeature.equals("Invers")) return invMethod;
        if (currentFeature.equals("SPL")) return splMethod;
        return interMethod;
    }

    // Result Scene Setup
    public void setupResultScene(GridPane resultContentGrid, String title) {
        // Hapus elemen hasil sebelumnya dan log area yang sudah tidak digunakan di sini
        initialGrid.getChildren().removeIf(node -> {
            Integer rowIndex = GridPane.getRowIndex(node);
            return rowIndex != null && rowIndex >= 10; 
        });
        
        int row = 10;
        Label titleLabel = new Label("Hasil Operasi: " + title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14pt;");
        initialGrid.add(titleLabel, 1, row++);
        GridPane.setHalignment(titleLabel, HPos.CENTER);
        
        
        //hasil matriks akan di masukkan ke dalam resultContentGrid
        resultContentGrid.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(resultContentGrid, Priority.ALWAYS);
        
        // Bersihin dan masukin hasil ke dalam resultContainer
        resultContainer.getChildren().clear();
        resultContainer.getChildren().add(resultContentGrid);
        resultContainer.setPrefHeight(250); 
        resultContainer.setMaxWidth(Double.MAX_VALUE); // PENTING: Maksimumkan lebar VBox
        resultContainer.setStyle("-fx-border-color: lightgray; -fx-padding: 10;");
        
        //Masukkan resultContainer ke dalam ScrollPane
        javafx.scene.control.ScrollPane scrollPane = new javafx.scene.control.ScrollPane(resultContainer);
        
        //Scrollpane untuk bisa di scroll horizontal dan vertical
        scrollPane.setPrefHeight(270); 
        scrollPane.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        GridPane.setMargin(scrollPane, new Insets(10, 0, 10, 0));
        initialGrid.add(scrollPane, 1, row++); 
        GridPane.setHalignment(scrollPane, HPos.LEFT);
        
        // Tampilkan tombol log dan pastikan dia dimanage/visible di result scene
        showLogButton.setVisible(true); showLogButton.setManaged(true);
        
        // HBox untuk Export Hasil, Lihat Langkah-langkah, dan Kembali ke Awal
        HBox buttonBox = new HBox(10, exportResultButton, showLogButton, backButton);
        buttonBox.setAlignment(Pos.CENTER);
        GridPane.setMargin(buttonBox, new Insets(10, 0, 0, 0));
        initialGrid.add(buttonBox, 1, row);
        GridPane.setHalignment(buttonBox, HPos.CENTER);
    }
    
    // Fungsi untuk membuat GridPane hasil tunggal (untuk Determinan & Regresi)
    public GridPane createSingleResultGrid(String title, double value) { 
        GridPane resultGrid = new GridPane();
        resultGrid.setVgap(10); 
        resultGrid.setHgap(10); 
        
        resultGrid.setAlignment(Pos.TOP_LEFT);
        
        //Collumn Constraints agar kolom nilai meregang
        ColumnConstraints colTitle = new ColumnConstraints();
        ColumnConstraints colValue = new ColumnConstraints();
        colValue.setHgrow(Priority.ALWAYS); // Kolom nilai akan mengisi ruang
        resultGrid.getColumnConstraints().addAll(colTitle, colValue);
        
        Label titleLabel = new Label(title + ":");
        Label valueLabel = new Label(String.format("%.3f", value));
        
        // Label dimasukkan ke Grid
        resultGrid.add(titleLabel, 0, 0);
        resultGrid.add(valueLabel, 1, 0); 
        
        GridPane.setHalignment(titleLabel, HPos.LEFT);
        GridPane.setHalignment(valueLabel, HPos.LEFT);
        return resultGrid;

        
}    // Untuk hasil matriks (Det, Invers, SPL, dll)
    public TextArea createResultMatrixArea(double[][] result) {
        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(false); 
        resultArea.setPrefHeight(200);
        resultArea.setMaxWidth(Double.MAX_VALUE);
        resultArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        

        if (result != null && result.length > 0) {
            String prettyMatrix = PrettyPrint.printMatrix(result, 3);
            resultArea.setText(prettyMatrix);
        } else {
            resultArea.setText("Hasil Matriks Kosong");
        }

        return resultArea;
    }

    // Untuk solusi berbentuk list string (misal Interpolasi, Regresi, SPL parametrik)
    public VBox createSolutionBox(String title, List<String> solutions) {
        VBox solutionBox = new VBox(5);
        solutionBox.setMaxWidth(Double.MAX_VALUE);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        solutionBox.getChildren().add(titleLabel);

        for (String sol : solutions) {
            TextArea solArea = new TextArea(sol);
            solArea.setEditable(false);
            
            solArea.setWrapText(false); 
            
            solArea.setMaxWidth(Double.MAX_VALUE);
            
            // Mengatur tinggi TextArea agar menyesuaikan baris konten
            solArea.setPrefRowCount(Math.min(10, (int) (sol.lines().count() + 2)));
            
            solutionBox.getChildren().add(solArea);
        }

        return solutionBox;
    }


    // Getter & Setter
    public String getMatrixInputText() { return matrixInputArea.getText(); }
    public String getPredictXInputText() { return predictXInput.getText(); }
    public String getDegreeInputText() { return degreeInput.getText(); }
    public String getPredictXRegresiInputText() { return predictXRegresiInput.getText(); }
    public void clearLog() { logArea.clear(); }
    public void setDegreeInput(String value) {degreeInput.setText(value); }
    public void setPredictXRegresiInput(String value) {predictXRegresiInput.setText(value); }
    
    // Fungsi untuk mereset semua input
    public void clearInput() {
        matrixInputArea.clear();
        predictXInput.clear();
        degreeInput.setText("1");
        predictXRegresiInput.clear();
        clearLog();
    }
    
    // Dialog Error
    public void showErrorDialog(String title, String message) { 
        // Logika Error Dialog
        Stage errorStage = new Stage();
        VBox errorLayout = new VBox(15, new Label(message), new Button("OK"));
        errorLayout.setAlignment(Pos.CENTER); errorLayout.setPadding(new Insets(20));
        Button okButton = (Button) errorLayout.getChildren().get(1);
        okButton.setOnAction(e -> errorStage.close());
        errorStage.setTitle(title);
        errorStage.setScene(new Scene(errorLayout, 350, 150));
        errorStage.show();
    }
}