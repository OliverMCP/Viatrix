package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;
import javafx.scene.paint.Color;

import java.util.function.Predicate;

/**
 * Filter strategy implementation for filtering vehicles based on their {@link Color}.
 * <p>This strategy evaluates the {@link VehicleDTO} objects by comparing their
 * specific color against a target value using equality or inequality
 * based on the provided {@link FilterOperator}.</p>
 */
public class ColorFilter implements FilterStrategy {

    /**
     * Builds a filter {@link Predicate} for vehicle colors.
     * Validates that the input value is a Color before processing.
     * Supports "==" for equality and "!=" for inequality.
     *
     * @param operator The operator to apply.
     * @param color    The JavaFX {@link Color} to compare against.
     * @return A {@link Predicate} for color comparison.
     * @throws IllegalArgumentException if the speed object is not an instance of {@link Color}.
     */
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object color) {
        if (!(color instanceof Color)) {
            throw new IllegalArgumentException("Error: wrong parameter. " +
                    "Variable speed should be an instance of type Color!");
        }
        return operator.equals(FilterOperator.IS)
                ? vehicleDTO -> vehicleDTO.getColor().equals(color)
                : vehicleDTO -> !vehicleDTO.getColor().equals(color);
    }
}