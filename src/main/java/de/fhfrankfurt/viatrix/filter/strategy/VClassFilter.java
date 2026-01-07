package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

public class VClassFilter implements FilterStrategy{
    @Override
    public Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object vClass) {
        return operator.getValue().equals("==")
                ? vehicleDTO -> vehicleDTO.getVehicleType().getVClass().equals(vClass)
                : vehicleDTO -> !vehicleDTO.getVehicleType().getVClass().equals(vClass);
    }
}
