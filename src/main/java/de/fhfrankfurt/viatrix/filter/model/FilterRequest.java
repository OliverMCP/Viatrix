package de.fhfrankfurt.viatrix.filter.model;

public class FilterRequest<T> {
    private FilterType type;
    private FilterOperator operator;
    private T value;

    public FilterRequest(FilterType type, FilterOperator operator, T value) {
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

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}
