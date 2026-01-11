package de.fhfrankfurt.viatrix.filter.model;

import java.util.List;
import java.util.Set;

import static de.fhfrankfurt.viatrix.filter.model.FilterOperator.*;

/**
 * Enum representing the different types of filters available.
 */
public enum FilterType {
    VTYPE (Set.of(IS, IS_NOT)),
    VCLASS (Set.of(IS, IS_NOT)),
    SPEED (Set.of(LESS_EQUAL, MORE_EQUAL)),
    COLOR (Set.of(IS, IS_NOT));

    private final Set<FilterOperator> operators;

    FilterType(Set<FilterOperator> operators) {
        this.operators = operators;
    }

    /**
     * Converts all enum values to a list.
     * @return a list of FilterType values
     */
    public static List<FilterType> toList() {
        return List.of(FilterType.values());
    }

    /**
     * Gets the allowed operators for a specific FilterType.
     * @param type the filter type
     * @return a set of allowed operators
     */
    public static Set<FilterOperator> getOperators(FilterType type) {
        return type.operators;
    }
}