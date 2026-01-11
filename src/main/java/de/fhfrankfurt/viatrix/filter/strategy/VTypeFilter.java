package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for comparing vehicle type identifiers.
 */
public class VTypeFilter implements FilterStrategy {

    /**
     * Builds a filter predicate for vehicle type IDs.
     * Supports "==" for equality and "!=" for inequality.
     *
     * @param operator The operator to apply.
     * @param vType    The type ID (String) to compare against.
     * @return A predicate for vehicle type comparison.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object vType) {
        return operator.getValue().equals("==")
                ? vehicleDTO -> vehicleDTO.getVehicleType().getId().equals(vType)
                : vehicleDTO -> !vehicleDTO.getVehicleType().getId().equals(vType);
    }
}