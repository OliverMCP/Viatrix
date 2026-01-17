package de.fhfrankfurt.viatrix.core.api;

import de.fhfrankfurt.viatrix.core.api.exception.SumoConnectionException;
import de.fhfrankfurt.viatrix.core.models.JunctionDTO;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleType;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.utils.AdapterUtils;
import de.tudresden.sumo.cmd.*;
import de.tudresden.sumo.config.Constants;
import de.tudresden.sumo.objects.*;
import it.polito.appeal.traci.SumoTraciConnection;

import java.io.File;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This class is Wrapper around the TraCI/SumoTraciConnection to:
 * <ol>
 *     <li>Establish a connection to SUMO and load a simulation.</li>
 *     <li>Communicate with SUMO. (e.g., get Vehicle-, Lane- and TrafficLight-data)</li>
 *     <li>Control the simulation. (e.g., doTimeStep() or injectVehicle())</li>
 *     <li>Act as an adapter to convert the simulation data into models/objects</li>
 * </ol>
 * <p>This class encapsulates all the work using {@link SumoTraciConnection} and provides
 * high level methods that can be used from everywhere.</p>
 * <p>In our application the TraasWrapper is stored in the {@link SimulationManager}-Singleton
 * which will also control the wrapper and call the most methods of this class.</p>
 *
 * @author Oliver
 */
public class TraasWrapper {

    //region --- FIELDS ---
    private final Logger logger = Logger.getLogger(TraasWrapper.class.getName());

    // SUMO and TraCI-parameters to start a simulation
    private SumoTraciConnection connection;
    private File sumoConfigFile;
    private String port = "8813";
    private double stepLength = 0.2; // Default step-length of 1/30 seconds

    // Cache routable edges for random route generation
    private Map<String, List<String>> routableEdgesByVClass = new HashMap<>();
    private boolean cacheInitialized = false;

    //endregion

    //region --- CONSTRUCTOR & SETUP ---

    /**
     * If the empty constructor is called. This Wrapper will use the default values for the port and step-length.
     * The constructor itself doesn't establish a connection to SUMO. The simulation can be started by calling
     * {@link #loadSimulation(File, String)} or {@link #loadSimulation(File)}.
     */
    public TraasWrapper() {

    }

    /**
     * Optional constructor for testing.
     *
     * @param connection the SumoTraciConnection
     */
    public TraasWrapper(SumoTraciConnection connection) {
        this.connection = connection;
    }

    /**
     * This method manually sets the SumoTraciConnection of the {@link TraasWrapper}
     *
     * @param connection the SumoTraciConnection
     */
    public void setConnection(SumoTraciConnection connection) {
        logger.info("Setting SumoTraciConnection of TraasWrapper");

        // SumoTraciConnection shouldn't be null
        if (connection == null) {
            logger.warning("Connection has not been updated, because it's null.");
            return;
        }
        this.connection = connection;
    }

    /**
     * Establishes a connection to SUMO.
     * This is necessary to load a simulation and get the simulation data.
     *
     * @param sumoConfigFile the path of the SUMO Config File to load.
     * @param port           the port the server will run on.
     * @throws Exception if the port is invalid or a connection couldn't be established.
     */
    public void loadSimulation(File sumoConfigFile, String port) throws Exception {
        logger.info("Loading Simulation: " + sumoConfigFile + ", on port: " + port + ",  step length: " + stepLength);
        resetRouteCache();
        this.sumoConfigFile = sumoConfigFile;
        this.port = port;
        String command = "sumo";
        this.connection = new SumoTraciConnection(command, sumoConfigFile.getAbsolutePath());
        this.connection.addOption("step-length", stepLength + "");
        this.connection.addOption("time-to-teleport.remove", "true");
        this.connection.runServer(Integer.parseInt(this.port));
        logger.info("Successfully connected to SUMO");
    }

    /**
     * Establishes a connection to SUMO with the default port.
     * This is necessary to load a simulation and get the simulation data.
     *
     * @param sumoConfigFile the SUMO Config File to load.
     * @throws Exception if the port is invalid or a connection couldn't be established.
     */
    public void loadSimulation(File sumoConfigFile) throws Exception {
        this.sumoConfigFile = sumoConfigFile;
        loadSimulation(sumoConfigFile, port);
    }

