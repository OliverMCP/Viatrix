package de.fhfrankfurt.viatrix.core.analytics.service;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.util.List;
import java.util.logging.Logger;

/**
 * AnalyticsService is responsible for calculating analytics
 * based on the current state of the simulation or a provided list of vehicles.
 */
public class AnalyticsService {

    // Logger for logging analytics operations
    private static final Logger log = Logger.getLogger(AnalyticsService.class.getName());
    private final StatisticsCalculator calculator = new StatisticsCalculator();

    /**
     * Constructs an AnalyticsService instance.
     * AnalyticsService is responsible for calculating analytics
     * based on the current state of the simulation or a provided list of vehicles.
     *
     */
    public AnalyticsService() {
        // Default constructor
    }

    /**
     * Calculates analytics for a given list of vehicles.
     *
     * @param vehicles the list of vehicles to analyze
     * @return the analytics result
     */
    public AnalyticsResult calculateAnalytics(List<VehicleDTO> vehicles) {

        log.fine("Calculating analytics for " + (vehicles != null ? vehicles.size() : 0) + " vehicles...");

        return calculator.calculateVehicleStats(vehicles);
    }
}