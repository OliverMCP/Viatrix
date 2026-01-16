package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for filtering vehicles based on their speed (Double).
 * <p>This strategy evaluates the {@link VehicleDTO} objects by comparing their
 * speed values against a target value using the "&lt;=" or "&gt;=" operators
 * based on the provided {@link FilterOperator}.</p>
 */
public class SpeedFilter implements FilterStrategy {

    /**
     * Builds a filter predicate for vehicle speed.
     * Validates that the input value is a Double before processing.
     * Supports the "&lt;=" or "&gt;=" operators.
     *
     * @param operator The {@link FilterOperator} (expected "&lt;=" or "&gt;=") to apply.
     * @param speed    The speed threshold as a {@link Double}.
     * @return A {@link Predicate} for speed comparison.
     * @throws IllegalArgumentException if the speed object is not an instance of Double.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object speed) {
        if (!(speed instanceof Double)) {
            throw new IllegalArgumentException("Error: wrong parameter. " +
                    "Variable speed should be an instance of type Double!");
        }
        return operator.equals(FilterOperator.LESS_EQUAL)
                ? vehicleDTO -> vehicleDTO.getSpeed() <= (Double) speed
                : vehicleDTO -> vehicleDTO.getSpeed() >= (Double) speed;
    }
}