    /**
     * This method will reload the current or last simulation.
     *
     * @throws Exception if the SUMO server couldn't be started.
     */
    public void reloadCurrentSimulation() throws Exception {
        logger.info("Reloading current simulation");
        closeCurrentSimulation();
        loadSimulation(this.sumoConfigFile);
    }

    /**
     * This method closes the current SUMO Server.
     */
    public void closeCurrentSimulation() {
        if (!connection.isClosed()) {
            logger.info("Aborting current simulation");
            connection.close();
        }
    }

    //endregion

    //region --- SIMULATION ---

    /**
     * Get the simulation step-length.
     *
     * @return the step-length in seconds
     */
    public double getStepLength() {
        // Use try catch, because we can also get the local stepLength-value
        try {
            return (double) connection.do_job_get(Simulation.getDeltaT());

        } catch (Exception ex) {
            logger.log(Level.SEVERE, "Could not get step length from SUMO. Returning local value: " + stepLength, ex);
            return stepLength;
        }
    }

    /**
     * Set the step length of a simulation step.
     *
     * @param stepLength the step-length in seconds
     */
    public void setStepLength(double stepLength) {
        connection.addOption("step-length", stepLength + "");
        this.stepLength = getStepLength();
    }

    /**
     * This method requests SUMO to do a time step in the simulation.
     *
     * @throws Exception If there is no connection to SUMO.
     */
    public void doTimeStep() throws Exception {
        handleInvalidConnection();
        logger.fine("Doing time step"); // Use fine level to avoid cluttering the logs
        connection.do_timestep();
    }

    /**
     * This method gets the current simulation time from SUMO.
     *
     * @return the current time in seconds.
     * @throws Exception If there is no connection to SUMO.
     */
    public double getTimeInSeconds() throws Exception {
        handleInvalidConnection();
        return (double) connection.do_job_get(Simulation.getTime());
    }

    //endregion

    //region --- VEHICLES ---

    /**
     * Get a List of all Vehicle-Ids in the current simulation.
     *
     * @return a List of Strings that contains the Ids.
     * @throws Exception If there is no connection to SUMO.
     */
    public List<String> getVehicleIds() throws Exception {
        handleInvalidConnection();
        logger.fine("Getting vehicle IDs"); // Use fine level to avoid cluttering the logs

        SumoStringList vehicleIds;
        vehicleIds = (SumoStringList) connection.do_job_get(Vehicle.getIDList());

        if (vehicleIds == null) {
            logger.warning("No vehicles found in the simulation");
            return new ArrayList<>();
        }

        return vehicleIds;
    }

    /**
     * This method gets all vehicles of the current simulation.
     *
     * @return a List of the vehicle as {@link VehicleDTO}
     * @throws Exception If there is no connection to SUMO.
     */
    public List<VehicleDTO> getVehicleList() throws Exception {
        handleInvalidConnection();
        logger.fine("Getting vehicle list");
        List<VehicleDTO> vehicles = new ArrayList<>();

        List<String> vehicleIds = getVehicleIds();
        // For each id, we create a VehicleDTO to store the data
        for (String id : vehicleIds) {
            // Call the getVehicle()-method to get an
            // VehicleDTO-object of the Vehicle with the id
            VehicleDTO vehicle = getVehicle(id);
            // Add to List
            vehicles.add(vehicle);
        }

        // return List
        return vehicles;
    }

