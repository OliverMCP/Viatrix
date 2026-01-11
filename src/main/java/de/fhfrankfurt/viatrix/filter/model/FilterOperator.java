package de.fhfrankfurt.viatrix.filter.model;

/**
 * Enum representing logical comparison operators used in filtering logic.
 */
public enum FilterOperator {
    IS ("=="),
    IS_NOT ("!="),
    LESS_EQUAL ("<="),
    MORE_EQUAL (">=");

    private final String value;

    FilterOperator(String value) {
        this.value = value;
    }

    /**
     * Gets the string representation of the operator (e.g., "==").
     * @return The operator string.
     */
    public String getValue() {
        return value;
    }
}