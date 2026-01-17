package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for filtering vehicles based on x-coordinate (Double).
 * <p>This strategy evaluates the {@link VehicleDTO} objects by comparing their
 * x coordinate values against a target value using the "&lt;=" or "&gt;=" operators
 * based on the provided {@link FilterOperator}.</p>
 */
public class PositionXFilter implements FilterStrategy {

    /**
     * Builds a filter predicate for vehicle x-coordinate.
     * Validates that the input value is a Double before processing.
     * Supports the "&lt;=" or "&gt;=" operators.
     *
     * @param operator The {@link FilterOperator} (expected "&lt;=" or "&gt;=") to apply.
     * @param posX    The x-coordinate as a {@link Double}.
     * @return A {@link Predicate} for position comparison.
     * @throws IllegalArgumentException if the coordinate object is not an instance of Double.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object posX) {
        if (!(posX instanceof Double)) {
            throw new IllegalArgumentException("Error: wrong parameter. " +
                    "Variable speed should be an instance of type Double!");
        }
        return operator.equals(FilterOperator.LESS_EQUAL)
                ? vehicleDTO -> vehicleDTO.getX() <= (Double) posX
                : vehicleDTO -> vehicleDTO.getX() >= (Double) posX;
    }
}
