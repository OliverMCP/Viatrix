package de.fhfrankfurt.viatrix.core.models.vehicle;

/**
 * Represents the mathematical coefficients for vehicle emission and fuel models.
 * Used for calculating instantaneous consumption based on speed and acceleration.
 * * @param fuelBase α - Constant base consumption
 * @param fuelSpeed β - Linear speed factor
 * @param fuelSpeedSq γ - Quadratic speed factor
 * @param fuelAccel δ - Acceleration factor
 * @param co2Factor Factor to convert fuel mass to CO2 mass
 */

public record VehicleEmissionParams(
        double fuelBase,     // α
        double fuelSpeed,    // β
        double fuelSpeedSq,  // γ
        double fuelAccel,    // δ
        double co2Factor     // g CO2 pro g Fuel
        ) {}
