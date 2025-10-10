package helpers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

import javafx.application.Platform;
import javafx.scene.control.TextInputDialog;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import datatypes.Matrix;

public class IOHelper {
    
    public Double parseToDouble(String fInput) throws NumberFormatException {
        // input dengan tanda koma
        fInput = fInput.replace(",", ".");
        // untuk input berbentuk pecahan
        if (fInput.contains("/")) {
            String[] parts = fInput.split("/");
            if (parts.length != 2) {
                throw new NumberFormatException("Format pecahan tidak valid: " + fInput);
            }
            double numerator = Double.parseDouble(parts[0]);
            double denominator = Double.parseDouble(parts[1]);
            if (denominator == 0) {
                throw new NumberFormatException("Penyebut tidak boleh nol: " + fInput);
            }

            return numerator / denominator;
        }
        return Double.parseDouble(fInput);
    }

    public static Matrix readMatrixFromFile(String filePath) throws IOException {
        IOHelper io = new IOHelper();
        ArrayList<double[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Split berdasarkan spasi (bisa 1 atau lebih)
                String[] tokens = line.split("\\s+");
                double[] row = new double[tokens.length];

                for (int i = 0; i < tokens.length; i++) {
                    row[i] = io.parseToDouble(tokens[i]);
                }

                rows.add(row);
            }
        }

        int numRows = rows.size();
        if (numRows == 0)
            throw new IOException("File kosong atau tidak berisi data matriks.");

        int numCols = rows.get(0).length;
        for (int i = 1; i < numRows; i++) {
            if (rows.get(i).length != numCols) {
                throw new IOException("Jumlah kolom tidak konsisten pada baris " + (i + 1));
            }
        }

        Matrix M = new Matrix(numRows, numCols);
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numCols; j++) {
                M.matrix[i][j] = rows.get(i)[j];
            }
        }

        return M;
    }
    // Membaca matriks dari file dengan penanganan kesalahan dan prompt ulang
    public static Matrix inputMatrixFromFile() throws IOException {
        Scanner input = new Scanner(System.in);

        while (true) {
            System.out.print("Masukkan nama file input: ");
            String fileName = input.nextLine().trim();
            System.out.println();

            if (!fileName.endsWith(".txt")) {
                fileName += ".txt";
            }

            Path cek;
            if (Files.exists(Paths.get(fileName))) {
                // user memberi path langsung
                cek = Paths.get(fileName).toAbsolutePath();
            } else {
                // cari di folder input/
                cek = Paths.get(System.getProperty("user.dir"), "test/input", fileName).toAbsolutePath();
            }

            if (Files.exists(cek)) {
                System.out.println("Membaca matriks dari: " + cek);
                try {
                    return readMatrixFromFile(cek.toString());
                } catch (IOException e) {
                    System.out.println("Terjadi kesalahan saat membaca file: " + e.getMessage());
                    System.out.println();
                }
            } else {
                System.out.println("File tidak ditemukan: " + cek);
                System.out.println();
            }
        }
    }
    // Inner class untuk menyimpan data yang dibaca dari file input
    public class FileData { 
        public Matrix M;      // variabel independen
        public Matrix b;      // variabel dependen
        public int degree;    // derajat polinomial
    }

    // Membaca file untuk Regresi
    public FileData parseFileRegression(String filename) throws IOException {
        IOHelper io = new IOHelper();
        List<double[]> rows = new ArrayList<>();
        int degree = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");

                // cek apakah ini baris terakhir (derajat m)
                if (parts.length == 1) {
                    degree = Integer.parseInt(parts[0]);
                } else {
                    double[] nums = Arrays.stream(parts).mapToDouble(io::parseToDouble).toArray();
                    rows.add(nums);
                }
            }
        }

        if (rows.isEmpty()) {
            throw new IOException("File kosong atau tidak berisi data matriks.");

        }

        int n = rows.size();
        int k = rows.get(0).length - 1; // k variabel independen, 1 variabel dependen

        Matrix M = new Matrix(n, k);
        Matrix b = new Matrix(n, 1);

        for (int i = 0; i < n; i++) {
            double[] row = rows.get(i);
            for (int j = 0; j < k; j++) {
                M.matrix[i][j] = row[j];
            }
            b.matrix[i][0] = row[k];
        }

        FileData result = new FileData();
        result.M = M;
        result.b = b;
        result.degree = degree;
        return result;
    }
    // Cek apakah nama file sudah ada di folder result
    public static boolean checkFileName(String nama) {
        Path cek = Paths.get(System.getProperty("user.dir"), "result", nama).toAbsolutePath();
        return !Files.exists(cek);
    }

    // Menyimpan hasil ke file dengan prompt nama file di GUI
    public static void outputFile(String searchMethod, String inputMethod, String result) throws IOException {
        try {
            // Menggunakan JavaFX Dialog untuk input di GUI thread
            CompletableFuture<String> future = new CompletableFuture<>();
            
            Platform.runLater(() -> {
                String fileName = promptForFileName();
                future.complete(fileName);
            });
            
            String fileName = future.get(); // Tunggu hasil dari GUI thread
            
            if (fileName == null || fileName.isEmpty()) {
                System.out.println("Ekspor dibatalkan oleh pengguna.");
                return;
            }
            
            if (!fileName.endsWith(".txt")) {
                fileName += ".txt";
            }
            
            Path resFolder = Paths.get(System.getProperty("user.dir"), "result", fileName).toAbsolutePath();
            
            // Buat folder result jika belum ada
            Files.createDirectories(resFolder.getParent());
            
            try (BufferedWriter resOutput = Files.newBufferedWriter(resFolder, StandardCharsets.UTF_8)) {
                resOutput.write("Metode Perhitungan: " + searchMethod + "\n");
                resOutput.write("Metode Input: " + inputMethod + "\n");
                resOutput.write("=".repeat(50) + "\n\n");
                resOutput.write(result + "\n");
                System.out.println();
                System.out.println("File " + fileName + " berhasil disimpan di folder 'result'");
                System.out.println("Path lengkap: " + resFolder);
                System.out.println();
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new IOException("Gagal mendapatkan nama file: " + e.getMessage(), e);
        }
    }
    // Prompt dialog untuk mendapatkan nama file di GUI thread
    private static String promptForFileName() {
    String fileName = null;
    boolean validName = false;
    
    while (!validName) {
        TextInputDialog dialog = new TextInputDialog("output");
        dialog.setTitle("Simpan Hasil");
        dialog.setHeaderText("Export Hasil Perhitungan");
        dialog.setContentText("Masukkan nama file:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return null; // User membatalkan
        }
        
        fileName = result.get().trim();
        if (fileName.isEmpty()) {
            continue;
        }
        
        if (!fileName.endsWith(".txt")) {
            fileName += ".txt";
        }
        
        if (checkFileName(fileName)) {
            validName = true;
        } else {
            // Tampilkan alert file sudah ada
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
            alert.setTitle("File Sudah Ada");
            alert.setHeaderText("Nama file sudah digunakan");
            alert.setContentText("Silakan pilih nama file lain.");
            alert.showAndWait();
        }
    }
    
    return fileName;
}


}
