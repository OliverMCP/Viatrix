package de.fhfrankfurt.viatrix.core.models.vehicle;

 /**
  * Holds all statistical values for a single vehicle.
  * <br><br>
  * This class stores simple numeric summaries (totals or averages)
  * for one vehicle during a simulation run. Values are exposed via
  * standard getters and setters.
  * Assigned to VehicleDTO in Milestone II.
  */
 public class VehicleStats {
     /** Total distance travelled by the vehicle (meters or configured unit). */
     private double distance;

     /** Average acceleration recorded for the vehicle (units per second^2). */
     private double acceleration;
     /** Average deceleration recorded for the vehicle (units per second^2). */
     private double decel;
     /** Standard deviation or average deviation of the vehicle's speed (units per time). */
     private double speedDeviation;

     /** Total or average fuel consumption (liters or configured unit). */
     private double fuelConsumption;
     /** Total or average electricity consumption (kWh or configured unit). */
     private double electricityConsumption;

     /** Total CO2 emissions (grams or configured unit). */
     private double CO2;
     /** Total CO emissions. */
     private double CO;
     /** Total HC (hydrocarbons) emissions. */
     private double HC;
     /** Total NOx emissions. */
     private double NOx;
     /** Total particulate matter (PMx) emissions. */
     private double PMx;
     /** Average noise level recorded (dB or configured unit). */
     private double noise;

     // ---- GETTERS & SETTERS ----

     /**
      * Returns the total distance travelled.
      * @return the distance
      */
     public double getDistance() {
         return distance;
     }

     /**
      * Sets the total distance travelled.
      * @param distance the distance to set
      */
     public void setDistance(double distance) {
         this.distance = distance;
     }

     /**
      * Returns the average acceleration.
      * @return the acceleration
      */
     public double getAcceleration() {
         return acceleration;
     }

     /**
      * Sets the average acceleration.
      * @param acceleration the acceleration to set
      */
     public void setAcceleration(double acceleration) {
         this.acceleration = acceleration;
     }

     /**
      * Returns the average deceleration.
      * @return the decel
      */
     public double getDecel() {
         return decel;
     }

     /**
      * Sets the average deceleration.
      * @param decel the deceleration to set
      */
     public void setDecel(double decel) {
         this.decel = decel;
     }

     /**
      * Returns the speed deviation.
      * @return the speedDeviation
      */
     public double getSpeedDeviation() {
         return speedDeviation;
     }

     /**
      * Sets the speed deviation.
      * @param speedDeviation the speed deviation to set
      */
     public void setSpeedDeviation(double speedDeviation) {
         this.speedDeviation = speedDeviation;
     }

     /**
      * Returns the fuel consumption.
      * @return the fuelConsumption
      */
     public double getFuelConsumption() {
         return fuelConsumption;
     }

     /**
      * Sets the fuel consumption.
      * @param fuelConsumption the fuel consumption to set
      */
     public void setFuelConsumption(double fuelConsumption) {
         this.fuelConsumption = fuelConsumption;
     }

     /**
      * Returns the electricity consumption.
      * @return the electricityConsumption
      */
     public double getElectricityConsumption() {
         return electricityConsumption;
     }

     /**
      * Sets the electricity consumption.
      * @param electricityConsumption the electricity consumption to set
      */
     public void setElectricityConsumption(double electricityConsumption) {
         this.electricityConsumption = electricityConsumption;
     }

     /**
      * Returns the CO2 emissions.
      * @return the CO2
      */
     public double getCO2() {
         return CO2;
     }

     /**
      * Sets the CO2 emissions.
      * @param CO2 the CO2 emissions to set
      */
     public void setCO2(double CO2) {
         this.CO2 = CO2;
     }

     /**
      * Returns the CO emissions.
      * @return the CO
      */
     public double getCO() {
         return CO;
     }

     /**
      * Sets the CO emissions.
      * @param CO the CO emissions to set
      */
     public void setCO(double CO) {
         this.CO = CO;
     }

     /**
      * Returns the HC emissions.
      * @return the HC
      */
     public double getHC() {
         return HC;
     }

     /**
      * Sets the HC emissions.
      * @param HC the HC emissions to set
      */
     public void setHC(double HC) {
         this.HC = HC;
     }

     /**
      * Returns the NOx emissions.
      * @return the NOx
      */
     public double getNOx() {
         return NOx;
     }

     /**
      * Sets the NOx emissions.
      * @param NOx the NOx emissions to set
      */
     public void setNOx(double NOx) {
         this.NOx = NOx;
     }

     /**
      * Returns the PMx emissions.
      * @return the PMx
      */
     public double getPMx() {
         return PMx;
     }

     /**
      * Sets the PMx emissions.
      * @param PMx the PMx emissions to set
      */
     public void setPMx(double PMx) {
         this.PMx = PMx;
     }

     /**
      * Returns the average noise level.
      * @return the noise
      */
     public double getNoise() {
         return noise;
     }

     /**
      * Sets the average noise level.
      * @param noise the noise level to set
      */
     public void setNoise(double noise) {
         this.noise = noise;
     }
 }