package de.fhfrankfurt.viatrix.core.simulation;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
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

    /**
     * Private constructor to enforce the singleton pattern.
     */
    private SimulationManager() {
        simulationState = new SimulationState();
        wrapper = new TraasWrapper();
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
    public TraasWrapper getTraasController() {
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
        simulationState.setLanes(simulationState.getLanes());
        simulationThread = new Thread(() -> {
            logger.log(Level.INFO, "Simulation thread started.");

            while(!Thread.currentThread().isInterrupted()) {
                long startTime = System.currentTimeMillis();
                double stepLengthMs = wrapper.getStepLength() * 1000 / playbackSpeed ;

                try {
                    wrapper.doTimeStep();
                    simulationState.setVehicles(wrapper.getVehicleList());
                }
                catch (Exception e) {
                    logger.log(Level.SEVERE, e.getMessage());
                }

                long deltaTime = System.currentTimeMillis() - startTime; // duration fetching the data
                long sleepTime = (long) (stepLengthMs) - deltaTime; // time to sleep to match playback speed
                // Optional: Log the duration of each time step for performance monitoring
                // logger.info("Time step duration: " + duration + " ms");
                if (sleepTime > 0) {
                    try {
                        Thread.sleep(sleepTime);
                    } catch (InterruptedException e) {
                        // Restore the interrupted status
                        Thread.currentThread().interrupt();
                        break; // Exit the loop if interrupted
                    }
                }
            }
        });
        simulationThread.setDaemon(true);
        simulationThread.start();
    }

    /**
     * Stops the simulation thread if it is running.
     *
     * <p>This method interrupts the simulation thread to stop its execution.</p>
     */
    public void stopSimulationThread() {
        if (simulationThread == null || simulationThread.isInterrupted()) {
            return;
        }
        simulationThread.interrupt();
    }
}