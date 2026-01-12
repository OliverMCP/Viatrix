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
    private Control valueControl;
    private final TraasWrapper wrapper;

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
            }
            case VCLASS -> valueControl = new ChoiceBox<>(VehicleClass.toObservableList());
            case COLOR -> valueControl = new ColorPicker();
            case SPEED -> {
                valueControl = new TextField();
                ((TextField) valueControl).setPromptText("m/s");
            }
        }
        this.getChildren().setAll(typeChoiceBox, operatorChoiceBox, valueControl);
    }

    /**
     * Validates input and returns a FilterRequest object.
     * Displays error alerts if mandatory fields are missing.
     * @return a valid FilterRequest or null if input is incomplete.
     */
    public FilterRequest getFilterRequest() {
        if (!validateInput()) return null;

        Object value;
        if (valueControl instanceof ColorPicker cp) {
            value = cp.getValue();
        } else if (valueControl instanceof ChoiceBox<?> cb) {
            value = cb.getValue();
        } else {
            try {
                value = Double.parseDouble(((TextField) valueControl).getText());
            } catch (NumberFormatException e) {
                DialogUtils.showAlert(Alert.AlertType.ERROR, "Invalid Input", "Speed must be a number", null);
                return null;
            }
        }

        return new FilterRequest(typeChoiceBox.getValue(), operatorChoiceBox.getValue(), value);
    }

    /**
     * Ensures all ChoiceBoxes have selections and TextFields are not empty.
     * @return true if input is valid.
     */
    private boolean validateInput() {
        if (typeChoiceBox.getValue() == null || operatorChoiceBox.getValue() == null || valueControl == null) {
            return false;
        }
        if (valueControl instanceof TextField tf && tf.getText().isEmpty()) return false;
        if (valueControl instanceof ChoiceBox<?> cb && cb.getValue() == null) return false;
        return true;
    }
}