package de.fhfrankfurt.viatrix.core.models.vehicle;

/**
 * @author Adama Ndiaye
 * Holds all statistical values for a single vehicle.
 * This class stores numeric summaries for one vehicle
 * during a simulation run.
 */
public class VehicleStats {

    /** Total distance travelled by the vehicle. */
    private double distance;

    /** Current or average speed of the vehicle. */
    private double speed;

    /** Fuel consumption. */
    private double fuelConsumption;

    /** Electricity consumption. */
    private double electricityConsumption;

    /** Emissions */
    private double CO2;
    private double CO;
    private double HC;
    private double NOx;
    private double PMx;

    /** Average noise level. */
    private double noise;

    // ---- GETTERS & SETTERS ----

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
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