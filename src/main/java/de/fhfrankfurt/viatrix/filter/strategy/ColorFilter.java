package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;
import javafx.scene.paint.Color;

import java.util.function.Predicate;

public class ColorFilter implements FilterStrategy {

    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object color) {
        return operator.getValue().equals("==")
                ? vehicleDTO -> vehicleDTO.getColor().equals(color)
                : vehicleDTO -> !vehicleDTO.getColor().equals(color);
    }
}
