package de.fhfrankfurt.viatrix.filter.model;

/**
 * Data Transfer Object (DTO) encapsulating the criteria required to build a single filter.
 * <p>
 * This class combines a specific metric (type), a logical operation (operator),
 * and a comparison value to define a filtering rule used within the simulation engine.
 * </p>
 */
public class FilterRequest {

    /** The specific attribute or category being filtered (e.g., Speed, Distance). */
    private FilterType type;

    /** The logical comparison operator to apply (e.g., EQUALS, GREATER_THAN). */
    private FilterOperator operator;

    /** The target value used for the comparison. */
    private Object value;

    /**
     * Constructs a new FilterRequest with the specified parameters.
     *
     * @param type     The {@link FilterType} representing the category of the filter.
     * @param operator The {@link FilterOperator} representing the comparison logic.
     * @param value    The target value against which the data will be compared.
     */
    public FilterRequest(FilterType type, FilterOperator operator, Object value) {
        this.type = type;
        this.operator = operator;
        this.value = value;
    }

    /**
     * Gets the current filter type.
     * * @return the {@link FilterType} currently assigned to this request.
     */
    public FilterType getType() {
        return type;
    }

    /** * Sets the category of the filter.
     * * @param type the {@link FilterType} to set.
     */
    public void setType(FilterType type) {
        this.type = type;
    }

    /** * Gets the logical operator used for this filter.
     * * @return the {@link FilterOperator} currently assigned to this request.
     */
    public FilterOperator getOperator() {
        return operator;
    }

    /** * Sets the comparison logic for the filter.
     * * @param operator the {@link FilterOperator} to set.
     */
    public void setOperator(FilterOperator operator) {
        this.operator = operator;
    }

    /** * Gets the target value used for comparison.
     * * @return the comparison value as an {@link Object}.
     */
    public Object getValue() {
        return value;
    }

    /** * Sets the target value for the comparison.
     * * @param value the comparison value to set.
     */
    public void setValue(Object value) {
        this.value = value;
    }
}