    /**
     * This method injects a vehicle into the simulation.
     *
     * @param vehicle a VehicleDTO with valid values.
     * @throws Exception if there is no connection to SUMO or if there was an invalid parameter
     */
    public void injectVehicle(VehicleDTO vehicle) throws Exception {
        handleInvalidConnection();
        String id = vehicle.getId();
        logger.log(Level.INFO, "Injecting vehicle: " + id);
        VehicleType type = vehicle.getVehicleType();

        // Vehicle Info
        connection.do_job_set(Vehicle.add(id, type.getId(), vehicle.getRouteId(),
                Integer.parseInt(vehicle.getDepart()), Constants.DEPARTFLAG_POS_FREE, 0, (byte) Constants.DEPARTFLAG_LANE_ALLOWED_FREE));
        connection.do_job_set(Vehicle.setLength(id, type.getLength()));
        connection.do_job_set(Vehicle.setMaxSpeed(id, type.getMaxSpeed()));

        // Type Info
        connection.do_job_set(Vehicle.setMinGap(id, type.getMinGap()));
        connection.do_job_set(Vehicle.setAccel(id, type.getAccel()));
        connection.do_job_set(Vehicle.setDecel(id, type.getDecel()));
        connection.do_job_set(Vehicle.setTau(id, type.getTau()));
        connection.do_job_set(Vehicle.setImperfection(id, type.getSigma()));
    }

    /**
     * This method requests a running SUMO-Simulation for a vehicle and converts it into a {@link VehicleDTO}.
     *
     * @param id the ID of the vehicle.
     * @return the data of a vehicle as VehicleDTO
     * @throws Exception if the connection to SUMO or the vehicle doesn't exist.
     */
    public VehicleDTO getVehicle(String id) throws Exception {
        handleInvalidConnection();
        logger.fine("Getting vehicle " + id);

        // Get the VehicleType params first and create a VehicleType
        VehicleType type = new VehicleType()
                .setId((String) connection.do_job_get(Vehicle.getTypeID(id)))
                .setVClass((String) connection.do_job_get(Vehicle.getVehicleClass(id)))
                .setLength((double) connection.do_job_get(Vehicle.getLength(id)))
                .setMinGap((double) connection.do_job_get(Vehicle.getMinGap(id)))
                .setMaxSpeed((double) connection.do_job_get(Vehicle.getMaxSpeed(id)))
                .setAccel((double) connection.do_job_get(Vehicle.getAccel(id)))
                .setDecel((double) connection.do_job_get(Vehicle.getDecel(id)))
                .setSigma((double) connection.do_job_get(Vehicle.getImperfection(id)))
                .setTau((double) connection.do_job_get(Vehicle.getTau(id)))
                .setSpeedFactor((double) connection.do_job_get(Vehicle.getSpeedFactor(id)));

        return new VehicleDTO(id)
                .setVehicleType(type)
                .setArrived(false)
                .setColor(AdapterUtils.convertFromSumoColor((SumoColor) connection.do_job_get(Vehicle.getColor(id))))
                .setRouteId((String) connection.do_job_get(Vehicle.getRouteID(id)))
                .setDepart((String) connection.do_job_get(Vehicle.getParameter(id, "depart")))
                .setSpeed((double) connection.do_job_get(Vehicle.getSpeed(id)))
                .setPosition((SumoPosition2D) connection.do_job_get(Vehicle.getPosition(id)))
                .setLaneId((String) connection.do_job_get(Vehicle.getLaneID(id)))
                .setLanePos((double) connection.do_job_get(Vehicle.getLanePosition(id)))
                .setAngle((double) connection.do_job_get(Vehicle.getAngle(id)));
    }

    /**
     * This method gets all route IDs of the current simulation.
     *
     * @return a List of Strings that contains the Ids.
     */
    public List<String> getRouteIds() {
        handleInvalidConnection();
        logger.info("Getting route IDs");

        try {
            SumoStringList allRoutes = (SumoStringList) connection.do_job_get(Route.getIDList());
            List<String> injectableRoutes = new ArrayList<>();

            for (String routeId : allRoutes) {
                // Check if the route is injectable
                if (routeId.startsWith("!")) continue;

                injectableRoutes.add(routeId);
            }
            return injectableRoutes;

        } catch (Exception ex) {
            logger.log(Level.WARNING, "Could not retrieve route IDs.", ex);
        }

        return new ArrayList<>();
    }

