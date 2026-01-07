package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

public class SpeedFilter implements FilterStrategy{

    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object speed) {
        if (!(speed instanceof Double)) {
            throw new IllegalArgumentException("Error: wrong parameter. Variable speed should be an instance of type Double!");
        }
        return operator.getValue().equals("<=")
                ? vehicleDTO -> vehicleDTO.getSpeed() <= (Double) speed // operator == "<="
                : vehicleDTO -> vehicleDTO.getSpeed() >= (Double) speed; // operator == ">="
    }
}
