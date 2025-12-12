package de.fhfrankfurt.viatrix.core.models;

public class StressTestClass {
    public enum RouteMode {
        RANDOM_NEW,
        RANDOM_EXISTING,
        FIXED
    }

    private String laneId;
    private int numberOfVehicles;
    private String depart; // kann auch int sein, je nach Simulation
    private RouteMode routeMode;
    private String routeId; // nur gesetzt, wenn routeMode == FIXED

    public StressTestClass() { }

    public StressTestClass(String laneId, int numberOfVehicles, String depart, RouteMode routeMode) {
        this.laneId = laneId;
        this.numberOfVehicles = numberOfVehicles;
        this.depart = depart;
        this.routeMode = routeMode;
        if (routeMode == RouteMode.FIXED) {
            this.routeId = ""; // hier kannst du default setzen oder via Setter
        }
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

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        if (this.routeMode == RouteMode.FIXED) {
            this.routeId = routeId;
        }
    }
}
