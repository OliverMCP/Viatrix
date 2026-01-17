package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Filter strategy implementation for filtering vehicles based on their lane (String).
 * * <p>This strategy evaluates the {@link VehicleDTO} objects by comparing their
 * specific lane against a target value using equality or inequality
 * based on the provided {@link FilterOperator}.</p>
 */
public class LaneFilter implements FilterStrategy {

    /**
     * Builds a filter {@link Predicate} for vehicle lanes.
     * Validates that the input value is a String before processing.
     * Supports "==" for equality and "!=" for inequality.
     *
     * @param operator The {@link FilterOperator} determining the comparison logic
     * @param lane    The Java {@link String} to compare against.
     * @return A {@link Predicate} for lane comparison.
     * @throws IllegalArgumentException if the lane object is not an instance of String.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object lane) {
        if (!(lane instanceof String laneStr)) {
            throw new IllegalArgumentException("Error: wrong parameter. " +
                    "Variable lane should be an instance of type String!");
        }
        return operator.equals(FilterOperator.IS)
                ? vehicleDTO -> Objects.equals(vehicleDTO.getLaneId(), laneStr)
                : vehicleDTO -> !Objects.equals(vehicleDTO.getLaneId(), laneStr);
    }
}
