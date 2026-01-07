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
    // --- Stopped ---
    /** The number of stops recorded during the simulation. */
    private int stoppedCount;

    // --- Fuel ---
    /** The total fuel consumption for the simulation (liters or configured unit). */
    private double totalFuelConsumption;
    /** The average fuel consumption (e.g. liters per 100 km or configured metric). */
    private double avgFuelConsumption;

    // --- Electricity ---
    /** The total electricity consumption for the simulation (kWh or configured unit). */
    private double totalElectricityConsumption;
    /** The average electricity consumption (per distance or per vehicle depending on usage). */
    private double avgElectricityConsumption;

    // --- Emissions ---
    /** Total CO2 emissions produced during the simulation (grams or configured unit). */
    private double totalCO2;
    /** Average CO2 emissions (per distance or per vehicle depending on usage). */
    private double avgCO2;

    /** Total CO emissions produced during the simulation. */
    private double totalCO;
    /** Average CO emissions. */
    private double avgCO;

    /** Total HC (hydrocarbons) emissions produced during the simulation. */
    private double totalHC;
    /** Average HC emissions. */
    private double avgHC;

    /** Total NOx emissions produced during the simulation. */
    private double totalNOx;
    /** Average NOx emissions. */
    private double avgNOx;

    /** Total particulate matter (PMx) emissions produced during the simulation. */
    private double totalPMx;
    /** Average particulate matter (PMx) emissions. */
    private double avgPMx;

    // --- Noise ---
    /** The average noise level recorded during the simulation (dB or configured unit). */
    private double avgNoise;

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

    public int getStoppedCount() { return stoppedCount; }
    public void setStoppedCount(int v) { this.stoppedCount = v; }

    public double getTotalFuelConsumption() { return totalFuelConsumption; }
    public void setTotalFuelConsumption(double v) { this.totalFuelConsumption = v; }

    public double getAvgFuelConsumption() { return avgFuelConsumption; }
    public void setAvgFuelConsumption(double v) { this.avgFuelConsumption = v; }

    public double getTotalCO2() { return totalCO2; }
    public void setTotalCO2(double v) { this.totalCO2 = v; }

    public double getAvgCO2() { return avgCO2; }
    public void setAvgCO2(double v) { this.avgCO2 = v; }

    public double getTotalCO() { return totalCO; }
    public void setTotalCO(double v) { this.totalCO = v; }

    public double getAvgCO() { return avgCO; }
    public void setAvgCO(double v) { this.avgCO = v; }

    public double getTotalHC() { return totalHC; }
    public void setTotalHC(double v) { this.totalHC = v; }

    public double getAvgHC() { return avgHC; }
    public void setAvgHC(double v) { this.avgHC = v; }

    public double getTotalNOx() { return totalNOx; }
    public void setTotalNOx(double v) { this.totalNOx = v; }

    public double getAvgNOx() { return avgNOx; }
    public void setAvgNOx(double v) { this.avgNOx = v; }

    public double getTotalPMx() { return totalPMx; }
    public void setTotalPMx(double v) { this.totalPMx = v; }

    public double getAvgPMx() { return avgPMx; }
    public void setAvgPMx(double v) { this.avgPMx = v; }

    public double getAvgNoise() { return avgNoise; }
    public void setAvgNoise(double v) { this.avgNoise = v; }
    /**
     * Returns the total electricity consumption.
     * @return totalElectricityConsumption the total electricity consumption
     */
    public double getTotalElectricityConsumption() {
        return totalElectricityConsumption;
    }

    /**
     * Sets the total electricity consumption.
     * @param v the total electricity consumption to set
     */
    public void setTotalElectricityConsumption(double v) {
        this.totalElectricityConsumption = v;
    }

    /**
     * Returns the average electricity consumption.
     * @return avgElectricityConsumption the average electricity consumption
     */
    public double getAvgElectricityConsumption() {
        return avgElectricityConsumption;
    }

    /**
     * Sets the average electricity consumption.
     * @param v the average electricity consumption to set
     */
    public void setAvgElectricityConsumption(double v) {
        this.avgElectricityConsumption = v;
    }
}