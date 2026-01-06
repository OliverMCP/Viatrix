package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.util.function.Predicate;

public interface FilterStrategy {

    public Predicate<VehicleDTO> buildFilter();
}
