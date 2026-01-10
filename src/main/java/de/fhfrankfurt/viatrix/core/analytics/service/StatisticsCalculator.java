package de.fhfrankfurt.viatrix.core.analytics.service;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleStats;

import java.util.List;

/**
 * @author Adama Ndiaye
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
        int stoppedCount = 0;

        double totalFuel = 0;
        double totalElectricity = 0;

        double totalCO2 = 0, totalCO = 0, totalHC = 0, totalNOx = 0, totalPMx = 0;
        double totalNoise = 0;

        for (VehicleDTO v : vehicles) {

            if (v == null || v.getStats() == null) {
                continue;
            }

            VehicleStats s = v.getStats();
            double speed = v.getSpeed();

            totalDistance += s.getDistance();
            totalSpeed += speed;

            if (speed == 0) {
                stoppedCount++;
            }

            totalFuel += s.getFuelConsumption();
            totalElectricity += s.getElectricityConsumption();

            totalCO2 += s.getCO2();
            totalCO += s.getCO();
            totalHC += s.getHC();
            totalNOx += s.getNOx();
            totalPMx += s.getPMx();

            totalNoise += s.getNoise();
        }

        // ---- SET VALUES IN RESULT ----

        result.setTotalDistance(totalDistance);
        result.setAvgDistance(totalDistance / n);

        result.setAvgSpeed(totalSpeed / n);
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