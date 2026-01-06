package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.util.function.Predicate;

public class VClassFilter implements FilterStrategy{
    @Override
    public Predicate<VehicleDTO> buildFilter() {
        return null;
    }
}
