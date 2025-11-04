package de.fhfrankfurt.viatrix.core.api;

import de.fhfrankfurt.viatrix.core.models.*;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import de.tudresden.sumo.cmd.*;
import de.tudresden.sumo.objects.SumoColor;
import de.tudresden.sumo.objects.SumoPosition2D;
import de.tudresden.sumo.objects.SumoStringList;
import de.tudresden.sumo.objects.SumoTLSProgram;
import it.polito.appeal.traci.SumoTraciConnection;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TraasController {
    private SumoTraciConnection connection;
    private File sumoConfigFile;
    private String port = "8813";
    private double stepLength = 1 / 60;

    public TraasController() {
    }

    public TraasController(File sumoConfigFile, String port) {
        this.port = port;
    }

    public void loadSimulation(File sumoConfigFile) throws Exception{
        loadSimulation(sumoConfigFile, port);
    }

    public void loadSimulation(File sumoConfigFile, String port) throws Exception {
        this.sumoConfigFile = sumoConfigFile;
        this.port = port;
        String command = "sumo";
        this.connection = new SumoTraciConnection(command, sumoConfigFile.getAbsolutePath());
        this.connection.addOption("step-length", stepLength + "");
        this.connection.runServer(Integer.parseInt(this.port));
    }

    public void reloadCurrentSimulation() throws Exception {
        if (!connection.isClosed()) {
            connection.close();
        }
        loadSimulation(this.sumoConfigFile);
    }

    public List<String> getVehicleIds() throws Exception {
        SumoStringList vehicleIds;
        vehicleIds = (SumoStringList) connection.do_job_get(Vehicle.getIDList());
        return vehicleIds;
    }

    public void doTimeStep() throws Exception {
        connection.do_timestep();
    }

    public List<VehicleRecord> getVehicleList() throws Exception {
        List<VehicleRecord> vehicles = new ArrayList<>();

        List<String> vehicleIds = getVehicleIds();
        // For each id, we create a VehicleRecord to store the data
        for (String id : vehicleIds) {

            // Get the VehicleType Params first
            VehicleType type = new VehicleType();
            type.setId((String) connection.do_job_get(Vehicle.getTypeID(id)));
            type.setVClass((String) connection.do_job_get(Vehicle.getVehicleClass(id)));
            type.setColor((SumoColor) connection.do_job_get(Vehicle.getColor(id)));
            type.setLength((double) connection.do_job_get(Vehicle.getLength(id)));
            type.setMinGap((double) connection.do_job_get(Vehicle.getMinGap(id)));
            type.setMaxSpeed((double)  connection.do_job_get(Vehicle.getMaxSpeed(id)));
            type.setAccel((double) connection.do_job_get(Vehicle.getAccel(id)));
            type.setDecel((double) connection.do_job_get(Vehicle.getDecel(id)));
            type.setSigma((double) connection.do_job_get(Vehicle.getImperfection(id)));
            type.setTau((double) connection.do_job_get(Vehicle.getTau(id)));

            // Now init the new Vehicle
            VehicleRecord vehicle = new VehicleRecord(id);
            vehicle.setVehicleType(type);

            vehicle.setRouteId((String) connection.do_job_get(Vehicle.getRouteID(id)));
            vehicle.setDepart((int)(double) connection.do_job_get(Vehicle.getParameter(id, "depart")));
            vehicle.setSpeed((double)  connection.do_job_get(Vehicle.getSpeed(id)));
            vehicle.setPosition((SumoPosition2D) connection.do_job_get(Vehicle.getPosition(id)));
            vehicle.setLaneId((String) connection.do_job_get(Vehicle.getLaneID(id)));
            vehicle.setLanePos((double) connection.do_job_get(Vehicle.getLanePosition(id)));
            vehicle.setAngle((double) connection.do_job_get(Vehicle.getAngle(id)));

            // Add to List
            vehicles.add(vehicle);
        }
        // return List
        return vehicles;
    }

    public List<LaneRecord> getLaneList() throws Exception {
        List<String> laneIds = (SumoStringList) connection.do_job_get(Lane.getIDList());
        List<LaneRecord> lanes = new ArrayList<>();
        for (String id : laneIds) {
            List<SumoPosition2D> lanePositions = (List<SumoPosition2D>) connection.do_job_get(Lane.getShape(id));
            LaneRecord lane = new LaneRecord(id, lanePositions);
        }
        return lanes;
    }

    public List <TrafficLight> getTrafficLightList() throws Exception {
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

    public void injectVehicle(VehicleRecord vehicle) throws Exception {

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

        //connection.do_job_set(Vehicle.addFull(id, vehicle.getRouteId(), type.getId(), "now", "0", "0", "max", "current", "max",)
    }

    public SumoPosition2D getVehiclePosition(String id) throws Exception {
        SumoPosition2D position = (SumoPosition2D) connection.do_job_get(Vehicle.getPosition(id));
        return position;
    }





    /*
    TODO:
    doStep() Done
    injectVehicle(Vehicle newVehicle); Done
    getVehicleList(); Done
    reloadSimulation(); Done
    loadSimulation(File sumoConfigFile, String port);
    addRouteFile()
     */

}
