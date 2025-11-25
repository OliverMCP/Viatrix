package de.fhfrankfurt.viatrix;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.utils.FileController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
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
        /*
         Start the Window
         Load a sumocfg as test file
         Connect to SUMO and load a simulation
         Print simulation entities in console, do a time-step and iterate 5x
         */

        // Disable logging for demo purposes
        LogManager.getLogManager().reset();

        // Load the Window
        FXMLLoader fxmlLoader = new FXMLLoader(ViatrixApplication.class.getResource("viatrix-main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 720);
        stage.setTitle("Viatrix");
        stage.setScene(scene);
        stage.show();

        // Choose a config file
        logger.info("Starting ViatrixApplication");
        File sumoConfig = FileController.openSumoConfigFile();

        // Make sure the config exists and is not null
        if  (sumoConfig == null || !sumoConfig.exists()) {
            logger.warning("SumoConfig file not found. Please check if config file exists and try again.");
            return;
        }
        logger.info("SumoConfig file found! Starting SUMO.");

        // Instantiate the Wrapper
        TraasWrapper wrapper = new TraasWrapper();


        List<LaneDTO> lanes;
        List<TrafficLightDTO> trafficLights;
        List<VehicleDTO> vehicles;

        try {
            // Load the simulation
            wrapper.loadSimulation(sumoConfig, "8813");
            // Do a time-step to ensure simulation objects are loaded
            wrapper.doTimeStep();



        } catch (Exception e) {
            logger.severe("Error starting SUMO. Check for invalid parameters!");
            return;
        }

        try {
            // Get lanes and traffic lights
            lanes = wrapper.getLaneList();
            trafficLights = wrapper.getTrafficLightList();

            // Print simulation objects
            System.out.println("There are " + lanes.size() + " lanes.");
            System.out.println("There are " + trafficLights.size() + " traffic lights.");

            // Print all vehicles and their position 5x
            for (int i = 0; i < 5; i++) {
                // Get vehicles via polling
                // Will be changed to variable subscriptions in future for better performance
                vehicles = wrapper.getVehicleList();

                System.out.println("\n" + i + ". Iteration:\n");
                System.out.println("Vehicles: ");

                vehicles.forEach(vehicle -> {
                    System.out.println("VehicleID: " + vehicle.getId() + ", X: " + vehicle.getX()+ ", Y: " + vehicle.getY());
                });
                // Do a time-step
                wrapper.doTimeStep();
            }

        }
        catch (Exception e) {
            logger.severe("Error during simulation step. " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}