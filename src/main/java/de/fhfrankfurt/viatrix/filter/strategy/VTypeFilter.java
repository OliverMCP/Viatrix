package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

public class VTypeFilter implements FilterStrategy{

    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object vType) {
        return operator.getValue().equals("==")
                ? vehicleDTO -> vehicleDTO.getVehicleType().getId().equals(vType) // operator == "<="
                : vehicleDTO -> !vehicleDTO.getVehicleType().getId().equals(vType); // operator == ">="
    }
}
