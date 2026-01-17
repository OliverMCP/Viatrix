package de.fhfrankfurt.viatrix.core.models.vehicle;

/**
 * Represents the mathematical coefficients for vehicle emission and fuel models.
 * Used for calculating instantaneous consumption based on speed and acceleration.
 * @param fuelBase - Constant base consumption
 * @param fuelSpeed - Linear speed factor
 * @param fuelSpeedSq - Quadratic speed factor
 * @param fuelAccel - Acceleration factor
 * @param co2Factor - Factor to convert fuel mass to CO2 mass
 * Info: this record class was generated and not written manually to save time.
 */

public record VehicleEmissionParams(
        double fuelBase,     // α
        double fuelSpeed,    // β
        double fuelSpeedSq,  // γ
        double fuelAccel,    // δ
        double co2Factor     // g CO2 pro g Fuel
        ) {}
