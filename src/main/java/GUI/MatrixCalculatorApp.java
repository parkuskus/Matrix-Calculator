package GUI;

import javafx.application.Application;
import javafx.stage.Stage;

import controller.InversController;
import controller.MatrixController;
import controller.MatrixModel;
import controller.InterpolasiController;
import controller.RegresiController;
import controller.SPLController;
import helpers.IOHelper;

public class MatrixCalculatorApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        //Inisialisasi model dan controller
        // Inisialisasi model
        MatrixModel initialModel = new MatrixModel(1, 1);
        
        MatrixController controllerMatrix = new MatrixController(initialModel);
        InversController controllerInverse = new InversController();
        InterpolasiController interpolasiController = new InterpolasiController();
        RegresiController regresiController = new RegresiController();
        SPLController splController = new SPLController();
        IOHelper ioHelper = new IOHelper();

        //Inisialisasi view
        MainLayout view = new MainLayout();
        
        //Inisialisasi Presenter (Logic Layer)
        CalculationPresenter presenter = new CalculationPresenter(
            view, 
            controllerMatrix, 
            controllerInverse, 
            interpolasiController, 
            regresiController, 
            splController,
            ioHelper
        );

        // wrting
        view.setPresenter(presenter);
        
        // Apply ridireksi konsol
        view.applyConsoleRedirection(); 
        
        // show scene
        view.setupInitialScene(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}