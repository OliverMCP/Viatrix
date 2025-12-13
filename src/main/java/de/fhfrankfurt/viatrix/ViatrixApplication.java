package de.fhfrankfurt.viatrix;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.StressTest;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import de.fhfrankfurt.viatrix.gui.controller.VehicleInjectionController;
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

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class ViatrixApplication extends Application {
    Logger logger = Logger.getLogger(ViatrixApplication.class.getName());

    @Override
    public void start(Stage stage) throws IOException {
        // Get simulation manager, state and map view
        SimulationManager manager = SimulationManager.getInstance();
        SimulationState state = manager.getSimulationState();
        MapView2D mapView = manager.getMapView();

        // Get simulation config file
        String configFile = FileController.openSumoConfigFile().getAbsolutePath();
        manager.loadSimulation(configFile);

        // Load main FXML layout
        FXMLLoader fxmlLoader = new FXMLLoader(ViatrixApplication.class.getResource("viatrix-main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 720, true, SceneAntialiasing.DISABLED);

        // Get controller and main border pane
        ViatrixMainController controller = fxmlLoader.getController();
        BorderPane borderPane = controller.getMainBorderPane();

        // Set up the stage
        stage.getIcons().add(new Image(ViatrixApplication.class.getResourceAsStream("assets/images/icon.png")));
        stage.setTitle("Viatrix");
        stage.setScene(scene);
        borderPane.setCenter(mapView);

        stage.show();

        // Load a demo simulation file from the desktop
        //String configFile = System.getProperty("user.home") + File.separator + "Desktop" + File.separator + "Test.sumocfg";

        // Start the simulation thread
        manager.runSimulationThread();
    }

    public static void main(String[] args) {
        launch();
    }
}