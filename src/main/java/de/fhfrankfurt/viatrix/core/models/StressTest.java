package de.fhfrankfurt.viatrix.core.models;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

/**
 * Represents a stress test configuration for the simulation.
 *
 * <p>This class encapsulates the parameters required to perform a stress test,
 * including the lane ID, number of vehicles to spawn, departure time, route mode,
 * and a vehicle template.</p>
 *
 * <p>Usage:</p>
 * <pre>
 * StressTest stressTest = new StressTest("lane1", 100, "0", RouteMode.RANDOM_NEW, vehicleTemplate);
 * </pre>
 */
public class StressTest {
    /**
     * Enumeration of route modes for stress test vehicles.
     */
    public enum RouteMode {
        /** Vehicles are assigned random new routes. */
        RANDOM_NEW,
        /** Vehicles use random existing routes. */
        RANDOM_EXISTING,
        /** Vehicles follow a fixed route. */
        FIXED,
        /** Vehicles use a custom route defined by the user. */
        CUSTOM
    }

    private String laneId;
    private int numberOfVehicles;
    private String depart; // kann auch int sein, je nach Simulation
    private RouteMode routeMode;
    private VehicleDTO vehicleTemplate;

    /**
     * Default constructor for StressTest.
     */
    public StressTest() {
        // Default constructor
    }

    /**
     * Constructor for StressTest.
     *
     * @param laneId the ID of the lane where vehicles will be spawned
     * @param numberOfVehicles the number of vehicles to spawn
     * @param depart the departure time for when to spawn the vehicles
     * @param routeMode the routing mode for the vehicles
     * @param vehicle the vehicle template to use for spawning
     */
    public StressTest(String laneId, int numberOfVehicles, String depart, RouteMode routeMode, VehicleDTO vehicle) {
        this.laneId = laneId;
        this.numberOfVehicles = numberOfVehicles;
        this.depart = depart;
        this.routeMode = routeMode;
        this.vehicleTemplate = vehicle;
    }

    // ---- GETTER & SETTER ----
    /**
 * Returns the ID of the lane where vehicles will be spawned.
 * @return the lane ID
 */
public String getLaneId() {
    return laneId;
}

/**
 * Sets the ID of the lane where vehicles will be spawned.
 * @param laneId the lane ID to set
 */
public void setLaneId(String laneId) {
    this.laneId = laneId;
}

/**
 * Returns the number of vehicles to spawn.
 * @return the number of vehicles
 */
public int getNumberOfVehicles() {
    return numberOfVehicles;
}

/**
 * Sets the number of vehicles to spawn.
 * @param numberOfVehicles the number of vehicles to set
 */
public void setNumberOfVehicles(int numberOfVehicles) {
    this.numberOfVehicles = numberOfVehicles;
}

/**
 * Returns the departure time for when to spawn the vehicles.
 * @return the departure time
 */
public String getDepart() {
    return depart;
}

/**
 * Sets the departure time for when to spawn the vehicles.
 * @param depart the departure time to set
 */
public void setDepart(String depart) {
    this.depart = depart;
}

/**
 * Returns the routing mode for the vehicles.
 * @return the route mode
 */
public RouteMode getRouteMode() {
    return routeMode;
}

/**
 * Sets the routing mode for the vehicles.
 * @param routeMode the route mode to set
 */
public void setRouteMode(RouteMode routeMode) {
    this.routeMode = routeMode;
}

/**
 * Returns the vehicle template to use for spawning.
 * @return the vehicle template
 */
public VehicleDTO getVehicleTemplate() {
    return vehicleTemplate;
}

/**
 * Sets the vehicle template to use for spawning.
 * @param vehicleTemplate the vehicle template to set
 */
public void setVehicleTemplate(VehicleDTO vehicleTemplate) {
    this.vehicleTemplate = vehicleTemplate;
}
}
