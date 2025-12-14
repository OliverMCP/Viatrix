package de.fhfrankfurt.viatrix.core.analytics.service;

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

    // --- Accel / Decel ---
    /** The average acceleration recorded. */
    private double avgAcceleration;
    /** The average deceleration (negative acceleration) recorded. */
    private double avgDeceleration;

    // --- Speed Deviation ---
    /** The average deviation of speed from a reference or mean value. */
    private double avgSpeedDeviation;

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

    // --- GETTER & SETTER ---
    // (All generated)

    /**
     * Returns the total distance covered.
     * @return totalDistance the total distance covered
     */
    public double getTotalDistance() { return totalDistance; }

    /**
     * Sets the total distance covered.
     * @param v the total distance to set
     */
    public void setTotalDistance(double v) { this.totalDistance = v; }

    /**
     * Returns the average distance.
     * @return avgDistance the average distance
     */
    public double getAvgDistance() { return avgDistance; }

    /**
     * Sets the average distance.
     * @param v the average distance to set
     */
    public void setAvgDistance(double v) { this.avgDistance = v; }

    /**
     * Returns the average speed.
     * @return avgSpeed the average speed
     */
    public double getAvgSpeed() { return avgSpeed; }

    /**
     * Sets the average speed.
     * @param v the average speed to set
     */
    public void setAvgSpeed(double v) { this.avgSpeed = v; }

    /**
     * Returns the average acceleration.
     * @return avgAcceleration the average acceleration
     */
    public double getAvgAcceleration() { return avgAcceleration; }

    /**
     * Sets the average acceleration.
     * @param v the average acceleration to set
     */
    public void setAvgAcceleration(double v) { this.avgAcceleration = v; }

    /**
     * Returns the average deceleration.
     * @return avgDeceleration the average deceleration
     */
    public double getAvgDeceleration() { return avgDeceleration; }

    /**
     * Sets the average deceleration.
     * @param v the average deceleration to set
     */
    public void setAvgDeceleration(double v) { this.avgDeceleration = v; }

    /**
     * Returns the average speed deviation.
     * @return avgSpeedDeviation the average speed deviation
     */
    public double getAvgSpeedDeviation() { return avgSpeedDeviation; }

    /**
     * Sets the average speed deviation.
     * @param v the average speed deviation to set
     */
    public void setAvgSpeedDeviation(double v) { this.avgSpeedDeviation = v; }

    /**
     * Returns the stopped count.
     * @return stoppedCount the number of stops recorded
     */
    public int getStoppedCount() { return stoppedCount; }

    /**
     * Sets the stopped count.
     * @param v the number of stops to set
     */
    public void setStoppedCount(int v) { this.stoppedCount = v; }

    /**
     * Returns the total fuel consumption.
     * @return totalFuelConsumption the total fuel consumption
     */
    public double getTotalFuelConsumption() { return totalFuelConsumption; }

    /**
     * Sets the total fuel consumption.
     * @param v the total fuel consumption to set
     */
    public void setTotalFuelConsumption(double v) { this.totalFuelConsumption = v; }

    /**
     * Returns the average fuel consumption.
     * @return avgFuelConsumption the average fuel consumption
     */
    public double getAvgFuelConsumption() { return avgFuelConsumption; }

    /**
     * Sets the average fuel consumption.
     * @param v the average fuel consumption to set
     */
    public void setAvgFuelConsumption(double v) { this.avgFuelConsumption = v; }

    /**
     * Returns the total electricity consumption.
     * @return totalElectricityConsumption the total electricity consumption
     */
    public double getTotalElectricityConsumption() { return totalElectricityConsumption; }

    /**
     * Sets the total electricity consumption.
     * @param v the total electricity consumption to set
     */
    public void setTotalElectricityConsumption(double v) { this.totalElectricityConsumption = v; }

    /**
     * Returns the average electricity consumption.
     * @return avgElectricityConsumption the average electricity consumption
     */
    public double getAvgElectricityConsumption() { return avgElectricityConsumption; }

    /**
     * Sets the average electricity consumption.
     * @param v the average electricity consumption to set
     */
    public void setAvgElectricityConsumption(double v) { this.avgElectricityConsumption = v; }

    /**
     * Returns the total CO2 emissions.
     * @return totalCO2 the total CO2 emissions
     */
    public double getTotalCO2() { return totalCO2; }

    /**
     * Sets the total CO2 emissions.
     * @param v the total CO2 emissions to set
     */
    public void setTotalCO2(double v) { this.totalCO2 = v; }

    /**
     * Returns the average CO2 emissions.
     * @return avgCO2 the average CO2 emissions
     */
    public double getAvgCO2() { return avgCO2; }

    /**
     * Sets the average CO2 emissions.
     * @param v the average CO2 emissions to set
     */
    public void setAvgCO2(double v) { this.avgCO2 = v; }

    /**
     * Returns the total CO emissions.
     * @return totalCO the total CO emissions
     */
    public double getTotalCO() { return totalCO; }

    /**
     * Sets the total CO emissions.
     * @param v the total CO emissions to set
     */
    public void setTotalCO(double v) { this.totalCO = v; }

    /**
     * Returns the average CO emissions.
     * @return avgCO the average CO emissions
     */
    public double getAvgCO() { return avgCO; }

    /**
     * Sets the average CO emissions.
     * @param v the average CO emissions to set
     */
    public void setAvgCO(double v) { this.avgCO = v; }

    /**
     * Returns the total HC emissions.
     * @return totalHC the total HC emissions
     */
    public double getTotalHC() { return totalHC; }

    /**
     * Sets the total HC emissions.
     * @param v the total HC emissions to set
     */
    public void setTotalHC(double v) { this.totalHC = v; }

    /**
     * Returns the average HC emissions.
     * @return avgHC the average HC emissions
     */
    public double getAvgHC() { return avgHC; }

    /**
     * Sets the average HC emissions.
     * @param v the average HC emissions to set
     */
    public void setAvgHC(double v) { this.avgHC = v; }

    /**
     * Returns the total NOx emissions.
     * @return totalNOx the total NOx emissions
     */
    public double getTotalNOx() { return totalNOx; }

    /**
     * Sets the total NOx emissions.
     * @param v the total NOx emissions to set
     */
    public void setTotalNOx(double v) { this.totalNOx = v; }

    /**
     * Returns the average NOx emissions.
     * @return avgNOx the average NOx emissions
     */
    public double getAvgNOx() { return avgNOx; }

    /**
     * Sets the average NOx emissions.
     * @param v the average NOx emissions to set
     */
    public void setAvgNOx(double v) { this.avgNOx = v; }

    /**
     * Returns the total PMx emissions.
     * @return totalPMx the total particulate emissions
     */
    public double getTotalPMx() { return totalPMx; }

    /**
     * Sets the total PMx emissions.
     * @param v the total PMx emissions to set
     */
    public void setTotalPMx(double v) { this.totalPMx = v; }

    /**
     * Returns the average PMx emissions.
     * @return avgPMx the average particulate emissions
     */
    public double getAvgPMx() { return avgPMx; }

    /**
     * Sets the average PMx emissions.
     * @param v the average PMx emissions to set
     */
    public void setAvgPMx(double v) { this.avgPMx = v; }

    /**
     * Returns the average noise level.
     * @return avgNoise the average noise level
     */
    public double getAvgNoise() { return avgNoise; }

    /**
     * Sets the average noise level.
     * @param v the average noise level to set
     */
    public void setAvgNoise(double v) { this.avgNoise = v; }
}