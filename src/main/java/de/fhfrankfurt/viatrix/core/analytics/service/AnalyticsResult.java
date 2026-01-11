package de.fhfrankfurt.viatrix.core.analytics.service;

import java.util.HashMap;
import java.util.Map;

/**
 * AnalyticsResult holds various statistics and metrics
 * calculated from vehicle data during a simulation.
 * All values are simple numeric summaries (totals or averages) gathered
 * for a simulation run and exposed via getters/setters.
 */
public class AnalyticsResult {



    /**
     * AnalyticsResult holds various statistics and metrics
     * calculated from vehicle data during a simulation.
     *
     */
    public AnalyticsResult() {
        // Default constructor
    }

    // --- Distance ---
    /** The total distance covered during the simulation (meters or configured unit). */
    private double totalDistance;
    /** The average distance (per trip / per vehicle depending on usage). */
    private double avgDistance;

    // --- Speed ---
    /** The average speed observed (units per time). */
    private double avgSpeed;

    // --- Fuel ---
    /** The total fuel consumption for the simulation (liters or configured unit). */
    private double totalFuelConsumption;
    /** The average fuel consumption (e.g. liters per 100 km or configured metric). */
    private double avgFuelConsumption;

    // --- Emissions ---
    /** Total CO2 emissions produced during the simulation (grams or configured unit). */
    private double totalCO2;

    /** Average CO2 emissions */
    private double avgCO2;


    // --- Zeitlich aufgelöste Daten für Charts ---
    private final Map<Double, Double> timeEmissionsMap = new HashMap<>();
    private final Map<Double, Double> timeSpeedMap = new HashMap<>();
    private final Map<Double, Double> timeConsumptionMap = new HashMap<>();

    // --- Getter für Chart-Daten ---
    public Map<Double, Double> getTimeEmissionsMap() { return timeEmissionsMap; }
    public Map<Double, Double> getTimeSpeedMap() { return timeSpeedMap; }
    public Map<Double, Double> getTimeConsumptionMap() { return timeConsumptionMap; }

    // --- Methoden, um die Maps zu füllen ---
    public void addEmissionData(double time, double value) { timeEmissionsMap.put(time, value); }
    public void addSpeedData(double time, double value) { timeSpeedMap.put(time, value); }
    public void addConsumptionData(double time, double value) { timeConsumptionMap.put(time, value); }

    // --- GETTER & SETTER für Summenwerte ---
    public double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(double v) { this.totalDistance = v; }

    public double getAvgDistance() { return avgDistance; }
    public void setAvgDistance(double v) { this.avgDistance = v; }

    public double getAvgSpeed() { return avgSpeed; }
    public void setAvgSpeed(double v) { this.avgSpeed = v; }

    public double getTotalFuelConsumption() { return totalFuelConsumption; }
    public void setTotalFuelConsumption(double v) { this.totalFuelConsumption = v; }

    public double getAvgFuelConsumption() { return avgFuelConsumption; }
    public void setAvgFuelConsumption(double v) { this.avgFuelConsumption = v; }

    public double getTotalCO2() { return totalCO2; }
    public void setTotalCO2(double v) { this.totalCO2 = v; }

    public double getAvgCO2() { return avgCO2; }
    public void setAvgCO2(double avgCO2) { this.avgCO2 = avgCO2; }
}