package de.fhfrankfurt.viatrix;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.gui.controller.ViatrixMainController;
import de.fhfrankfurt.viatrix.gui.view.MapView2D;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * Main application class for Viatrix, a traffic simulation viewer and controller.
 *
 * <p>This class initializes the JavaFX application, loads the main UI layout,
 * and starts the simulation thread.</p>
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Loading the simulation configuration file.</li>
 *   <li>Setting up the main application window.</li>
 *   <li>Starting the simulation thread.</li>
 * </ul>
 *
 * <p>Usage:</p>
 * <pre>
 * java -jar viatrix.jar
 * </pre>
 */
public class ViatrixApplication extends Application {
    Logger logger = Logger.getLogger(ViatrixApplication.class.getName());

    /* TODO:
    - Delete unnecessary vehicles
    - Render TLs
    - TL Edit View
    - Vehicle Edit View
    - MenuBar
    - About View
    - AnalyticsView
    - Export CSV/PDF Dialog
    - Optional: 3D Views
     */


    /**
     * Starts the Viatrix application.
     * @param stage the primary stage for this application
     * @throws IOException if an I/O error occurs during loading
     */
    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Starting Viatrix Application...");
        // Get simulation manager, state and map view

        // Load Theme
        //Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        //Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());

        SimulationManager manager = SimulationManager.getInstance();
        //MapView2D mapView = manager.getMapView();


        logger.info("Loading simulation configuration...");
        // Get the simulation config file
        File configFile = DialogUtils.openSumoConfigFile();
        if (!configFile.exists()) {
            logger.severe("Error! Couldn't open the SUMO configuration file.");
            DialogUtils.showAlert(Alert.AlertType.ERROR, "Error", "Error opening file.", "Couldn't open the SUMO configuration file. Make sure the file exists");
            return;
        }

        // Start SUMO with the selected config
        manager.loadSimulation(configFile);

        logger.info("Setting up main UI Window...");
        // Load main FXML layout
        FXMLLoader fxmlLoader = new FXMLLoader(ViatrixApplication.class.getResource("viatrix-main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 720, true, SceneAntialiasing.DISABLED);

        // Get controller and main border pane
        ViatrixMainController controller = fxmlLoader.getController();

        // Set up the stage
        stage.getIcons().add(new Image(Objects.requireNonNull(ViatrixApplication.class.getResourceAsStream("assets/images/icon.png"))));
        stage.setTitle("Viatrix");
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(_ -> {
            manager.stopSimulationThread();
        });

        logger.info("Starting simulation thread...");

        // Start the simulation thread
        manager.runSimulationThread();

        logger.info("Viatrix Application started successfully.");
    }

    /**
     * The main entry point for the Viatrix application.
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch();
    }
}