    /**
     * Initializes all available routes once and caches them to save time and improve performance by making fewer
     * calls to SUMO via Traas.
     *
     * @throws Exception if there is no connection to SUMO.
     */
    private void initRouteCache() throws Exception {
        if (cacheInitialized) return;

        List<String> laneIds = (SumoStringList) connection.do_job_get(Lane.getIDList());

        for (String laneID : laneIds) {
            String edgeID = (String) connection.do_job_get(Lane.getEdgeID(laneID));
            if (edgeID.startsWith(":")) continue;

            SumoStringList allowed = (SumoStringList) connection.do_job_get(Lane.getAllowed(laneID));
            SumoStringList disallowed = (SumoStringList) connection.do_job_get(Lane.getDisallowed(laneID));
            // All known vClasses
            for (String vClass : VehicleClass.toList()) {

                boolean allowedHere = allowed.isEmpty() || allowed.contains(vClass.toLowerCase());
                boolean disallowedHere = disallowed.contains("all") || disallowed.contains(vClass.toLowerCase());

                if (!allowedHere || disallowedHere) continue;

                routableEdgesByVClass
                        .computeIfAbsent(vClass, k -> new ArrayList<>())
                        .add(edgeID);
            }
        }

        cacheInitialized = true;
    }

    public void resetRouteCache() {
        routableEdgesByVClass.clear();
        cacheInitialized = false;
    }

    /**
     * This method creates and assigns a random route to a vehicle.
     *
     * @param vehicle the vehicle the route should be assigned to.
     * @throws Exception if there is no connection to SUMO.
     */
    public void assignNewRandomRoute(VehicleDTO vehicle) throws Exception {
        logger.log(Level.INFO, "Creating a new random route for vehicle: " + vehicle.getId());
        initRouteCache();

        String vClass = vehicle.getVehicleType().getVClass().toLowerCase();
        List<String> edges = routableEdgesByVClass.get(vClass);

        if (edges == null || edges.isEmpty()) {
            throw new IllegalStateException("No routable edges for " + vClass);
        }

        Random r = new Random();

        for (int i = 0; i < 20; i++) {
            String start = edges.get(r.nextInt(edges.size()));
            String end = edges.get(r.nextInt(edges.size()));

            SumoStage route = (SumoStage) connection.do_job_get(
                    Simulation.findRoute(start, end,
                            vehicle.getVehicleType().getId(),
                            Double.parseDouble(vehicle.getDepart()),
                            Constants.ROUTING_MODE_DEFAULT)
            );

            if (!route.edges.isEmpty()) {
                connection.do_job_set(Route.add(vehicle.getId(), route.edges));
                return;
            }
        }

        throw new RuntimeException("Could not find valid route after retries");
    }

    /**
     * This method removes a vehicle from the simulation.
     *
     * @param vehicleId the ID of the vehicle to be removed.
     * @throws Exception If there is no connection to SUMO.
     */
    public void removeVehicle(String vehicleId) throws Exception {
        handleInvalidConnection();
        logger.info("Removing vehicle with ID: " + vehicleId);
        // Remove the vehicle from the simulation
        // Using REMOVE_TELEPORT to instantly remove the vehicle
        connection.do_job_set(Vehicle.remove(vehicleId, (byte) Constants.REMOVE_TELEPORT));
        logger.info("Vehicle with ID: " + vehicleId + " removed successfully.");
    }

    /**
     * This method polls dynamic data for a list of vehicles and updates their attributes.
     *
     * @param vehicles the list of VehicleDTO objects to be updated.
     */
    public void pollDynamicVehicleData(List<VehicleDTO> vehicles) {
        handleInvalidConnection();
        logger.fine("Polling vehicle data for " + vehicles.size() + " vehicles.");

        try {
            SumoStringList alive = (SumoStringList) connection.do_job_get(Vehicle.getIDList());

            for (VehicleDTO vehicle : vehicles) {
                String id = vehicle.getId();

                // If the vehicle is not in the simulation, skip polling
                if (!alive.contains(id)) {
                    vehicle.setArrived(true);
                    continue;
                }

                // Update vehicle data
                vehicle.setSpeed((double) connection.do_job_get(Vehicle.getSpeed(id)))
                        .setPosition((SumoPosition2D) connection.do_job_get(Vehicle.getPosition(id)))
                        .setLaneId((String) connection.do_job_get(Vehicle.getLaneID(id)))
                        .setLanePos((double) connection.do_job_get(Vehicle.getLanePosition(id)))
                        .setAngle((double) connection.do_job_get(Vehicle.getAngle(id)))
                        .setArrived(false);
            }

            logger.fine("Successfully polled vehicle data.");

        } catch (Exception ex) {
            logger.log(Level.WARNING, "Could not poll data: ", ex);
        }
    }

