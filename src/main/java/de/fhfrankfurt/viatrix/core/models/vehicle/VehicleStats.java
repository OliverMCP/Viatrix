package de.fhfrankfurt.viatrix.core.models.vehicle;

/**
 * Holds all statistical values for a single vehicle.
 * Assigned to VehicleDTO in Milestone II.
 */

public class VehicleStats {
    private double distance;

    private double acceleration;
    private double decel;
    private double speedDeviation;

    private double fuelConsumption;
    private double electricityConsumption;

    private double CO2;
    private double CO;
    private double HC;
    private double NOx;
    private double PMx;
    private double noise;

    // ---- GETTERS & SETTERS ----

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public void setAcceleration(double acceleration) {
        this.acceleration = acceleration;
    }

    public double getDecel() {
        return decel;
    }

    public void setDecel(double decel) {
        this.decel = decel;
    }

    public double getSpeedDeviation() {
        return speedDeviation;
    }

    public void setSpeedDeviation(double speedDeviation) {
        this.speedDeviation = speedDeviation;
    }

    public double getFuelConsumption() {
        return fuelConsumption;
    }

    public void setFuelConsumption(double fuelConsumption) {
        this.fuelConsumption = fuelConsumption;
    }

    public double getElectricityConsumption() {
        return electricityConsumption;
    }

    public void setElectricityConsumption(double electricityConsumption) {
        this.electricityConsumption = electricityConsumption;
    }

    public double getCO2() {
        return CO2;
    }

    public void setCO2(double CO2) {
        this.CO2 = CO2;
    }

    public double getCO() {
        return CO;
    }

    public void setCO(double CO) {
        this.CO = CO;
    }

    public double getHC() {
        return HC;
    }

    public void setHC(double HC) {
        this.HC = HC;
    }

    public double getNOx() {
        return NOx;
    }

    public void setNOx(double NOx) {
        this.NOx = NOx;
    }

    public double getPMx() {
        return PMx;
    }

    public void setPMx(double PMx) {
        this.PMx = PMx;
    }

    public double getNoise() {
        return noise;
    }

    public void setNoise(double noise) {
        this.noise = noise;
    }
}
