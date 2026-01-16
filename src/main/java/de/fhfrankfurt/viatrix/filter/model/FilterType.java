package de.fhfrankfurt.viatrix.filter.model;

import java.util.List;
import java.util.Set;

import static de.fhfrankfurt.viatrix.filter.model.FilterOperator.*;

/**
 * Enum representing the different types of filters available within the simulation.
 * <p>
 * Each FilterType defines a specific vehicle attribute that can be filtered and
 * maintains a set of {@link FilterOperator}s that are logically valid for that attribute.
 * </p>
 */
public enum FilterType {

    /**
     * Filter based on the vehicle type identifier (e.g., "passenger", "bus").
     * Supports equality and inequality comparisons.
     */
    VTYPE(Set.of(IS, IS_NOT)),

    /**
     * Filter based on the vehicle class (e.g., "slow", "emergency").
     * Supports equality and inequality comparisons.
     */
    VCLASS(Set.of(IS, IS_NOT)),

    /**
     * Filter based on the current speed of the vehicle.
     * Supports range-based comparisons (less than or equal, more than or equal).
     */
    SPEED(Set.of(LESS_EQUAL, MORE_EQUAL)),

    /**
     * Filter based on the visual color of the vehicle.
     * Supports equality and inequality comparisons.
     */
    COLOR(Set.of(IS, IS_NOT)),

    /**
     * Filter based on the current lane of the vehicle.
     * Supports equality and inequality comparisons.
     */
    LANE(Set.of(IS, IS_NOT)),

    /**
     * Filter based on the x-position of the vehicle.
     * Supports range-based comparisons (less than or equal, more than or equal).
     */
    POS_X(Set.of(LESS_EQUAL, MORE_EQUAL)),

    /**
     * Filter based on the y-position of the vehicle.
     * Supports range-based comparisons (less than or equal, more than or equal).
     */
    POS_Y(Set.of(LESS_EQUAL, MORE_EQUAL));

    /** The set of logical operators permitted for this specific filter type. */
    private final Set<FilterOperator> operators;

    /**
     * Internal constructor to associate a filter type with its valid operators.
     * * @param operators The set of {@link FilterOperator} allowed for this type.
     */
    FilterType(Set<FilterOperator> operators) {
        this.operators = operators;
    }

    /**
     * Converts all available {@code FilterType} enum values into a {@link List}.
     * This is useful for populating UI selection components like dropdowns.
     * * @return A list containing all constants of this enum type.
     */
    public static List<FilterType> toList() {
        return List.of(FilterType.values());
    }

    /**
     * Retrieves the set of allowed logical operators for a specific {@code FilterType}.
     * * @param type The {@link FilterType} to query.
     * @return A {@link Set} of {@link FilterOperator}s valid for the given type.
     */
    public static Set<FilterOperator> getOperators(FilterType type) {
        return type.operators;
    }
}