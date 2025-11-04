package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.objects.SumoColor;

/**
 *  This class is a Static Factory that creates a VehicleType based on the VehicleClass-value.
 *  This Factory is called, when creating a new Vehicle to specify the parameters of VehicleType
 *  based on the VehicleClass.
 *  These parameters can be changed later.
 */
public class VehicleTypeFactory {

    public static VehicleType createVehicleType(VehicleClass vClass) {
        VehicleType vehicle = new VehicleType();
        // vClass independent Parameters first
        vehicle.setColor(new SumoColor(255, 255, 255, 0))
                .setAccel(2.6)
                .setDecel(4.5)
                .setSigma(0.5)  // double from 0-1 that describes the imperfection of a driver (0 = perfect)
                .setTau(1.0);   // minimum reaction time of a driver

        // vClass dependent
        switch (vClass) {
            // Edge Cases
            case BUS ->  {
                vehicle.setLength(12.0).setMaxSpeed(27.8);
            }
            case TRUCK ->   {
                vehicle.setLength(7.10).setMaxSpeed(36.11);
            }
            case COACH ->   {
                vehicle.setLength(14.0).setMaxSpeed(27.8);
            }
            case DELIVERY ->   {
                vehicle.setLength(6.5).setMaxSpeed(55.56);
            }
            // For most vClasses, we can use these Parameters as a starting point
            default ->  {
                vehicle.setLength(5.0).setMaxSpeed(55.56);
            }
        }
        return vehicle;
    }
}
