package de.fhfrankfurt.viatrix.gui.view.filter;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.filter.model.FilterOperator;
import de.fhfrankfurt.viatrix.filter.model.FilterRequest;
import de.fhfrankfurt.viatrix.filter.model.FilterType;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

/**
 * An individual row in the filter UI representing a single criteria (e.g., Speed &lt;= 50).
 */
public class FilterRowView extends HBox {
    private final ChoiceBox<FilterType> typeChoiceBox;
    private final ChoiceBox<FilterOperator> operatorChoiceBox;
    private final TraasWrapper wrapper;
    private Control valueControl;
    private FilterType selectedType;

    /**
     * Initializes the FilterRowView and sets up the Type selection listener.
     */
    public FilterRowView() {
        this.wrapper = SimulationManager.getInstance().getTraasWrapper();
        this.typeChoiceBox = new ChoiceBox<>();
        this.operatorChoiceBox = new ChoiceBox<>();

        this.setSpacing(10);
        this.typeChoiceBox.getItems().setAll(FilterType.toList());
        this.typeChoiceBox.setOnAction(_ -> onTypeSelection());

        this.getChildren().setAll(typeChoiceBox, operatorChoiceBox);
    }

    /**
     * Dynamically updates the Operator ChoiceBox and Value input field based on the selected FilterType.
     */
    private void onTypeSelection() {
        FilterType type = typeChoiceBox.getValue();
        if (type == null) return;

        operatorChoiceBox.getItems().setAll(FilterType.getOperators(type));

        // Logical branching for different value input types
        switch (type) {
            case VTYPE -> {
                ObservableList<String> vehicleTypes = FXCollections.observableArrayList(wrapper.getVehicleTypeIds());
                valueControl = new ChoiceBox<>(vehicleTypes);
                selectedType = FilterType.VTYPE;
            }
            case VCLASS -> {
                valueControl = new ChoiceBox<>(VehicleClass.toObservableList());
                selectedType = FilterType.VCLASS;
            }
            case COLOR -> {
                valueControl = new ColorPicker();
                selectedType = FilterType.COLOR;
            }
            case LANE ->  {
                valueControl = new TextField();
                ((TextField) valueControl).setPromptText("e.g., lane_1");
                selectedType = FilterType.LANE;
            }
            case POS_X -> {
                valueControl = new TextField();
                ((TextField) valueControl).setPromptText("meters");
                selectedType = FilterType.POS_X;
            }
            case POS_Y -> {
                valueControl = new TextField();
                ((TextField) valueControl).setPromptText("meters");
                selectedType = FilterType.POS_Y;
            }
            case SPEED -> {
                valueControl = new TextField();
                ((TextField) valueControl).setPromptText("m/s");
                selectedType = FilterType.SPEED;
            }
        }
        this.getChildren().setAll(typeChoiceBox, operatorChoiceBox, valueControl);
    }

    /**
     * Validates input and returns a FilterRequest object.
     * Displays error alerts if mandatory fields are missing.
     *
     * @return a valid FilterRequest or null if input is incomplete.
     */
    public FilterRequest getFilterRequest() {
        // Validate all inputs before creating the FilterRequest
        if (!validateInput()) return null;

        Object value = getValue();

//        if (valueControl instanceof ColorPicker cp) {
//            value = cp.getValue();
//        } else if (valueControl instanceof ChoiceBox<?> cb) {
//            value = cb.getValue();
//        } else {
//            try {
//                value = Double.parseDouble(((TextField) valueControl).getText());
//            } catch (NumberFormatException e) {
//                DialogUtils.showAlert(Alert.AlertType.ERROR, "Invalid Input", "Speed must be a number", null);
//                return null;
//            }
//        }

        return new FilterRequest(typeChoiceBox.getValue(), operatorChoiceBox.getValue(), value);
    }

    private Object getValue() {
        Object value;
        switch (selectedType) {
            case VTYPE, VCLASS -> {
                ChoiceBox<?> cb = (ChoiceBox<?>) valueControl;
                value = cb.getValue();
            }
            case LANE -> {
                TextField tf = (TextField) valueControl;
                value = tf.getText();
            }
            case COLOR -> {
                ColorPicker cp = (ColorPicker) valueControl;
                value = cp.getValue();
            }
            case SPEED, POS_X, POS_Y -> {
                TextField tf = (TextField) valueControl;
                value = Double.parseDouble(tf.getText());
            }
            default -> value = null; // Placeholder, will be set below
        }
        return value;
    }

    /**
     * Ensures all ChoiceBoxes have selections and TextFields are not empty.
     *
     * @return true if input is valid.
     */
    private boolean validateInput() {
        if (selectedType == null || typeChoiceBox.getValue() == null) {
            DialogUtils.showAlert(Alert.AlertType.ERROR, "Incomplete Input", "Please select a filter type.", null);
            return false;
        }

        if (operatorChoiceBox.getValue() == null) {
            DialogUtils.showAlert(Alert.AlertType.ERROR, "Incomplete Input", "Please select a filter operator.", null);
            return false;
        }

        switch (selectedType) {
            case VTYPE, VCLASS -> {
                if (valueControl instanceof ChoiceBox<?> cb && cb.getValue() == null) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Incomplete Input", "Please select a value.", null);
                    return false;
                }
            }
            case COLOR -> {
                if (valueControl instanceof ColorPicker cp && cp.getValue() == null) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Incomplete Input", "Please select a color.", null);
                    return false;
                }
            }
            case LANE -> {
                if (valueControl instanceof TextField tf && tf.getText().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Incomplete Input", "Please enter a lane ID.", null);
                    return false;
                }
            }
            case SPEED, POS_X, POS_Y -> {
                if (valueControl instanceof TextField tf && tf.getText().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Incomplete Input", "Please enter a numeric value.", null);
                    return false;
                }
                try {
                    assert valueControl instanceof TextField;
                    Double.parseDouble(((TextField) valueControl).getText());
                } catch (NumberFormatException e) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Invalid Input", "Speed must be a valid number.", null);
                    return false;
                }
            }
            default -> {
                DialogUtils.showAlert(Alert.AlertType.ERROR, "Incomplete Input", "Please complete all fields.", null);
                return false;
            }
        }
        return true;

//        if (typeChoiceBox.getValue() == null || operatorChoiceBox.getValue() == null || valueControl == null) {
//            return false;
//        }
//        if (valueControl instanceof TextField tf && tf.getText().isEmpty()) return false;
//        if (valueControl instanceof ChoiceBox<?> cb && cb.getValue() == null) return false;
//        return true;
    }
}