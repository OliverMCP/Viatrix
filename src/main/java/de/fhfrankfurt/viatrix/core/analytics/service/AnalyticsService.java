package de.fhfrankfurt.viatrix.core.analytics.service;

import de.fhfrankfurt.viatrix.core.models.Vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import java.util.List;
import java.util.logging.Logger;

public class AnalyticsService {

    private static final Logger log = Logger.getLogger(AnalyticsService.class.getName());
    private final StatisticsCalculator calculator = new StatisticsCalculator();

    public AnalyticsResult calculateAnalytics(List<VehicleDTO> vehicles) {

        log.info("Calculating analytics for " + (vehicles != null ? vehicles.size() : 0) + " vehicles...");

        return calculator.calculateVehicleStats(vehicles);
    }

    public AnalyticsResult calculateCurrentSimulationAnalytics() {

        List<VehicleDTO> vehicles =
                SimulationManager.getInstance().getSimulationState().getVehicles();

        log.info("Calculating analytics for current simulation state.");
        return calculateAnalytics(vehicles);
    }
}