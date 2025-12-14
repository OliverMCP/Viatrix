package de.fhfrankfurt.viatrix;

import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.gui.controller.ViatrixMainController;
import de.fhfrankfurt.viatrix.gui.view.MapView2D;
import de.fhfrankfurt.viatrix.utils.FileController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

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

    /**
     * Starts the Viatrix application.
     * @param stage the primary stage for this application
     * @throws IOException if an I/O error occurs during loading
     */
    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Starting Viatrix Application...");
        // Get simulation manager, state and map view
        SimulationManager manager = SimulationManager.getInstance();
        MapView2D mapView = manager.getMapView();

        logger.info("Loading simulation configuration...");
        // Get the simulation config file
        String configFile = FileController.openSumoConfigFile().getAbsolutePath();
        manager.loadSimulation(configFile);

        logger.info("Setting up main UI Window...");
        // Load main FXML layout
        FXMLLoader fxmlLoader = new FXMLLoader(ViatrixApplication.class.getResource("viatrix-main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 720, true, SceneAntialiasing.DISABLED);

        // Get controller and main border pane
        ViatrixMainController controller = fxmlLoader.getController();
        BorderPane borderPane = controller.getMainBorderPane();

        // Set up the stage
        stage.getIcons().add(new Image(Objects.requireNonNull(ViatrixApplication.class.getResourceAsStream("assets/images/icon.png"))));
        stage.setTitle("Viatrix");
        stage.setScene(scene);
        borderPane.setCenter(mapView);
        stage.show();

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