    /**
     * This method updates the vehicle type data in SUMO.
     *
     * @param type the VehicleType object containing the updated parameters.
     */
    public void updateVehicleType(VehicleType type) {
        handleInvalidConnection();
        logger.fine("Updating vehicle type data with ID: " + type.getId());

        String id = type.getId();
        try {
            connection.do_job_set(Vehicletype.setVehicleClass(id, type.getVClass()));
            connection.do_job_set(Vehicletype.setLength(id, type.getLength()));
            connection.do_job_set(Vehicletype.setMinGap(id, type.getMinGap()));
            connection.do_job_set(Vehicletype.setMaxSpeed(id, type.getMaxSpeed()));
            connection.do_job_set(Vehicletype.setAccel(id, type.getAccel()));
            connection.do_job_set(Vehicletype.setDecel(id, type.getDecel()));
            connection.do_job_set(Vehicletype.setImperfection(id, type.getSigma()));
            connection.do_job_set(Vehicletype.setTau(id, type.getTau()));
            connection.do_job_set(Vehicletype.setSpeedFactor(id, type.getSpeedFactor()));
        } catch (Exception ex) {
            logger.log(Level.WARNING, "Could not update data for vehicle type with ID: " + id, ex);
        }

        logger.fine("Successfully updated vehicle type with ID: " + type.getId());
    }

    /**
     * This method gets all vehicle type IDs of the current simulation.
     *
     * @return a List of Strings that contains the Ids.
     */
    public List<String> getVehicleTypeIds() {
        handleInvalidConnection();
        logger.info("Getting vehicle type IDs");

        try {
            List<String> typeIDs = (SumoStringList) connection.do_job_get(Vehicletype.getIDList());
            return typeIDs.stream().filter(id -> !id.contains("@")).toList();

        } catch (Exception ex) {
            logger.log(Level.WARNING, "Could not retrieve vehicle type IDs.", ex);
        }
        return null;
    }


    /**
     * This method requests SUMO to get a vehicle type and converts it into a {@link VehicleType}.
     *
     * @param typeId the ID of the vehicle type.
     * @return the data of a vehicle type as VehicleType
     */
    public VehicleType getVehicleType(String typeId) {
        VehicleType type = new VehicleType();

        try {
            type.setId(typeId)
                    .setVClass((String) connection.do_job_get(Vehicletype.getVehicleClass(typeId)))
                    .setLength((double) connection.do_job_get(Vehicletype.getLength(typeId)))
                    .setMinGap((double) connection.do_job_get(Vehicletype.getMinGap(typeId)))
                    .setMaxSpeed((double) connection.do_job_get(Vehicletype.getMaxSpeed(typeId)))
                    .setAccel((double) connection.do_job_get(Vehicletype.getAccel(typeId)))
                    .setDecel((double) connection.do_job_get(Vehicletype.getDecel(typeId)))
                    .setSigma((double) connection.do_job_get(Vehicletype.getImperfection(typeId)))
                    .setTau((double) connection.do_job_get(Vehicletype.getTau(typeId)))
                    .setSpeedFactor((double) connection.do_job_get(Vehicletype.getSpeedFactor(typeId)));
        } catch (Exception ex) {
            logger.log(Level.WARNING, "Could not retrieve vehicle type with ID: " + typeId, ex);
        }

        return type;
    }

    //endregion

    //region --- TRAFFIC LIGHTS & LANES ---

