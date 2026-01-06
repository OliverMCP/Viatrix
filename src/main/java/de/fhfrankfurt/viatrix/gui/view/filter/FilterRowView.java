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
    private final ChoiceBox<String> typeChoiceBox;
    private final ChoiceBox<String> operatorChoiceBox;
    private Control valueControl;

    private TraasWrapper wrapper;

    public FilterRowView() {
        this.wrapper = SimulationManager.getInstance().getTraasWrapper();

        this.typeChoiceBox = new ChoiceBox<>();
        this.operatorChoiceBox = new ChoiceBox<>();

        this.getChildren().setAll(typeChoiceBox, operatorChoiceBox);
        this.setSpacing(6);
        this.typeChoiceBox.setItems(FilterType.toObservableList());
        this.typeChoiceBox.setOnAction(actionEvent -> onTypeSelection());
    }

    private void onDelete() {
        clearConstraints(this);
    }

    private void onTypeSelection() {
        String type = typeChoiceBox.getValue();
        operatorChoiceBox.setItems(FilterType.getOperators(type));
        switch (type.toLowerCase()) {
            case ("vtype"): {
                ObservableList<String> vehicleTypes = javafx.collections.FXCollections.observableArrayList();
                vehicleTypes.addAll(wrapper.getVehicleTypeIds());
                valueControl = new ChoiceBox<>(vehicleTypes);
                break;
            }
            case ("vclass"): {
                ObservableList<String> vClass = javafx.collections.FXCollections.observableArrayList();
                vClass.addAll(VehicleClass.toObservableList());
                valueControl = new ChoiceBox<>(vClass);
                break;
            }
            case ("color"): {
                valueControl = new ColorPicker();
                break;
            }
            case ("speed"): {
                valueControl = new TextField();
                ((TextField) valueControl).promptTextProperty().set("m/s");
                break;
            }
        }
        this.getChildren().setAll(typeChoiceBox, operatorChoiceBox, valueControl);
        operatorChoiceBox.setItems(FilterType.getOperators(type));
    }

    public FilterRequest<?> getFilterRequest() {
        // Check for invalid params first
        if (!handleUserInput()) throw new InvalidParameterException();

        // Prepare FilterRequest params
        Object value; // Can be String, Color, Integer
        FilterType type = FilterType.getTypeByValue(typeChoiceBox.getValue());
        FilterOperator operator = FilterOperator.getOperatorByValue(operatorChoiceBox.getValue());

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
        if (typeChoiceBox.getValue().isEmpty() || operatorChoiceBox.getValue().isEmpty()) {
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
