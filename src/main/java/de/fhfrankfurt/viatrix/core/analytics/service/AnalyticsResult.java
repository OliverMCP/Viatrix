package de.fhfrankfurt.viatrix.core.analytics.service;

import java.util.HashMap;
import java.util.Map;

/**
 * AnalyticsResult holds various statistics and metrics calculated from vehicle data
 * during a simulation.
 * <p>
 * This class serves as a data container for both summary statistics (totals and averages)
 * and time-series data (maps) suitable for generating charts.
 * </p>
 */
public class AnalyticsResult {

    // --- Distance ---
    /** The total distance covered during the simulation (meters or configured unit). */
    private double totalDistance;

    /** The average distance (per trip or per vehicle depending on usage context). */
    private double avgDistance;

    // --- Speed ---
    /** The average speed observed (units per time). */
    private double avgSpeed;

    // --- Fuel ---
    /** The total fuel consumption for the simulation (liters or configured unit). */
    private double totalFuelConsumption;

    /** The average fuel consumption (e.g., liters per 100 km or configured metric). */
    private double avgFuelConsumption;

    // --- Emissions ---
    /** Total CO2 emissions produced during the simulation (grams or configured unit). */
    private double totalCO2;

    /** Average CO2 emissions. */
    private double avgCO2;

    // --- Time based data for Charts ---
    private final Map<Double, Double> timeEmissionsMap = new HashMap<>();
    private final Map<Double, Double> timeSpeedMap = new HashMap<>();
    private final Map<Double, Double> timeConsumptionMap = new HashMap<>();

    /**
     * Default constructor.
     * Initializes a new instance of the AnalyticsResult class.
     */
    public AnalyticsResult() {
        // Default constructor
    }

    // --- Getter for Chart-Data ---

    /**
     * Retrieves the time-series data for emissions.
     * <p>
     * The map key represents the simulation time, and the value represents the emission level.
     * </p>
     *
     * @return A map of time to emission values.
     */
    public Map<Double, Double> getTimeEmissionsMap() {
        return timeEmissionsMap;
    }

    /**
     * Retrieves the time-series data for speed.
     * <p>
     * The map key represents the simulation time, and the value represents the speed.
     * </p>
     *
     * @return A map of time to speed values.
     */
    public Map<Double, Double> getTimeSpeedMap() {
        return timeSpeedMap;
    }

    /**
     * Retrieves the time-series data for fuel consumption.
     * <p>
     * The map key represents the simulation time, and the value represents the fuel consumption.
     * </p>
     *
     * @return A map of time to consumption values.
     */
    public Map<Double, Double> getTimeConsumptionMap() {
        return timeConsumptionMap;
    }

    // --- Methods to fill Maps ---

    /**
     * Adds a data point to the emissions time-series map.
     *
     * @param time  The simulation time.
     * @param value The emission value at the specified time.
     */
    public void addEmissionData(double time, double value) {
        timeEmissionsMap.put(time, value);
    }

    /**
     * Adds a data point to the speed time-series map.
     *
     * @param time  The simulation time.
     * @param value The speed value at the specified time.
     */
    public void addSpeedData(double time, double value) {
        timeSpeedMap.put(time, value);
    }

    /**
     * Adds a data point to the fuel consumption time-series map.
     *
     * @param time  The simulation time.
     * @param value The consumption value at the specified time.
     */
    public void addConsumptionData(double time, double value) {
        timeConsumptionMap.put(time, value);
    }

    // --- GETTER & SETTER for total values ---

    /**
     * Gets the total distance covered.
     *
     * @return The total distance (in meters or configured unit).
     */
    public double getTotalDistance() {
        return totalDistance;
    }

    /**
     * Sets the total distance covered.
     *
     * @param totalDistance The total distance to set.
     */
    public void setTotalDistance(double totalDistance) {
        this.totalDistance = totalDistance;
    }

    /**
     * Gets the average distance.
     *
     * @return The average distance.
     */
    public double getAvgDistance() {
        return avgDistance;
    }

    /**
     * Sets the average distance.
     *
     * @param avgDistance The average distance to set.
     */
    public void setAvgDistance(double avgDistance) {
        this.avgDistance = avgDistance;
    }

    /**
     * Gets the average speed.
     *
     * @return The average speed.
     */
    public double getAvgSpeed() {
        return avgSpeed;
    }

    /**
     * Sets the average speed.
     *
     * @param avgSpeed The average speed to set.
     */
    public void setAvgSpeed(double avgSpeed) {
        this.avgSpeed = avgSpeed;
    }

    /**
     * Gets the total fuel consumption.
     *
     * @return The total fuel consumption (in liters or configured unit).
     */
    public double getTotalFuelConsumption() {
        return totalFuelConsumption;
    }

    /**
     * Sets the total fuel consumption.
     *
     * @param totalFuelConsumption The total fuel consumption to set.
     */
    public void setTotalFuelConsumption(double totalFuelConsumption) {
        this.totalFuelConsumption = totalFuelConsumption;
    }

    /**
     * Gets the average fuel consumption.
     *
     * @return The average fuel consumption.
     */
    public double getAvgFuelConsumption() {
        return avgFuelConsumption;
    }

    /**
     * Sets the average fuel consumption.
     *
     * @param avgFuelConsumption The average fuel consumption to set.
     */
    public void setAvgFuelConsumption(double avgFuelConsumption) {
        this.avgFuelConsumption = avgFuelConsumption;
    }

    /**
     * Gets the total CO2 emissions.
     *
     * @return The total CO2 emissions (in grams or configured unit).
     */
    public double getTotalCO2() {
        return totalCO2;
    }

    /**
     * Sets the total CO2 emissions.
     *
     * @param totalCO2 The total CO2 emissions to set.
     */
    public void setTotalCO2(double totalCO2) {
        this.totalCO2 = totalCO2;
    }

    /**
     * Gets the average CO2 emissions.
     *
     * @return The average CO2 emissions.
     */
    public double getAvgCO2() {
        return avgCO2;
    }

    /**
     * Sets the average CO2 emissions.
     *
     * @param avgCO2 The average CO2 emissions to set.
     */
    public void setAvgCO2(double avgCO2) {
        this.avgCO2 = avgCO2;
    }
}