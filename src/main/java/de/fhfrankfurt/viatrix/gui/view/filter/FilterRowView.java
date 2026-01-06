package de.fhfrankfurt.viatrix.gui.view.filter;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;
import de.fhfrankfurt.viatrix.filter.model.FilterRequest;
import de.fhfrankfurt.viatrix.filter.model.FilterType;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.security.InvalidParameterException;


public class FilterRowView extends HBox {
    private final ChoiceBox<FilterType> typeChoiceBox;
    private final ChoiceBox<FilterOperator> operatorChoiceBox;
    private Control valueControl;

    private final TraasWrapper wrapper;

    public FilterRowView() {
        this.wrapper = SimulationManager.getInstance().getTraasWrapper();

        this.typeChoiceBox = new ChoiceBox<>();
        this.operatorChoiceBox = new ChoiceBox<>();

        this.getChildren().setAll(typeChoiceBox, operatorChoiceBox);
        this.setSpacing(6);
        this.typeChoiceBox.getItems().setAll(FilterType.toList());
        this.typeChoiceBox.setOnAction(_ -> onTypeSelection());
    }

    private void onTypeSelection() {
        FilterType type = typeChoiceBox.getValue();
        operatorChoiceBox.getItems().setAll(FilterType.getOperators(type));
        switch (type) {
            case VTYPE: {
                ObservableList<String> vehicleTypes = javafx.collections.FXCollections.observableArrayList();
                vehicleTypes.addAll(wrapper.getVehicleTypeIds());
                valueControl = new ChoiceBox<>(vehicleTypes);
                break;
            }
            case VCLASS: {
                ObservableList<String> vClass = javafx.collections.FXCollections.observableArrayList();
                vClass.addAll(VehicleClass.toStringList());
                valueControl = new ChoiceBox<>(vClass);
                break;
            }
            case COLOR: {
                valueControl = new ColorPicker();
                break;
            }
            case SPEED: {
                valueControl = new TextField();
                ((TextField) valueControl).promptTextProperty().set("m/s");
                break;
            }
        }
        this.getChildren().setAll(typeChoiceBox, operatorChoiceBox, valueControl);
        operatorChoiceBox.getItems().setAll(FilterType.getOperators(type));
    }

    public FilterRequest<?> getFilterRequest() {
        // Check for invalid params first
        if (!handleUserInput()) throw new InvalidParameterException();

        // Prepare FilterRequest params
        Object value; // Can be String, Color, Integer
        FilterType type = typeChoiceBox.getValue();
        FilterOperator operator = operatorChoiceBox.getValue();

        // Cast the value
        if (valueControl instanceof ColorPicker) {
            value = ((ColorPicker) valueControl).getValue();
        } else if (valueControl instanceof ChoiceBox<?>) {
            value = ((ChoiceBox<?>) valueControl).getValue().toString();
        }
        else {
            String val = ((TextField) valueControl).getText();
            value = Integer.parseInt(val);
        }

        return new FilterRequest<>(type, operator, value);
    }

    private boolean handleUserInput() {
        // Type & Operator Validation
        if (typeChoiceBox.getValue() == null || operatorChoiceBox.getValue() == null) {
            DialogUtils.showAlert(Alert.AlertType.ERROR, "Error", "Error", "Invalid filter type or operator. Make sure all fields are initialized correctly!");
            return false;
        }
        if (valueControl instanceof ChoiceBox<?> && ((ChoiceBox<?>) valueControl).getValue().toString().isEmpty()
        || valueControl instanceof TextField && ((TextField) valueControl).getText().isEmpty()) {
            DialogUtils.showAlert(Alert.AlertType.ERROR, "Error", "Error", "Invalid filter-value. Make sure all fields are initialized correctly!");
            return false;
        }
        return true;
    }
}
