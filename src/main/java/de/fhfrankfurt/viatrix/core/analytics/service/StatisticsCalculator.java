package de.fhfrankfurt.viatrix.core.analytics.service;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleStats;

import java.util.List;

/**
 * StatisticsCalculator is responsible for calculating various statistics
 * based on a list of vehicles.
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

        if (vehicles == null || vehicles.isEmpty()) {
            return result;
        }

        int n = vehicles.size();

        double totalDistance = 0;
        double totalSpeed = 0;
        double totalAccel = 0;
        double totalDecel = 0;
        double totalSpeedDeviation = 0;

        int stoppedCount = 0;

        double totalFuel = 0;
        double totalElectricity = 0;

        double totalCO2 = 0, totalCO = 0, totalHC = 0, totalNOx = 0, totalPMx = 0;
        double totalNoise = 0;

        for (VehicleDTO v : vehicles) {

            VehicleStats s = v.getStats();
            if (s == null) continue;  // safety

            totalDistance += s.getDistance();
            totalSpeed += v.getSpeed();

            totalAccel += s.getAcceleration();
            totalDecel += s.getDecel();
            totalSpeedDeviation += s.getSpeedDeviation();

            if (v.getSpeed() == 0) stoppedCount++;

            totalFuel += s.getFuelConsumption();
            totalElectricity += s.getElectricityConsumption();

            totalCO2 += s.getCO2();
            totalCO += s.getCO();
            totalHC += s.getHC();
            totalNOx += s.getNOx();
            totalPMx += s.getPMx();

            totalNoise += s.getNoise();
            totalDistance += s.getDistance();
            totalSpeed += v.getSpeed();

            // Accel / Decel
            if (v.getSpeed() > 0) {
                totalAccel += v.getSpeed();
            } else {
                totalDecel += Math.abs(v.getSpeed());
            }

            // Speed deviation example
            totalSpeedDeviation += Math.abs(v.getSpeed() - (totalSpeed / n));

            // Stopped?
            if (v.getSpeed() == 0) stoppedCount++;

            // Fake values (SUMO provides these normally)
            totalFuel += 0.5;
            totalElectricity += 0.1;

            totalCO2 += 1.0;
            totalCO += 0.4;
            totalHC += 0.1;
            totalNOx += 0.2;
            totalPMx += 0.05;

            totalNoise += 40 + v.getSpeed();
        }

        // SET VALUES IN RESULT
        result.setTotalDistance(totalDistance);
        result.setAvgDistance(totalDistance / n);

        result.setAvgSpeed(totalSpeed / n);
        result.setAvgAcceleration(totalAccel / n);
        result.setAvgDeceleration(totalDecel / n);
        result.setAvgSpeedDeviation(totalSpeedDeviation / n);

        result.setStoppedCount(stoppedCount);

        result.setTotalFuelConsumption(totalFuel);
        result.setAvgFuelConsumption(totalFuel / n);

        result.setTotalElectricityConsumption(totalElectricity);
        result.setAvgElectricityConsumption(totalElectricity / n);

        result.setTotalCO2(totalCO2);
        result.setAvgCO2(totalCO2 / n);

        result.setTotalCO(totalCO);
        result.setAvgCO(totalCO / n);

        result.setTotalHC(totalHC);
        result.setAvgHC(totalHC / n);

        result.setTotalNOx(totalNOx);
        result.setAvgNOx(totalNOx / n);

        result.setTotalPMx(totalPMx);
        result.setAvgPMx(totalPMx / n);

        result.setAvgNoise(totalNoise / n);

        return result;
    }
}