    /**
     * This method gets all traffic lights of the current simulation.
     *
     * @return a list of traffic lights as {@link TrafficLightDTO}
     * @throws Exception if there is no connection to SUMO
     */
    public List<TrafficLightDTO> getTrafficLightList() throws Exception {
        handleInvalidConnection();
        logger.info("Getting Traffic Light List");

        List<TrafficLightDTO> trafficLights = new ArrayList<>();

        // Alle Traffic Light IDs abfragen
        List<String> tlIds = (SumoStringList) connection.do_job_get(Trafficlight.getIDList());

        for (String rawId : tlIds) {
            String id = rawId;

            // Prüfen, ob die ID existiert, sonst GS_ voranstellen
            try {
                connection.do_job_get(Trafficlight.getProgram(id));
            } catch (Exception e) {
                id = "GS_" + rawId;
            }

            // Junction
            SumoStringList junctionIds = (SumoStringList) connection.do_job_get(Trafficlight.getControlledJunctions(id));
            String junctionId = junctionIds.getFirst();
            JunctionDTO junction = getJunction(junctionId);

            // Program
            SumoTLSController controller = (SumoTLSController) connection.do_job_get(Trafficlight.getCompleteRedYellowGreenDefinition(id));
            String activeProgramId = (String) connection.do_job_get(Trafficlight.getProgram(id));
            SumoTLSProgram program = controller.get(activeProgramId);
            if (program == null || program.phases.isEmpty()) continue;

            // Lanes
            List<String> controlledLanes = (SumoStringList) connection.do_job_get(Trafficlight.getControlledLanes(id));
            Set<String> uniqueLanes = new LinkedHashSet<>(controlledLanes);
            List<SumoPosition2D> lanePositions = new ArrayList<>();
            for (String laneID : uniqueLanes) {
                SumoGeometry lanePoints = (SumoGeometry) connection.do_job_get(Lane.getShape(laneID));
                lanePositions.add(lanePoints.coords.getLast());
            }

            // DTO mit der **korrekten ID** erstellen
            TrafficLightDTO dto = new TrafficLightDTO(junction, program, lanePositions);
            dto.getJunction().setId(id);
            trafficLights.add(dto);
        }

        return trafficLights;
    }

    /**
     * Retrieves the TLSProgram of a List of TrafficLightDTOs.
     *
     * @param trafficLights the list of TrafficLightDTOs.
     * @throws Exception if there is no connection to SUMO.
     */
    public void pollTLSProgram(List<TrafficLightDTO> trafficLights) throws Exception {
        handleInvalidConnection();
        logger.fine("Polling TLS Programs...");

        for (TrafficLightDTO dto : trafficLights) {
            String id = dto.getJunction().getId(); // jetzt die korrekte ID
            SumoTLSController controller = (SumoTLSController) connection.do_job_get(Trafficlight.getCompleteRedYellowGreenDefinition(id));
            String activeProgramId = (String) connection.do_job_get(Trafficlight.getProgram(id));
            SumoTLSProgram program = controller.get(activeProgramId);

            dto.getProgram().currentPhaseIndex = program.currentPhaseIndex;
        }
    }

    /**
     * This method updates the properties of a traffic light in SUMO.
     *
     * @param trafficLight the new traffic light to be updated in SUMO.
     */
    public void updateTrafficLight(TrafficLightDTO trafficLight) {
        handleInvalidConnection();
        logger.info("Updating TrafficLight Changes in SUMO.");
        try {
            // 1. Set the complete definition
            connection.do_job_set(
                    Trafficlight.setCompleteRedYellowGreenDefinition(
                            trafficLight.getJunction().getId(),
                            trafficLight.getProgram()
                    )
            );

            // 2. Explicitly re-select the current program to force SUMO to refresh
            connection.do_job_set(
                    Trafficlight.setProgram(
                            trafficLight.getJunction().getId(),
                            trafficLight.getProgram().subID
                    )
            );

            // 3. Optionally, refresh to phase 0
            connection.do_job_set(
                    Trafficlight.setPhase(
                            trafficLight.getJunction().getId(),
                            trafficLight.getProgram().currentPhaseIndex
                    )
            );

            logger.info("TrafficLight updated successfully in SUMO: " + trafficLight.getJunction().getId());

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating TrafficLight in SUMO. Make sure SUMO is running.", e);
        }
    }

