package de.fhfrankfurt.viatrix.core.analytics.service;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleEmissionParams;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;

import java.util.List;

/**
 * StatisticsCalculator is responsible for calculating various statistics
 * based on a list of vehicles.
 * @author Adama Ndiaye
 */
public class StatisticsCalculator {

    /**
     * Calculates vehicle statistics from a list of vehicles.
     *
     * @param vehicles the list of vehicles to analyze
     * @return the calculated analytics result
     */
    public AnalyticsResult calculateVehicleStats(List<VehicleDTO> vehicles) {
        AnalyticsResult result = new AnalyticsResult();

        if (vehicles == null || vehicles.isEmpty()) return result;

        int numberOfVehicles = 0;
        double totalCO2 = 0;
        double totalFuelConsumption = 0;
        double totalSpeed = 0;
        double totalDistance = 0;
        double avgDistance = 0;
        double avgSpeed = 0;
        double avgFuelConsumption = 0;
        double avgCO2 = 0;

        for (VehicleDTO vehicle : vehicles) {

            if (vehicle.isArrived()) {
                continue; // Skip vehicles that have already arrived
            }

            String vClassString = vehicle.getVehicleType().getVClass();
            VehicleClass vClass = VehicleClass.valueOf(vClassString.toUpperCase());
            VehicleEmissionParams params = vClass.getEmissionParams();

            double speed = vehicle.getSpeed();
            double a = vehicle.getVehicleType().getAccel(); // Using vehicle's acceleration attribute
            final double DELTA_TIME = 1; // charts are updated every second, so we use 1 second as delta time
            double distance = speed * DELTA_TIME;

            // Calculate fuel consumption using the provided formula
            // fuel_rate = α + β*v + γ*v^2 + δ*|a|*v
            double fuelRate = params.fuelBase()
                    + params.fuelSpeed() * speed
                    + params.fuelSpeedSq() * speed * speed
                    + params.fuelAccel() * Math.abs(a) * speed;

            // Fuel consumed over the delta time
            double fuelDelta = fuelRate * DELTA_TIME;

            totalSpeed += speed;
            totalFuelConsumption += fuelDelta;
            totalCO2 += fuelDelta * params.co2Factor();
            totalDistance += distance;

            numberOfVehicles++;
        }

        avgDistance = totalDistance/numberOfVehicles;
        avgSpeed = totalSpeed/numberOfVehicles;
        avgFuelConsumption = totalFuelConsumption/numberOfVehicles;
        avgCO2 = totalCO2/numberOfVehicles;

        double currentTime = 0;
        try {
            currentTime = SimulationManager.getInstance().timeProperty().get();
        } catch (Exception e) {
            e.printStackTrace(); // oder Logger nutzen
            currentTime = 0;      // fallback auf 0, wenn nicht abrufbar
        }

        // Average per vehicle for the current time
        result.addEmissionData(currentTime, totalCO2);
        result.addSpeedData(currentTime, totalSpeed / numberOfVehicles);
        result.addConsumptionData(currentTime, totalFuelConsumption);
        result.setAvgDistance(avgDistance);
        result.setAvgSpeed(avgSpeed);
        result.setAvgFuelConsumption(avgFuelConsumption);
        result.setTotalCO2(totalCO2);
        result.setTotalDistance(totalDistance);
        result.setTotalFuelConsumption(totalFuelConsumption);
        result.setAvgCO2(avgCO2);
        return result;
    }
}
