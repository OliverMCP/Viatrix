package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for filtering vehicles based on their vType (String).
 * * <p>This strategy evaluates the {@link VehicleDTO} objects by comparing their
 * specific vType against a target value using equality or inequality
 * based on the provided {@link FilterOperator}.</p>
 */
public class VTypeFilter implements FilterStrategy {

    /**
     * Builds a {@link Predicate} predicate for vehicle type IDs.
     * Validates that the input value is a String before processing.
     * Supports "==" for equality and "!=" for inequality.
     *
     * @param operator The {@link FilterOperator} to apply.
     * @param vType    The type ID (String) to compare against.
     * @return A {@link Predicate} for vType comparison.
     * @throws IllegalArgumentException if the vType object is not an instance of String.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object vType) {
        if (!(vType instanceof String)) {
            throw new IllegalArgumentException("Error: wrong parameter. " +
                    "Variable vType should be an instance of type String!");
        }
        return operator.equals(FilterOperator.IS)
                ? vehicleDTO -> vehicleDTO.getVehicleType().getId().equals(vType)
                : vehicleDTO -> !vehicleDTO.getVehicleType().getId().equals(vType);
    }
}