package de.fhfrankfurt.viatrix.core.analytics.service;

public class AnalyticsResult {
    // --- Distance ---
    private double totalDistance;
    private double avgDistance;

    // --- Speed ---
    private double avgSpeed;

    // --- Accel / Decel ---
    private double avgAcceleration;
    private double avgDeceleration;

    // --- Speed Deviation ---
    private double avgSpeedDeviation;

    // --- Stopped ---
    private int stoppedCount;

    // --- Fuel ---
    private double totalFuelConsumption;
    private double avgFuelConsumption;

    // --- Electricity ---
    private double totalElectricityConsumption;
    private double avgElectricityConsumption;

    // --- Emissions ---
    private double totalCO2;
    private double avgCO2;

    private double totalCO;
    private double avgCO;

    private double totalHC;
    private double avgHC;

    private double totalNOx;
    private double avgNOx;

    private double totalPMx;
    private double avgPMx;

    // --- Noise ---
    private double avgNoise;

    // --- GETTER & SETTER ---
    // (Alles generiert)

    public double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(double v) { this.totalDistance = v; }

    public double getAvgDistance() { return avgDistance; }
    public void setAvgDistance(double v) { this.avgDistance = v; }

    public double getAvgSpeed() { return avgSpeed; }
    public void setAvgSpeed(double v) { this.avgSpeed = v; }

    public double getAvgAcceleration() { return avgAcceleration; }
    public void setAvgAcceleration(double v) { this.avgAcceleration = v; }

    public double getAvgDeceleration() { return avgDeceleration; }
    public void setAvgDeceleration(double v) { this.avgDeceleration = v; }

    public double getAvgSpeedDeviation() { return avgSpeedDeviation; }
    public void setAvgSpeedDeviation(double v) { this.avgSpeedDeviation = v; }

    public int getStoppedCount() { return stoppedCount; }
    public void setStoppedCount(int v) { this.stoppedCount = v; }

    public double getTotalFuelConsumption() { return totalFuelConsumption; }
    public void setTotalFuelConsumption(double v) { this.totalFuelConsumption = v; }

    public double getAvgFuelConsumption() { return avgFuelConsumption; }
    public void setAvgFuelConsumption(double v) { this.avgFuelConsumption = v; }

    public double getTotalElectricityConsumption() { return totalElectricityConsumption; }
    public void setTotalElectricityConsumption(double v) { this.totalElectricityConsumption = v; }

    public double getAvgElectricityConsumption() { return avgElectricityConsumption; }
    public void setAvgElectricityConsumption(double v) { this.avgElectricityConsumption = v; }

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
}
