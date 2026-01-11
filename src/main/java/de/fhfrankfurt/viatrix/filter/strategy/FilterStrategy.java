package de.fhfrankfurt.viatrix.filter.strategy;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;

import java.util.function.Predicate;

/**
 * Strategy interface for creating vehicle filters.
 * Defines the contract for building a {@link java.util.function.Predicate}
 * based on an operator and a comparison value.
 */
public interface FilterStrategy {

    /**
     * Constructs a {@link Predicate} for {@link VehicleDTO} based on the given operator and value.
     *
     * @param operator The {@link FilterOperator} defining the logical comparison.
     * @param value    The reference object to compare the vehicle's attribute against.
     * @return A {@link Predicate} that evaluates to true if the vehicle matches the criteria.
     */
    Predicate<VehicleDTO> buildFilter(FilterOperator operator, Object value);
}