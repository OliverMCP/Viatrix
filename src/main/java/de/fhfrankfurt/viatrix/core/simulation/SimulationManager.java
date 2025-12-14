package de.fhfrankfurt.viatrix.core.simulation;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.gui.view.MapView2D;
import de.fhfrankfurt.viatrix.utils.FileController;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages the simulation lifecycle, including loading, running, and stopping the simulation.
 *
 * <p>This singleton class provides methods to control the simulation state and interact
 * with the SUMO traffic simulation via the `TraasWrapper`.</p>
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Loading the simulation configuration file.</li>
 *   <li>Starting and stopping the simulation thread.</li>
 *   <li>Providing access to the simulation state and controller.</li>
 * </ul>
 *
 * <p>Usage:</p>
 * <pre>
 * SimulationManager manager = SimulationManager.getInstance();
 * manager.loadSimulation();
 * manager.runSimulationThread();
 * </pre>
 *
 * <p>Note: Ensure that SUMO is installed and properly configured before using this class.</p>
 *
 * @author Oliver
 */
public class SimulationManager {
    /** Logger instance for logging simulation-related messages. */
    private final Logger logger = Logger.getLogger(SimulationManager.class.getName());

    /** Thread responsible for running the simulation. */
    private Thread simulationThread;

    /** Singleton instance of the `SimulationManager`. */
    private static final SimulationManager INSTANCE = new SimulationManager();

    /** Holds the current state of the simulation. */
    private final SimulationState simulationState;

    /** Wrapper for interacting with the SUMO simulation. */
    private final TraasWrapper wrapper;

    /** Playback speed of the simulation. */
    private double playbackSpeed = 1.0;

    /** Indicates whether the simulation is paused. */
    // TODO: Implement pause/play/reload functionality
    private Boolean paused = false;

    private final MapView2D mapView;

    /**
     * Private constructor to enforce the singleton pattern.
     */
    private SimulationManager() {
        wrapper = new TraasWrapper();
        simulationState = new SimulationState();
        mapView = new MapView2D(simulationState);
        logger.fine("SimulationManager initialized.");
    }

    /**
     * Retrieves the `MapView2D` instance for visualizing the simulation.
     *
     * @return The `MapView2D` instance.
     */
    public MapView2D getMapView() {
        return mapView;
    }

    /**
     * Loads the simulation configuration file and initializes the SUMO simulation.
     *
     * <p>This method uses the `FileController` to open a SUMO configuration file
     * and passes it to the `TraasWrapper` for loading the simulation.</p>
     *
     * <p>Logs an error if the simulation cannot be started due to missing or corrupted files,
     * or if SUMO is not installed.</p>
     */
    public void loadSimulation() {
        File configFile = FileController.openSumoConfigFile();
        try {
            wrapper.loadSimulation(configFile);
        }
        catch (Exception ex) {
            Logger.getLogger(TraasWrapper.class.getName()).log(Level.SEVERE, "Couldn't start the simulation. Make sure SUMO is installed and the config file exists and is not corrupted!", ex);
        }
    }

    /**
     * Loads the simulation from the specified configuration file.
     *
     * <p>This method takes a file path as input and uses the `TraasWrapper` to load
     * the SUMO simulation from that file.</p>
     *
     * <p>Logs an error if the simulation cannot be started due to missing or corrupted files,
     * or if SUMO is not installed.</p>
     *
     * @param file The path to the SUMO configuration file.
     */
    public void loadSimulation(String file) {
        try {
            wrapper.loadSimulation(file, "8813");
        }
        catch (Exception ex) {
            Logger.getLogger(TraasWrapper.class.getName()).log(Level.SEVERE, "Couldn't start the simulation. Make sure SUMO is installed and the config file exists and is not corrupted!", ex);
        }
    }

    /**
     * Returns the singleton instance of the `SimulationManager`.
     *
     * @return The singleton instance.
     */
    public static SimulationManager getInstance() {
        return INSTANCE;
    }

    /**
     * Retrieves the current simulation state.
     *
     * @return The `SimulationState` object representing the current state.
     */
    public SimulationState getSimulationState() {
        return simulationState;
    }

    /**
     * Retrieves the `TraasWrapper` used to interact with the SUMO simulation.
     *
     * @return The `TraasWrapper` instance.
     */
    public TraasWrapper getTraasWrapper() {
        return wrapper;
    }

    /**
     * Gets the current playback speed of the simulation.
     *
     * @return The playback speed.
     */
    public double getPlaybackSpeed() {
        return playbackSpeed;
    }

    /**
     * Sets the playback speed of the simulation.
     *
     * @param playbackSpeed The desired playback speed.
     */
    public void setPlaybackSpeed(double playbackSpeed) {
        this.playbackSpeed = playbackSpeed;
    }

    /**
     * Starts the simulation thread and updates the simulation state.
     *
     * <p>This method initializes the simulation thread, which performs a time step
     * in the SUMO simulation and updates the vehicle list in the simulation state.</p>
     *
     * <p>The thread is set as a daemon thread and started immediately.</p>
     */
    public void runSimulationThread() {
        // Initialize lanes in simulation state first
        //simulationState.setLanes(simulationState.getLanes());


        try {
            simulationState.setLanes(wrapper.getLaneList());
        }
        catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage());
        }

        // Start the simulation thread
        simulationThread = new Thread(() -> {
            logger.log(Level.INFO, "Simulation thread started.");
            double stepLength = wrapper.getStepLength(); // step length in seconds
            // Run as long as the thread is not interrupted
            while(!Thread.currentThread().isInterrupted()) {
                double stepLengthMs = stepLength / playbackSpeed * 1000; // step length in milliseconds adjusted for playback speed
                // Measure the time taken for each step
                long startTime = System.currentTimeMillis();
                // Update interval in milliseconds

                try {
                    wrapper.doTimeStep();
                    // Update the simulation state with the latest vehicle data
                    if (simulationState.getVehicles().isEmpty()) {
                        simulationState.setVehicles(wrapper.getVehicleList());
                    }

                    TraasWrapper wrapper = SimulationManager.getInstance().getTraasWrapper();
                    simulationState.setVehicles(wrapper.pollDynamicVehicleData(simulationState.getVehicles()));

                    // Update the map view on the JavaFX Application Thread
                    javafx.application.Platform.runLater(mapView::buildView);
                }
                catch (Exception e) {
                    logger.log(Level.SEVERE, e.getMessage());
                }

                // Calculate the time taken for fetching and updating
                long deltaTime = System.currentTimeMillis() - startTime;
                // Calculate sleep time to match playback speed
                long sleepTime = (long) stepLengthMs - deltaTime;

                // Optional: Log the duration of each time step for performance monitoring
                // logger.info("Simulation step took " + deltaTime + " ms, sleeping for " + sleepTime + " ms to match playback speed.");
                // logger.info("SUMO step length: " + wrapper.getStepLength() + " s, playback speed: " + playbackSpeed + "x");

                if (sleepTime > 0) {
                    try {
                        // Sleep to control the simulation speed
                        Thread.sleep(sleepTime);
                    } catch (InterruptedException e) {
                        // Restore the interrupted status
                        Thread.currentThread().interrupt();
                        break; // Exit the loop if interrupted
                    }
                }
            }
        });
        simulationThread.start();
    }

    /**
     * Interrupts the simulation thread if it is running.
     *
     * <p>This method interrupts the simulation thread to stop its execution.</p>
     */
    public void stopSimulationThread() {
        if (simulationThread == null || simulationThread.isInterrupted()) {
            return;
        }
        simulationThread.interrupt();
        logger.info("Simulation thread stopped.");
    }
}
