package de.fhfrankfurt.viatrix.core.simulation;

import de.fhfrankfurt.viatrix.core.api.TraasController;
import de.fhfrankfurt.viatrix.utils.FileController;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SimulationManager {
    private Thread simulationThread;
    private static final SimulationManager INSTANCE = new SimulationManager();
    private final SimulationState simulationState;
    private final TraasController traasController;

    private SimulationManager() {
        simulationState = new SimulationState();
        traasController = new TraasController();

    }

    public void loadSimulation() {
        File configFile = FileController.openSumoConfigFile();
        try {
            traasController.loadSimulation(configFile);
        }
        catch (Exception ex) {
            Logger.getLogger(TraasController.class.getName()).log(Level.SEVERE, "Couldn't start the simulation. Make sure SUMO is installed and the config file exists and is not corrupted!", ex);
        }
    }

    public static SimulationManager getInstance() {
        return INSTANCE;
    }

    public SimulationState getSimulationState() {
        return simulationState;
    }

    public TraasController getTraasController() {
        return traasController;
    }

    public void runSimulationThread() {
        simulationState.setLanes(simulationState.getLanes());
        simulationThread = new Thread(() -> {
            try {
                traasController.doTimeStep();
                simulationState.setVehicles(traasController.getVehicleList());
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        });
        simulationThread.setDaemon(true);
        simulationThread.start();
    }

    public void stopSimulationThread() {
        if (simulationThread == null || simulationThread.isInterrupted()) {
            return;
        }
        simulationThread.interrupt();
    }



}
