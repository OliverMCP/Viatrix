package de.fhfrankfurt.viatrix.core.api;

import de.fhfrankfurt.viatrix.core.models.*;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.tudresden.sumo.cmd.*;
import de.tudresden.sumo.objects.*;
import it.polito.appeal.traci.SumoTraciConnection;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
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
    private java.lang.Object Trafficlight;

    /*
    TODO:
    addRouteFile()
    setTLSPhase
    setTLSProgram
    thank you so much !
    what should i do next ?
     */


    /**
     *
     * @param routeFile : checks if the file .rou.xml exists and logs a message
     * @throws Exception
     */
    public void addRouteFile(String routeFile) throws Exception {
        if (!new File(routeFile).exists()) {
            throw new Exception("Route file not found: " + routeFile);
        }
        logger.info("Route file added: " + routeFile);
        // no Simulation.load(...)
    }



    //
    // Sumo translates the phase number - into the correct light
    // traffic light id + phase

    /**
     *
     * @param tlsid : traffic light id , every traffic light - traffic light conjunction has an ID  , one ID is not necessarily one traffic light
     * @param phase : Method for setting the traffic light phase : 0-1-2-3 to the corresponding tls using its id
     *      *              Sumo translates the phase number - into the correct light
     *      *              phase number 1 for tlsid 2: East & north set to red , west to yellow and south to green
     *
     * @throws Exception
     */
    public void setTLSPhase(String tlsid, int phase) throws Exception {
       // checking connection to sumo
        handleInvalidConnection();
        // logging a message
        logger.info("Setting TLS " + tlsid + " to phase " + phase);

        //telling sumo which traffic light will get which phase
        connection.do_job_set(Trafficlight.setPhase(tlsid,(byte) phase)); //byte cause i got an error displayed ? has something to do with API
        //logging a message
        logger.info("Traffic light phase set successfully.");
    }



    /**
     *
     * @param tlsid
     * @param programid : Setting which program the tls should follow.
     *                  the program is the pattern of phases the tls follows , for example : Main Program
     *                  phase 0 : west&north set to red , east&south green , phase 1 : west&north set to yellow , east&south red
     * @throws Exception
     */
    public void setTLSProgram(String tlsid, String programid) throws Exception {
        handleInvalidConnection();
        logger.info("Setting TLS " + tlsid + " to program " + programid);

        connection.do_job_set(Trafficlight.setProgram(tlsid, programid));
        logger.info("Traffic light program set successfully.");
    }




    private final Logger logger = Logger.getLogger(TraasWrapper.class.getName());

    private SumoTraciConnection connection;
    private File sumoConfigFile;
    private String port = "8813";
    private double stepLength;

    /**
     * If the empty constructor is called. This Wrapper will use the default values for the port and step-length.
     * The constructor itself doesn't establish a connection to SUMO. The simulation can be started by calling
     * {@link #loadSimulation(File, String)} or {@link #loadSimulation(File)}.
     */
    public TraasWrapper() {
        setStepLength(1.0 / 30.0);
    }

    public TraasWrapper(SumoTraciConnection connection) {
        this.connection = connection;
    }

    public void setConfigFile(File sumoConfigFile) {
        this.sumoConfigFile = sumoConfigFile;
    }

    public void setConnection(SumoTraciConnection connection) {
        this.connection = connection;
    }

    public double getStepLength() {
        try {
            return (double) connection.do_job_get(Simulation.getDeltaT());
        }
        catch (Exception ex) {
            logger.log(Level.SEVERE, "Could not get step length from SUMO. Returning local value: " + stepLength, ex);
            return  stepLength;
        }
    }

    public void setStepLength(double stepLength) {
        connection.addOption("step-length", stepLength + "");
        this.stepLength = getStepLength();
    }



    public void setSumoTraciConnection(SumoTraciConnection connection) {
        this.connection = connection;
    }

    /**
     * Establishes a connection to SUMO.
     * This is necessary to load a simulation and get the simulation data.
     * @param sumoConfigFile the path of the SUMO Config File to load.
     * @param port the port the server will run on.
     * @throws Exception if the port is invalid or a connection couldn't be established.
     */
    public void loadSimulation(String sumoConfigFile, String port) throws Exception {
        logger.info("Loading Simulation: " + sumoConfigFile + ", on port: " + port + ",  step length: " + stepLength);
        this.port = port;
        String command = "sumo";
        this.connection = new SumoTraciConnection(command, sumoConfigFile);
        this.connection.addOption("step-length", stepLength + "");
        this.connection.runServer(Integer.parseInt(this.port));
        logger.info("Successfully connected to SUMO");
    }

    /**
     * Establishes a connection to SUMO.
     * This is necessary to load a simulation and get the simulation data.
     * @param sumoConfigFile the SUMO Config File to load.
     * @param port the port the server will run on.
     * @throws Exception if the port is invalid or a connection couldn't be established.
     */
    public void loadSimulation(File sumoConfigFile, String port) throws Exception {
        loadSimulation(sumoConfigFile.getAbsolutePath(), port);
    }

    /**
     * Establishes a connection to SUMO with the default port.
     * This is necessary to load a simulation and get the simulation data.
     * @param sumoConfigFile the SUMO Config File to load.
     * @throws Exception if the port is invalid or a connection couldn't be established.
     */
    public void loadSimulation(File sumoConfigFile) throws Exception{
        loadSimulation(sumoConfigFile, port);
    }

    /**
     * This method will reload the current or last simulation.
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

    /**
     * Get a List of all Vehicle-Ids in the current simulation.
     * @return a List of Strings that contains the Ids.
     * @throws Exception If there is no connection to SUMO.
     */
    public List<String> getVehicleIds() throws Exception {
        handleInvalidConnection();
        logger.info("Getting vehicle IDs");

        SumoStringList vehicleIds;
        vehicleIds = (SumoStringList) connection.do_job_get(Vehicle.getIDList());

        if (vehicleIds == null) {
            logger.warning("No vehicles found in the simulation");
            return new ArrayList<>();
        }

        return vehicleIds;
    }

    /**
     * This method requests SUMO to do a time step in the simulation.
     * @throws Exception If there is no connection to SUMO.
     */
    public void doTimeStep() throws Exception {
        handleInvalidConnection();
        logger.info("Doing time step");
        connection.do_timestep();
    }

    /**
     * This method gets all vehicles of the current simulation.
     * @return a List of the vehicle as {@link VehicleRecord}
     * @throws Exception If there is no connection to SUMO.
     */
    public List<VehicleRecord> getVehicleList() throws Exception {
        handleInvalidConnection();
        logger.log(Level.INFO, "Getting vehicle list");
        List<VehicleRecord> vehicles = new ArrayList<>();

        List<String> vehicleIds = getVehicleIds();
        // For each id, we create a VehicleRecord to store the data
        for (String id : vehicleIds) {
            // Call the getVehicle()-method to get an
            // VehicleRecord-object of the Vehicle with the id
            VehicleRecord vehicle = getVehicle(id);
            // Add to List
            vehicles.add(vehicle);
        }
        // return List
        return vehicles;
    }

    /**
     * This method gets all lanes of the current simulation.
     * @return a List of the vehicle as {@link LaneRecord}
     * @throws Exception If there is no connection to SUMO.
     */
    public List<LaneRecord> getLaneList() throws Exception {
        handleInvalidConnection();
        logger.log(Level.INFO, "Getting Lane List");
        List<String> laneIds = (SumoStringList) connection.do_job_get(Lane.getIDList());
        List<LaneRecord> lanes = new ArrayList<>();
        for (String id : laneIds) {
            SumoGeometry laneShape = (SumoGeometry) connection.do_job_get(Lane.getShape(id));
            LaneRecord lane = new LaneRecord(id, laneShape);
            lanes.add(lane);
        }

        return lanes;
    }

    /**
     * This method gets all traffic lights of the current simulation.
     * @return a List of the vehicle as {@link TrafficLight}
     * @throws Exception If there is no connection to SUMO.
     */
    public List <TrafficLight> getTrafficLightList() throws Exception {
        handleInvalidConnection();
        logger.log(Level.INFO, "Loading Traffic Lights");
        List<TrafficLight> trafficLights = new ArrayList<>();
        List<String> tlIds = (SumoStringList) connection.do_job_get(Trafficlight.getIDList());

        for (String id : tlIds) {
            SumoPosition2D position = (SumoPosition2D) connection.do_job_get(Junction.getPosition(id));
            JunctionRecord junction = new JunctionRecord(id, position);
            SumoTLSProgram tlsProgram = (SumoTLSProgram) connection.do_job_get(Trafficlight.getProgram(id));
            TrafficLight trafficLight = new TrafficLight(junction, tlsProgram);
            trafficLights.add(trafficLight);
        }

        return trafficLights;
    }

    /**
     * This method injects a vehicle into the simulation.
     * @param vehicle a VehicleRecord with valid values.
     * @throws Exception if there is no connection to SUMO or if there was an invalid parameter
     */
    public void injectVehicle(VehicleRecord vehicle) throws Exception {
        handleInvalidConnection();
        logger.log(Level.INFO, "Injecting vehicle: " + vehicle.toString());
        String id = vehicle.getId();
        VehicleType type = vehicle.getVehicleType();

        // Vehicle Info
        connection.do_job_set(Vehicle.add(id, vehicle.getVehicleType().getId(), vehicle.getRouteId(), (int) vehicle.getDepart(), 0, type.getMaxSpeed(), (byte) 0));
        connection.do_job_set(Vehicle.setLength(id, type.getLength()));
        connection.do_job_set(Vehicle.setSpeed(id, vehicle.getSpeed()));
        connection.do_job_set(Vehicle.setColor(id, vehicle.getColor()));

        // Type Info
        connection.do_job_set(Vehicle.setMinGap(id, type.getMinGap()));
        connection.do_job_set(Vehicle.setAccel(id, type.getAccel()));
        connection.do_job_set(Vehicle.setDecel(id, type.getDecel()));
        connection.do_job_set(Vehicle.setTau(id, type.getTau()));
        connection.do_job_set(Vehicle.setImperfection(id, type.getSigma()));

        logger.log(Level.INFO, "Successfully injected vehicle: " + vehicle.toString());
        //connection.do_job_set(Vehicle.addFull(id, vehicle.getRouteId(), type.getId(), "now", "0", "0", "max", "current", "max",)
    }

    /**
     * This method requests a running SUMO-Simulation for a vehicle and converts it into a {@link VehicleRecord}.
     * @param id the ID of the vehicle.
     * @return the data of a vehicle as VehicleRecord
     * @throws Exception if the connection to SUMO or the vehicle doesn't exist.
     */
    public VehicleRecord getVehicle(String id) throws Exception {
        handleInvalidConnection();
        logger.log(Level.INFO, "Getting vehicle " + id);

        // Get the VehicleType params first and create a VehicleType
        VehicleType type = new VehicleType()
                .setId((String) connection.do_job_get(Vehicle.getTypeID(id)))
                .setVClass((String) connection.do_job_get(Vehicle.getVehicleClass(id)))
                .setColor((SumoColor) connection.do_job_get(Vehicle.getColor(id)))
                .setLength((double) connection.do_job_get(Vehicle.getLength(id)))
                .setMinGap((double) connection.do_job_get(Vehicle.getMinGap(id)))
                .setMaxSpeed((double) connection.do_job_get(Vehicle.getMaxSpeed(id)))
                .setAccel((double) connection.do_job_get(Vehicle.getAccel(id)))
                .setDecel((double) connection.do_job_get(Vehicle.getDecel(id)))
                .setSigma((double) connection.do_job_get(Vehicle.getImperfection(id)))
                .setTau((double) connection.do_job_get(Vehicle.getTau(id)));

        VehicleRecord vehicle = new VehicleRecord(id)
                .setVehicleType(type)
                .setRouteId((String) connection.do_job_get(Vehicle.getRouteID(id)))
                .setDepart((int)(double) connection.do_job_get(Vehicle.getParameter(id, "depart")))
                .setSpeed((double) connection.do_job_get(Vehicle.getSpeed(id)))
                .setPosition((SumoPosition2D) connection.do_job_get(Vehicle.getPosition(id)))
                .setLaneId((String) connection.do_job_get(Vehicle.getLaneID(id)))
                .setLanePos((double) connection.do_job_get(Vehicle.getLanePosition(id)))
                .setAngle((double) connection.do_job_get(Vehicle.getAngle(id)));

        logger.log(Level.INFO, "Successfully retrieved vehicle: " + vehicle.toString());

        return vehicle;
    }

    /**
     * This method checks if a connection to SUMO exists.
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
}
