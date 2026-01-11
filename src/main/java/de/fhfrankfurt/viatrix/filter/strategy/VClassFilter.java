package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for filtering vehicles based on their vehicle class (VClass).
 * * <p>This strategy evaluates the {@link VehicleDTO} objects by comparing their
 * specific vehicle class against a target value using equality or inequality
 * based on the provided operator.</p>
 */
public class VClassFilter implements FilterStrategy {

    /**
     * Builds a {@link Predicate} to filter vehicles by their class.
     *
     * @param operator The {@link FilterOperator} determining the comparison logic
     * (e.g., "==" for inclusion, anything else for exclusion).
     * @param vClass   The target vehicle class string (e.g., "passenger", "bus", "truck")
     * to compare against.
     * @return A predicate that returns {@code true} if the vehicle matches the
     * filter criteria, {@code false} otherwise.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object vClass) {
        return operator.getValue().equals("==")
                ? vehicleDTO -> vehicleDTO.getVehicleType().getVClass().equals(vClass)
                : vehicleDTO -> !vehicleDTO.getVehicleType().getVClass().equals(vClass);
    }
}