    /**
     * This method skips the current phase of a traffic light in SUMO.
     *
     * @param trafficLight the traffic light on which to request a phase skip.
     */
    public void skipTLSPhase(TrafficLightDTO trafficLight) {
        String id = trafficLight.getJunction().getId();
        logger.info("Skipping TLS-Phase for TrafficLight: " + id);
        handleInvalidConnection();
        try {
            int currentPhase = (int) connection.do_job_get(Trafficlight.getPhase(id));
            int allPhases = trafficLight.getProgram().phases.size();
            int nextPhase = (currentPhase + 1) % allPhases;
            connection.do_job_set(Trafficlight.setPhase(id, nextPhase));

        } catch (Exception e) {

            logger.log(Level.SEVERE, "Unable to skip TLS-Phase. Make sure SUMO is running.", e);
        }
    }

    /**
     * Retrieves all JunctionDTOs of the current simulation.
     *
     * @return a List of the JunctionDTOs.
     * @throws Exception if there is no connection to SUMO.
     */
    public List<JunctionDTO> getJunctionList() throws Exception {
        // Get all junctionIDs
        SumoStringList junctionIds = (SumoStringList) connection.do_job_get(Junction.getIDList());
        List<JunctionDTO> junctionDTOS = new ArrayList<>();

        // Create a new Object
        for (String id : junctionIds) {
            // Get position and shape
            junctionDTOS.add(getJunction(id));
        }

        return junctionDTOS;
    }

    /**
     * Retrieves a JunctionDTO by its ID.
     *
     * @param id the ID of the Junction.
     * @return the corresponding JunctionDTO.
     * @throws Exception if there is no connection to SUMO.
     */
    private JunctionDTO getJunction(String id) throws Exception {
        SumoPosition2D position = (SumoPosition2D) connection.do_job_get(Junction.getPosition(id));
        SumoGeometry shape = (SumoGeometry) connection.do_job_get(Junction.getShape(id));
        return new JunctionDTO(id, position, shape);
    }

    /**
     * This method gets all lanes of the current simulation.
     *
     * @return a List of the vehicle as {@link LaneDTO}
     * @throws Exception If there is no connection to SUMO.
     */
    public List<LaneDTO> getLaneList() throws Exception {
        handleInvalidConnection();
        logger.info("Getting Lane List");
        List<String> laneIds = (SumoStringList) connection.do_job_get(Lane.getIDList());
        laneIds.removeIf(id -> id.startsWith(":")); // Remove internal lanes
        List<LaneDTO> lanes = new ArrayList<>();
        for (String id : laneIds) {
            SumoGeometry laneShape = (SumoGeometry) connection.do_job_get(Lane.getShape(id));
            LaneDTO lane = new LaneDTO(id, laneShape);
            lanes.add(lane);
        }

        return lanes;
    }
    //endregion

    //region --- UTILS ---

    /**
     * This method checks if a connection to SUMO exists.
     *
     * @throws IllegalStateException if the connection is null or closed.
     */
    public void handleInvalidConnection() {
        // Check if the connection is not null or closed.
        if (connection == null) {
            logger.log(Level.SEVERE, "TraCI Connection is null. Initialize a TraCI connection first.");
            throw new SumoConnectionException("TraCI connection is not initialized! Call loadSimulation() first.");
        }
        if (connection.isClosed()) {
            logger.log(Level.SEVERE, "The TraCI connection is already closed. Initialize a TraCI connection first.");
            throw new SumoConnectionException("The TraCI connection has been closed. Please call loadSimulation() first.");
        }
    }

    /**
     * This method checks if a simulation is currently running.
     *
     * @return true if a simulation is running, false otherwise.
     */
    public boolean isSimulationRunning() {
        return connection != null && !connection.isClosed(); // De-Morgan: (!A && !B) <==> !(A || B)
    }

    //endregion
}
