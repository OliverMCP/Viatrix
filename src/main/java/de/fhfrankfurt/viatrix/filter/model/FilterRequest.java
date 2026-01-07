package de.fhfrankfurt.viatrix.filter.model;

public class FilterRequest {
    private FilterType type;
    private FilterOperator operator;
    private Object value;

    public FilterRequest(FilterType type, FilterOperator operator, Object value) {
        this.type = type;
        this.operator = operator;
        this.value = value;
    }

    public FilterType getType() {
        return type;
    }

    public void setType(FilterType type) {
        this.type = type;
    }

    public FilterOperator getOperator() {
        return operator;
    }

    public void setOperator(FilterOperator operator) {
        this.operator = operator;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }
}
