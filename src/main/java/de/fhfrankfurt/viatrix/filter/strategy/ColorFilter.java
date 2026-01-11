package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;
import javafx.scene.paint.Color;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for comparing vehicle colors.
 */
public class ColorFilter implements FilterStrategy {

    /**
     * Builds a filter predicate for vehicle colors.
     *
     * @param operator The operator to apply.
     * @param color    The JavaFX {@link Color} to compare against.
     * @return A predicate for color comparison.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object color) {
        return operator.getValue().equals("==")
                ? vehicleDTO -> vehicleDTO.getColor().equals(color)
                : vehicleDTO -> !vehicleDTO.getColor().equals(color);
    }
}