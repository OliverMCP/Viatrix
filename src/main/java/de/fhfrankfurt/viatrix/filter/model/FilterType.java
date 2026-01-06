package de.fhfrankfurt.viatrix.filter.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public enum FilterType {
    VTYPE ("vType", List.of("==", "!=")),
    VCLASS ("vClass", List.of("==", "!=")),
    SPEED ("Speed", List.of("<=", ">=")),
    COLOR ("Color", List.of("==", "!="));

    private final String value;
    private final List<String> operators;

    FilterType(String value, List<String> operators) {
        this.value = value;
        this.operators = operators;
    }

    public static FilterType getTypeByValue(String value) {
        return switch (value.toLowerCase()) {
            case ("vtype") -> VTYPE;
            case ("vclass") -> VCLASS;
            case ("speed") -> SPEED;
            case ("color") -> COLOR;
            default -> null;
        };
    }

    public static ObservableList<String> toObservableList() {
        ObservableList<String> values = FXCollections.observableArrayList();
        for (FilterType type : FilterType.values()) {
            values.add(type.value);
        }
        return values;
    }

    public static ObservableList<String> getOperators(String type) {
        ObservableList<String> operators = FXCollections.observableArrayList();
        FilterType selectedType = getTypeByValue(type);
        if (selectedType == null) return null;
        operators.addAll(selectedType.operators);
        return operators;
    }
}
