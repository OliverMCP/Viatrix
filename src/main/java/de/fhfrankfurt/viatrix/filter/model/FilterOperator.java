package de.fhfrankfurt.viatrix.filter.model;

/**
 * Enum representing logical comparison operators used in filtering logic.
 * <p>
 * This enum provides standard mathematical comparison operators used to evaluate
 * expressions within the Viatrix simulation filtering framework.
 * </p>
 */
public enum FilterOperator {

    /** * The equality operator. Checks if a value is exactly equal to the target. */
    IS("=="),

    /** * The inequality operator. Checks if a value is not equal to the target. */
    IS_NOT("!="),

    /** The less-than-or-equal-to operator. */
    LESS_EQUAL("<="),

    /** * The greater-than-or-equal-to operator. */
    MORE_EQUAL(">=");

    /** The internal string representation of the operator. */
    private final String value;

    /**
     * Internal constructor for the FilterOperator.
     * @param value The symbolic representation of the operator.
     */
    FilterOperator(String value) {
        this.value = value;
    }

    /**
     * Gets the string representation of the operator (e.g., "==").
     * @return The operator string used for logical comparisons.
     */
    public String getValue() {
        return value;
    }
}