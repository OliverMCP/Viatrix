package de.fhfrankfurt.viatrix.core.simulation;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.gui.view.map.MapView2D;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import javafx.beans.property.*;
import javafx.scene.control.Alert;

import java.io.File;
import java.util.List;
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

    //region FIELDS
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
    private Boolean paused = true;

    /** The MapView for the Simulation. (Might be replaced with an abstract MapView to switch between 2D and 3D) **/
    private final MapView2D mapView;

    private final DoubleProperty timeProperty = new SimpleDoubleProperty();
    private final BooleanProperty resetSimulation = new SimpleBooleanProperty(false);

    //endregion

    //region CONSTRUCTOR
    /**
     * Private constructor to enforce the singleton pattern.
     */
    private SimulationManager() {
        wrapper = new TraasWrapper();
        simulationState = new SimulationState();
        mapView = new MapView2D(simulationState);
        logger.fine("SimulationManager initialized.");
    }

    //endregion

    //region SETUP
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
        File configFile = DialogUtils.openSumoConfigFile();

        if (configFile == null) {
            logger.warning("No SUMO configuration file selected.");
            DialogUtils.showAlert(Alert.AlertType.ERROR, "Error", "Could not open SUMO configuration file", "Please select a valid SUMO configuration file.");
            return;
        }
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
    public void loadSimulation(File file) {
        try {
            wrapper.loadSimulation(file, "8813");
        }
        catch (Exception ex) {
            Logger.getLogger(TraasWrapper.class.getName()).log(Level.SEVERE, "Couldn't start the simulation. Make sure SUMO is installed and the config file exists and is not corrupted!", ex);
        }
    }

    //endregion

    //region THREAD

    /**
     * Starts the simulation thread and updates the simulation state.
     *
     * <p>This method initializes the simulation thread, which performs a time step
     * in the SUMO simulation and updates the vehicle list in the simulation state.</p>
     *
     * <p>The thread is set as a daemon thread and started immediately.</p>
     */
    public void runSimulationThread() {
        // Get vehicles, lanes, traffic lights
        initSimulationState();

        // Build Map View
        mapView.updateView();

        // Start the simulation thread
        simulationThread = new Thread(() -> {
            logger.log(Level.INFO, "Simulation thread started.");
            double stepLengthMs = wrapper.getStepLength() * 1000; // step length in seconds

            // Run as long as the thread is not interrupted
            while (!Thread.currentThread().isInterrupted()) {

                if (isPaused()) continue;

                long startTime = System.currentTimeMillis();
                double finalStepLength = stepLengthMs / playbackSpeed; // step length in milliseconds adjusted for playback speed

                doTimeStep();

                // Calculate the time taken for fetching and updating
                long deltaTime = System.currentTimeMillis() - startTime;
                // Calculate sleep time to match playback speed
                long sleepTime = (long) finalStepLength - deltaTime;

                // Optional: Log the duration of each time step for performance monitoring
//                logger.info("Simulation step took " + deltaTime + " ms, sleeping for " + sleepTime + " ms to match playback speed.");
//                logger.info("SUMO step length: " + wrapper.getStepLength() + " s, playback speed: " + playbackSpeed + "x");

                if (sleepTime > 0) {
                    try {
                        // Sleep to control the simulation speed
                        //noinspection BusyWait
                        Thread.sleep(sleepTime);
                    } catch (InterruptedException e) {
                        // Restore the interrupted status
                        Thread.currentThread().interrupt();
                        break; // Exit the loop if interrupted
                    }
                }
            }
        });
        simulationThread.setPriority(Thread.MAX_PRIORITY);
        simulationThread.start();
    }

    /**
     * Do a time step in SUMO. Update the vehicle data and sstats
     */
    public void doTimeStep() {
        // Make sure a simulation is running
        if (!wrapper.isSimulationRunning()) return;

        try {
            // Poll Data
            wrapper.doTimeStep();
            wrapper.pollDynamicVehicleData(simulationState.getVehicles());
            wrapper.pollTLSProgram(simulationState.getTrafficLights());
            List<VehicleDTO> arrivedVehicles = simulationState.getVehicles().stream().filter(VehicleDTO::isArrived).toList();

//            // Remove arrived vehicles
//            for(VehicleDTO arrivedVehicle : arrivedVehicles) {
//                String id = arrivedVehicle.getId();
//                simulationState.removeVehicle(id);
//                wrapper.removeVehicle(id);
//            }

            // Update View
            javafx.application.Platform.runLater(mapView::updateView);

            // Update Time
            double time = wrapper.getTimeInSeconds();
            javafx.application.Platform.runLater(() -> timeProperty.set(time));

        }
        catch (Exception e) {
            logger.log(Level.SEVERE, "Error getting Simulation Data.", e);
        }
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

    /**
     * Reloads the current loaded simulation.
     */
    public void reloadCurrentSimulation() {
        logger.info("Reloading simulation...");
        resetSimulation.set(true);
        paused = true;
        mapView.resetMapView();
        simulationState.resetState();
        initSimulationState();

        try {
            wrapper.reloadCurrentSimulation();
            logger.info("Simulation reloaded successfully.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error reloading simulation: " + e.getMessage(), e);
            DialogUtils.showAlert(
                    Alert.AlertType.ERROR,
                    "Error reloading simulation",
                    "An error occurred while reloading the simulation.",
                    e.getMessage()
            );
        }
        simulationThread.interrupt();
        runSimulationThread();
        resetSimulation.set(false);
    }

    /**
     * Initializes the {@link SimulationState} after (re-)loading a SUMO config file.
     */
    private void initSimulationState() {
        try {
            // Do TimeStep to enforce vehicle instantiation in SUMO
            wrapper.doTimeStep();
            
            // Initialize lanes in simulation state first
            simulationState.getLanes().setAll(wrapper.getLaneList());
            simulationState.getJunctions().setAll(wrapper.getJunctionList());
            simulationState.getVehicles().setAll(wrapper.getVehicleList());
            simulationState.setTrafficLights(wrapper.getTrafficLightList());
        }
        catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage());
        }
    }

    //endregion

    //region GET-/SET-METHODS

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
     * Retrieves the `MapView2D` instance for visualizing the simulation.
     *
     * @return The `MapView2D` instance.
     */
    public MapView2D getMapView() {
        return mapView;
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
     * Toggle the pause condition to play/pause a simulation.
     *
     */
    public void switchPause() {
        paused = !paused;
    }

    /**
     * Check's if the Simulation is paused
     *
     * @return true if paused
     */
    public Boolean isPaused() {
        return paused;
    }

    /**
     * Property of the current simulation time in seconds. This property can be used/is used
     * to automatically display the time by binding the property to a label.
     *
     * @return the simulation time in seconds as Property
     */
    public ReadOnlyDoubleProperty timeProperty() {
        return timeProperty;
    }

    /**
     * Property to notify the GUI about a Simulation reset. This is needed to reset the analytics charts
     * in the {@link de.fhfrankfurt.viatrix.gui.controller.AnalyticsController}.
     *
     * @return the observable BooleanProperty to check if the Simulation was reset.
     */
    public BooleanProperty resetSimulationProperty() {
        return resetSimulation;
    }

    //endregion
}
