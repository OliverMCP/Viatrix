package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for numeric speed comparisons.
 */
public class SpeedFilter implements FilterStrategy {

    /**
     * Builds a filter predicate for vehicle speed.
     * Validates that the input value is a Double before processing.
     *
     * @param operator The operator (expected "&lt;=" or "&gt;=").
     * @param speed    The speed threshold as a {@link Double}.
     * @return A predicate for speed comparison.
     * @throws IllegalArgumentException if the speed object is not an instance of Double.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object speed) {
        if (!(speed instanceof Double)) {
            throw new IllegalArgumentException("Error: wrong parameter. Variable speed should be an instance of type Double!");
        }
        return operator.getValue().equals("<=")
                ? vehicleDTO -> vehicleDTO.getSpeed() <= (Double) speed
                : vehicleDTO -> vehicleDTO.getSpeed() >= (Double) speed;
    }
}