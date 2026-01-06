package de.fhfrankfurt.viatrix.filter.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public enum FilterOperator {
    IS ("=="),
    IS_NOT ("!="),
    LESS_EQUAL ("<="),
    MORE_EQUAL (">=");

    private final String value;

    FilterOperator(String value) {
        this.value = value;
    }

    public static FilterOperator getOperatorByValue(String value) {
        return switch (value) {
            case ("==") -> IS;
            case ("!=") -> IS_NOT;
            case ("<=") -> LESS_EQUAL;
            case (">=") -> MORE_EQUAL;
            default -> null;
        };
    }

    public static ObservableList<String> toObservableList() {
        ObservableList<String> values = FXCollections.observableArrayList();
        for (FilterOperator operator : FilterOperator.values()) {
            values.add(operator.value);
        }
        return values;
    }
}
