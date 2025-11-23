package de.fhfrankfurt.viatrix.core.models.vehicle;

 import de.tudresden.sumo.objects.SumoColor;

 /**
  * This class is a static factory that creates a `VehicleType` based on the `VehicleClass` value.
  *
  * <p>The factory is used when creating a new vehicle to specify the parameters of `VehicleType`
  * based on the `VehicleClass`. These parameters can be modified later if needed.</p>
  *
  * <p>Default parameters include:</p>
  * <ul>
  *   <li>Color: White (255, 255, 255, 0)</li>
  *   <li>Acceleration: 2.6 m/s^2</li>
  *   <li>Deceleration: 4.5 m/s^2</li>
  *   <li>Driver imperfection factor (sigma): 0.5</li>
  *   <li>Reaction time (tau): 1.0 seconds</li>
  * </ul>
  *
  * <p>Vehicle-specific parameters such as length and maximum speed are determined based on the
  * `VehicleClass`.</p>
  *
  * <p>Example usage:</p>
  * <pre>
  * VehicleType busType = VehicleTypeFactory.createVehicleType(VehicleClass.BUS);
  * </pre>
  *
  * @author Oliver
  */
 public class VehicleTypeFactory {

     /*
     TODO: (Optional)
     - Make Vehicle Presets with ENUMS.
     - Maybe rewrite this Static Factory to create
       complete VehicleDTO's by specifying a Preset.
       This way we can easily create Vehicles which
       have many parameters.
      */

     /**
      * Creates a `VehicleType` instance based on the specified `VehicleClass`.
      *
      * <p>The method initializes default parameters for all vehicle types and then
      * sets specific parameters based on the provided `VehicleClass`.</p>
      *
      * @param vClass The `VehicleClass` used to determine the vehicle type parameters.
      * @return A `VehicleType` instance with the appropriate parameters.
      */
     public static VehicleType createVehicleType(VehicleClass vClass) {
         VehicleType vehicle = new VehicleType();
         // vClass-independent parameters
         vehicle.setColor(new SumoColor(255, 255, 255, 0))
                 .setAccel(2.6)
                 .setDecel(4.5)
                 .setSigma(0.5)  // Driver imperfection factor (0 = perfect, 1 = highly imperfect)
                 .setTau(1.0);   // Minimum reaction time of a driver

         // vClass-dependent parameters
         switch (vClass) {
             case BUS -> {
                 vehicle.setLength(12.0).setMaxSpeed(27.8);
             }
             case TRUCK -> {
                 vehicle.setLength(7.10).setMaxSpeed(36.11);
             }
             case COACH -> {
                 vehicle.setLength(14.0).setMaxSpeed(27.8);
             }
             case DELIVERY -> {
                 vehicle.setLength(6.5).setMaxSpeed(55.56);
             }
             default -> {
                 vehicle.setLength(5.0).setMaxSpeed(55.56);
             }
         }
         return vehicle;
     }
 }