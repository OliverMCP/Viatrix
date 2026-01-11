package de.fhfrankfurt.viatrix.filter.model;

/**
 * DTO (Data Transfer Object) encapsulating the data required to build a single filter.
 */
public class FilterRequest {
    private FilterType type;
    private FilterOperator operator;
    private Object value;

    /**
     * Constructor for FilterRequest.
     * @param type The category of the filter.
     * @param operator The comparison logic.
     * @param value The target value.
     */
    public FilterRequest(FilterType type, FilterOperator operator, Object value) {
        this.type = type;
        this.operator = operator;
        this.value = value;
    }

    /** @return the filter type */
    public FilterType getType() { return type; }

    /** @param type the filter type to set */
    public void setType(FilterType type) { this.type = type; }

    /** @return the filter operator */
    public FilterOperator getOperator() { return operator; }

    /** @param operator the filter operator to set */
    public void setOperator(FilterOperator operator) { this.operator = operator; }

    /** @return the comparison value */
    public Object getValue() { return value; }

    /** @param value the comparison value to set */
    public void setValue(Object value) { this.value = value; }
}