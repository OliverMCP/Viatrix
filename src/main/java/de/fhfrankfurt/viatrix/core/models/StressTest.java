package de.fhfrankfurt.viatrix.core.models;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.util.List;

public class StressTest {
    public enum RouteMode {
        RANDOM_NEW,
        RANDOM_EXISTING,
        FIXED
    }

    private String laneId;
    private int numberOfVehicles;
    private String depart; // kann auch int sein, je nach Simulation
    private RouteMode routeMode;
    private VehicleDTO vehicleTemplate;


    public StressTest() { }

    public StressTest(String laneId, int numberOfVehicles, String depart, RouteMode routeMode, VehicleDTO vehicle) {
        this.laneId = laneId;
        this.numberOfVehicles = numberOfVehicles;
        this.depart = depart;
        this.routeMode = routeMode;
        this.vehicleTemplate = vehicle;
    }

    // ---- GETTER & SETTER ----
    public String getLaneId() {
        return laneId;
    }

    public void setLaneId(String laneId) {
        this.laneId = laneId;
    }

    public int getNumberOfVehicles() {
        return numberOfVehicles;
    }

    public void setNumberOfVehicles(int numberOfVehicles) {
        this.numberOfVehicles = numberOfVehicles;
    }

    public String getDepart() {
        return depart;
    }

    public void setDepart(String depart) {
        this.depart = depart;
    }

    public RouteMode getRouteMode() {
        return routeMode;
    }

    public void setRouteMode(RouteMode routeMode) {
        this.routeMode = routeMode;
    }

    public VehicleDTO getVehicleTemplate() {
        return vehicleTemplate;
    }

    public void setVehicleTemplate(VehicleDTO vehicleTemplate) {
        this.vehicleTemplate = vehicleTemplate;
    }
}
