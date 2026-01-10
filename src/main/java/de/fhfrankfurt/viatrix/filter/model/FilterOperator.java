package de.fhfrankfurt.viatrix.filter.model;

public enum FilterOperator {
    IS ("=="),
    IS_NOT ("!="),
    LESS_EQUAL ("<="),
    MORE_EQUAL (">=");

    private final String value;

    FilterOperator(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
