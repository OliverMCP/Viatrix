package de.fhfrankfurt.viatrix.core.api;

import de.fhfrankfurt.viatrix.core.models.JunctionDTO;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.StressTest;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleStats;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleType;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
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
    /*
    TODO:
    - Add variable subscriptions (Observer)
    - Add methods for getting simulation analytics
    - Maybe split the wrapper later to keep it clean (VehicleWrapper, AnalyticsWrapper,...)
     */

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
     * Sets the config file before loading a simulation
     *
     * @param sumoConfigFile the SUMO-Config File (*.sumocfg)
     */
    public void setConfigFile(File sumoConfigFile) {
        this.sumoConfigFile = sumoConfigFile;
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
        this.sumoConfigFile = sumoConfigFile;
        this.port = port;
        String command = "sumo";
        this.connection = new SumoTraciConnection(command, sumoConfigFile.getAbsolutePath());
        this.connection.addOption("step-length", stepLength + "");
        // TODO: Deadline should be configurable
        //connection.addOption("end", "100000");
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
     *
     */
    public void closeCurrentSimulation() {
        if (!connection.isClosed()) {
            logger.info("Aborting current simulation");
            connection.close();
        }
    }

    /**
     * Method for loading a SUMO route-file (.rou.xml) into our simulation
     *
     * @param routeFile the absolute path of the route file.
     */
    public void addRouteFile(String routeFile) {
        // calling this method that checks if connection to Sumo is valid , sonst error message
        handleInvalidConnection();
        // logging the message
        logger.info("Adding route file: " + routeFile);

        //checking if the file exists if it doesnt an error is displayed
        if (!new File(routeFile).exists()) {
            System.out.println("Error: Route file not found -> " + routeFile);
            return;
        }

        //sending a commnad to Sumo to load the file into the simulation
        connection.addOption("--route-files", routeFile);
        //logging another message
        logger.info("Successfully added route file: " + routeFile);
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
    public double getTimeInSeconds() throws Exception{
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

        // Dont forget to update the stats
        updateVehicleStats(vehicles);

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
        //Constants.DEPARTFLAG
        //connection.do_job_set(Vehicle.add(id, type.getId(), vehicle.getRouteId(), Integer.parseInt(vehicle.getDepart()), 0, 0, (byte) 0));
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
        //connection.do_job_set(Vehicle.addFull(id, vehicle.getRouteId(), type.getId(), "now", "0", "0", "max", "current", "max",)
    }

    /**
     * Removes a vehicle from the current simulation.
     * @param vehicle the vehicle to be removed
     * @throws Exception if the connection to SUMO or the vehicle doesn't exist.
     */
    public void removeVehicle(VehicleDTO vehicle) throws Exception {
        logger.log(Level.INFO, "Removing vehicle: " + vehicle.getId());
        String id = vehicle.getId();
        byte reason = Constants.REMOVE_TELEPORT;
        connection.do_job_set(Vehicle.remove(id, reason));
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

        Boolean arrived = getArrivedList().contains(id);

        // Get the VehicleType params first and create a VehicleType
        VehicleType type = new VehicleType()
                .setId((String) connection.do_job_get(Vehicle.getTypeID(id)))
                .setVClass((String) connection.do_job_get(Vehicle.getVehicleClass(id)))
                //.setColor((SumoColor) connection.do_job_get(Vehicle.getColor(id)))
                .setLength((double) connection.do_job_get(Vehicle.getLength(id)))
                .setMinGap((double) connection.do_job_get(Vehicle.getMinGap(id)))
                .setMaxSpeed((double) connection.do_job_get(Vehicle.getMaxSpeed(id)))
                .setAccel((double) connection.do_job_get(Vehicle.getAccel(id)))
                .setDecel((double) connection.do_job_get(Vehicle.getDecel(id)))
                .setSigma((double) connection.do_job_get(Vehicle.getImperfection(id)))
                .setTau((double) connection.do_job_get(Vehicle.getTau(id)));

        VehicleDTO vehicle = new VehicleDTO(id)
                .setVehicleType(type)
                .setRouteId((String) connection.do_job_get(Vehicle.getRouteID(id)))
                .setDepart((String) connection.do_job_get(Vehicle.getParameter(id, "depart")))
                .setSpeed((double) connection.do_job_get(Vehicle.getSpeed(id)))
                .setPosition((SumoPosition2D) connection.do_job_get(Vehicle.getPosition(id)))
                .setLaneId((String) connection.do_job_get(Vehicle.getLaneID(id)))
                .setLanePos((double) connection.do_job_get(Vehicle.getLanePosition(id)))
                .setAngle((double) connection.do_job_get(Vehicle.getAngle(id)));


        logger.fine("Successfully retrieved vehicle: " + vehicle.toString());

        return vehicle;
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
     * This method changes the route of a vehicle during the simulation.
     *
     * @param vehicleId the ID of the vehicle.
     * @param edgeIds   a List of edge IDs representing the new route.
     * @throws Exception if there is no connection to SUMO or if there was an invalid parameter
     */
    public void changeVehicleRoute(String vehicleId, List<String> edgeIds) throws Exception {
        handleInvalidConnection();
        logger.info("Changing route of vehicle with ID: " + vehicleId + " to edges: " + edgeIds);
        SumoStringList sumoEdgeIds = new SumoStringList(edgeIds);
        connection.do_job_set(Vehicle.setRoute(vehicleId, sumoEdgeIds));
        logger.info("Route of vehicle with ID: " + vehicleId + " changed successfully.");

    }

    public SumoStringList getArrivedList() throws Exception {
        logger.fine("Getting arrived vehicle ids,");
        return (SumoStringList) connection.do_job_get(Simulation.getArrivedIDList());
    }

    public Boolean simulationContainsVehicle(String id) throws Exception {
        SumoStringList vehiclesIds = (SumoStringList) connection.do_job_get(Vehicle.getIDList());
        return vehiclesIds.contains(id);
    }

    public void updateVehicleStats(List<VehicleDTO> vehicles) throws Exception {
        for (VehicleDTO vehicle : vehicles) {
            // Skip removed vehicles
            if (!simulationContainsVehicle(vehicle.getId())) continue;
            // Make sure VehicleStats is not null
            if (vehicle.getStats() == null) vehicle.setStats(new VehicleStats());

            String id = vehicle.getId();
            VehicleStats stats = vehicle.getStats();

            vehicle.setSpeed((double) connection.do_job_get(Vehicle.getSpeed(id)));
            stats.setDistance((double) connection.do_job_get(Vehicle.getDistance(id)));
            stats.setFuelConsumption((double) connection.do_job_get(Vehicle.getFuelConsumption(id)));
            stats.setElectricityConsumption((double) connection.do_job_get(Vehicle.getElectricityConsumption((id))));
            stats.setCO2((double) connection.do_job_get(Vehicle.getCOEmission(id)));
            stats.setCO((double) connection.do_job_get(Vehicle.getCO2Emission(id)));
            stats.setHC((double) connection.do_job_get(Vehicle.getHCEmission(id)));
            stats.setNOx((double) connection.do_job_get(Vehicle.getNOxEmission(id)));
            stats.setPMx((double) connection.do_job_get(Vehicle.getPMxEmission(id)));
            stats.setNoise((double) connection.do_job_get(Vehicle.getNoiseEmission(id)));

            ///*
            // For Testing
            String statsInfo2 = String.format(
                    "FuelConsumption: %.2f, ElectricityConsumption: %.2f",
                    stats.getFuelConsumption(), stats.getElectricityConsumption());
            String statsInfo3 = String.format(
                    "CO2: %.2f, CO: %.2f, HC: %.2f, NOx: %.2f, PMx: %.2f, Noise: %.2f",
                    stats.getCO2(), stats.getCO(), stats.getHC(), stats.getNOx(), stats.getPMx(), stats.getNoise());

            //Runtime.getRuntime().exec("cls");

//            System.out.println("Stats for " + id + ": ");
//            System.out.println(statsInfo1);
//            System.out.println(statsInfo2);
//            System.out.println(statsInfo3);
//            System.out.flush();
//            System.out.print("\033[H\033[2J");
//            System.out.flush();

            //*/

        }


    }

    private void initRouteCache() throws Exception {
        if (cacheInitialized) return;

        List<String> laneIds = (SumoStringList) connection.do_job_get(Lane.getIDList());

        for (String laneID : laneIds) {
            String edgeID = (String) connection.do_job_get(Lane.getEdgeID(laneID));
            if (edgeID.startsWith(":")) continue;

            SumoStringList allowed = (SumoStringList) connection.do_job_get(Lane.getAllowed(laneID));
            SumoStringList disallowed = (SumoStringList) connection.do_job_get(Lane.getDisallowed(laneID));
            // Alle bekannten vClasses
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


    /**
     * This method creates and assigns a random route to a vehicle.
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
            String end   = edges.get(r.nextInt(edges.size()));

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
     * This method injects a stress test into a running simulation.
     *
     * @param test the StressTest object containing the parameters.
     * @throws Exception if there is no connection to SUMO or if there was an invalid parameter
     */
    public void injectStressTest(StressTest test) throws Exception {
        handleInvalidConnection();
        logger.info("Setting new random routes for vehicles.");

        Random random = new Random();
        List<String> edges = (SumoStringList) connection.do_job_get(Edge.getIDList());

        VehicleDTO templateVehicle = test.getVehicleTemplate();

        for (int i = 0; i < test.getNumberOfVehicles(); i++) {

            String vehicleId = templateVehicle.getId() + "_" + i;
            VehicleDTO vehicle = new VehicleDTO(vehicleId)
                    .setVehicleType(templateVehicle.getVehicleType())
                    .setDepart(String.valueOf(Integer.parseInt(test.getDepart()) + i))
                    .setRouteId(""); // Will be set later

            injectVehicle(vehicle);

            switch (test.getRouteMode()) {
                case RANDOM_NEW -> {
                    // Clear existing route
                    connection.do_job_set(Vehicle.setRouteID(vehicleId, ""));
                    // Create a new random route
                    String randomEdge = edges.get(random.nextInt(edges.size()));
                    connection.do_job_set(Vehicle.changeTarget(vehicleId, randomEdge));
                }
                case RANDOM_EXISTING -> {
                    // Get a random existing route
                    List<String> routeIds = getRouteIds();
                    if (routeIds.isEmpty()) {
                        logger.warning("No existing routes found for RANDOM_EXISTING mode. Skipping vehicle: " + vehicleId);
                        continue;
                    }
                    String randomRouteId = routeIds.get(random.nextInt(routeIds.size()));
                    connection.do_job_set(Vehicle.setRouteID(vehicleId, randomRouteId));
                }
            }
        }

        logger.info("New random routes set for all vehicles successfully.");
    }

    /**
     * This method gets the positions of multiple vehicles in a single request.
     *
     * @param vehicleIds a List of vehicle IDs.
     * @return a Map of vehicle IDs to their positions as SumoPosition2D.
     */
    public Map<String, SumoPosition2D> getVehiclePositions(List<String> vehicleIds) {
        handleInvalidConnection();
        logger.fine("Getting positions for " + vehicleIds.size() + " vehicles.");

        Map<String, SumoPosition2D> positions = new HashMap<>();
        try {
            for (String vehicleId : vehicleIds) {
                SumoPosition2D position = (SumoPosition2D) connection.do_job_get(Vehicle.getPosition(vehicleId));
                positions.put(vehicleId, position);
            }
        }
        catch (Exception ex) {
            logger.log(Level.WARNING, "Could not retrieve vehicle positions.", ex);
        }

        logger.fine("Successfully retrieved vehicle positions.");
        return positions;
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

                // If the vehicle is not in the simulation skip polling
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
                    //.setColor((SumoColor) connection.do_job_get(Vehicletype.getColor(typeId)))
                    .setLength((double) connection.do_job_get(Vehicletype.getLength(typeId)))
                    .setMinGap((double) connection.do_job_get(Vehicletype.getMinGap(typeId)))
                    .setMaxSpeed((double) connection.do_job_get(Vehicletype.getMaxSpeed(typeId)))
                    .setAccel((double) connection.do_job_get(Vehicletype.getAccel(typeId)))
                    .setDecel((double) connection.do_job_get(Vehicletype.getDecel(typeId)))
                    .setSigma((double) connection.do_job_get(Vehicletype.getImperfection(typeId)))
                    .setTau((double) connection.do_job_get(Vehicletype.getTau(typeId)))
                    .setSpeedFactor((double) connection.do_job_get(Vehicletype.getSpeedFactor(typeId)));
        }
        catch (Exception ex) {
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

        // Get all traffic light IDs from SUMO
        List<String> tlIds = (SumoStringList) connection.do_job_get(Trafficlight.getIDList());

        for (String id : tlIds) {

            // Each traffic light is located at a junction
            JunctionDTO junction = getJunction(id);

            SumoTLSController controller = (SumoTLSController) connection.do_job_get(Trafficlight.getCompleteRedYellowGreenDefinition(id));

            String activeProgramId = (String) connection.do_job_get(Trafficlight.getProgram(id));

            // Get the active traffic light program (phases, logic, etc.)
            SumoTLSProgram program = controller.get(activeProgramId);

            // Lanes that are controlled by this traffic light
            List<String> controlledLanes =
                    (SumoStringList) connection.do_job_get(Trafficlight.getControlledLanes(id));

            Set<String> uniqueLanes = new LinkedHashSet<>(controlledLanes);
            List<SumoPosition2D> lanePositions = new ArrayList<>();
            for (String laneID : uniqueLanes) {

                // Get the geometric shape of the lane
                SumoGeometry lanePoints = (SumoGeometry) connection.do_job_get(Lane.getShape(laneID));

                // The traffic light affects vehicles at the END of the lane
                SumoPosition2D laneEndPosition = lanePoints.coords.getLast();
                lanePositions.add(laneEndPosition);
                System.out.println(laneEndPosition);
            }
            TrafficLightDTO dto = new TrafficLightDTO(junction, program, lanePositions);
            System.out.println(dto.getJunction().getId());
            System.out.println(dto.getCurrentPhase());
            trafficLights.add(dto);
        }

        return trafficLights;
    }

    // TODO: FINISH
    public void pollTLSProgram(List<TrafficLightDTO> trafficLight) throws Exception {
        logger.fine("Polling TLS Programs...");
        for (TrafficLightDTO dto : trafficLight) {
            String id = dto.getJunction().getId();

            SumoTLSController controller = (SumoTLSController) connection.do_job_get(Trafficlight.getCompleteRedYellowGreenDefinition(id));
            String activeProgramId = (String) connection.do_job_get(Trafficlight.getProgram(id));

            // Get the active traffic light program (phases, logic, etc.)
            SumoTLSProgram program = controller.get(activeProgramId);
            dto.getProgram().currentPhaseIndex = program.currentPhaseIndex;
        }
    }

    public List<String> getTrafficLightIds() throws Exception {
        List<String> tlIds = (SumoStringList) connection.do_job_get(Trafficlight.getIDList());
        return tlIds;
    }


    public List<JunctionDTO> getJunctionList() throws Exception {
        // Get all junctionIDs
        SumoStringList junctionIds = (SumoStringList) connection.do_job_get(Junction.getIDList());
        List<JunctionDTO> junctionDTOS = new ArrayList<>();

        // Create a new Object
        for (String id: junctionIds) {
            // Get position and shape
            junctionDTOS.add(getJunction(id));
//            System.out.println("Junction: " + id);
        }

        return junctionDTOS;
    }

    public JunctionDTO getJunction(String id) throws Exception {
        SumoPosition2D position = (SumoPosition2D) connection.do_job_get(Junction.getPosition(id));
        SumoGeometry shape = (SumoGeometry) connection.do_job_get(Junction.getShape(id));
        return new JunctionDTO(id, position, shape);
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
//            connection.do_job_set(Trafficlight.setProgram(trafficLight.getJunction().getId(), trafficLight.getProgram().subID));
            connection.do_job_set(Trafficlight.setCompleteRedYellowGreenDefinition(
                    trafficLight.getJunction().getId(), trafficLight.getProgram()));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating TrafficLight's. Make sure SUMO is running.", e);
        }
    }

    /**
     * This method skips the current phase of a traffic light in SUMO.
     *
     * @param trafficlight the traffic light on which to request a phase skip.
     */
    public void skipTLSPhase(TrafficLightDTO trafficlight) {
        String id = trafficlight.getJunction().getId();
        logger.info("Skipping TLS-Phase for TrafficLight: " + id);
        handleInvalidConnection();
        try {
            int currentPhase = (int) connection.do_job_get(Trafficlight.getPhase(id));
            int allPhases = trafficlight.getProgram().phases.size();
            int nextPhase = (currentPhase + 1) % allPhases;
            connection.do_job_set(Trafficlight.setPhase(id, nextPhase));

        } catch (Exception e) {

            logger.log(Level.SEVERE, "Unable to skip TLS-Phase. Make sure SUMO is running.", e);
        }
    }

    /**
     * Method for setting the traffic light phase : 0-1-2-3 to the corresponding tls using its id.
     * Sumo translates the phase number - into the correct light. traffic light id + phase
     *
     * @param tlsId the ID of the traffic light
     * @param phase the TLS phase to switch to
     * @throws Exception if the connection to SUMO doesn't exist.
     */
    public void setTLSPhase(String tlsId, int phase) throws Exception {
        // checking connection to sumo
        handleInvalidConnection();
        // logging a message
        logger.info("Setting TLS " + tlsId + " to phase " + phase);
        //telling sumo which traffic light will get which phase
        connection.do_job_set(Trafficlight.setPhase(tlsId,(byte) phase)); //byte cause i got an error displayed ? has something to do with API
        //logging a message
        logger.info("Traffic light phase set successfully.");
    }

    /**
     * Setting which program the tls should follow.
     * The program is a pattern of phases the tls follows.
     * Example: Main Program
     * phase 0 : west and north set to red, east and south green
     * phase 1 : west and north set to yellow, east and south red
     *
     * @param tlsId the ID of the traffic light
     * @param programid the ID of the program
     * @throws Exception if the connection to SUMO doesn't exist
     */
    public void setTLSProgram(String tlsId, String programid) throws Exception {
        handleInvalidConnection();
        logger.info("Setting TLS " + tlsId + " to program " + programid);

        connection.do_job_set(Trafficlight.setProgram(tlsId, programid));

        logger.info("Traffic light program set successfully.");
    }

    /// debugTrafficLights() Zum Testen eingefügt
    public void debugTrafficLights() throws Exception {
        List<String> ids = (SumoStringList) connection.do_job_get(
                Trafficlight.getIDList()
        );

        System.out.println(">>> SUMO TrafficLight IDs = " + ids);
    }/// Zum Testen eingefügt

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
            throw new IllegalStateException("TraCI connection is not initialized! Call loadSimulation() first.");
        }
        if (connection.isClosed()) {
            logger.log(Level.SEVERE, "The TraCI connection is already closed. Initialize a TraCI connection first.");
            throw new IllegalStateException("The TraCI connection has been closed. Please call loadSimulation() first.");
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
