package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for filtering vehicles based on their vClass (String)
 * representing the {@link VehicleClass}.
 * <p>This strategy evaluates the {@link VehicleDTO} objects by comparing their
 * specific vClass against a target value using equality or inequality
 * based on the provided {@link FilterOperator}.</p>
 */
public class VClassFilter implements FilterStrategy {

    /**
     * Builds a {@link Predicate} to filter vehicles by their class.
     * Validates that the input value is a String before processing.
     * Supports "==" for equality and "!=" for inequality.
     *
     * @param operator The {@link FilterOperator} determining the comparison logic
     * @param vClass   The target vehicle class string (e.g., "passenger", "bus", "truck") to compare against.
     * @return A {@link Predicate} for vClass comparison.
     * @throws IllegalArgumentException if the lane object is not an instance of String.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object vClass) {
        if (!(vClass instanceof String)) {
            throw new IllegalArgumentException("Error: wrong parameter. " +
                    "Variable vClass should be an instance of type String!");
        }
        return operator.equals(FilterOperator.IS)
                ? vehicleDTO -> vehicleDTO.getVehicleType().getVClass().equals(vClass)
                : vehicleDTO -> !vehicleDTO.getVehicleType().getVClass().equals(vClass);
    }
}