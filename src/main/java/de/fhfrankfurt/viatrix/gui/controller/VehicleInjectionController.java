package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleType;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for the Vehicle Injection UI.
 * Handles user input for injecting vehicles into the simulation.
 */
public class VehicleInjectionController {

    private final Logger logger = Logger.getLogger(VehicleInjectionController.class.getName());

    @FXML
    private TextField txtVehicleId,
            txtDepart,
            txtLength,
            txtMinGap,
            txtMaxSpeed,
            txtAccel,
            txtDecel,
            txtTau,
            txtSpeedFactor,
            txtAmountOfVehicles;

    @FXML
    private ComboBox<String> comboVType,
            comboVClass;

    @FXML
    private ChoiceBox<String> choiceRouteId;

    @FXML
    private ColorPicker colorPicker;

    @FXML
    private Slider sliderImperfection;

    @FXML
    private Button btnInjectVehicle;

    // Important simulation components
    private SimulationManager manager;
    private SimulationState state;
    private TraasWrapper wrapper;

    /**
     * Initializes the controller after the FXML elements have been loaded.
     * Sets up the choice boxes and event handlers.
     *
     */
    @FXML
    public void initialize() {
        // Initialization code here
        manager = SimulationManager.getInstance();
        state = manager.getSimulationState();
        wrapper = manager.getTraasWrapper();

        ObservableList<String> routeIds = javafx.collections.FXCollections.observableArrayList();
        routeIds.addAll(wrapper.getRouteIds());
        routeIds.addFirst("- CREATE RANDOM ROUTE -");
        choiceRouteId.setItems(routeIds);

        ObservableList<String> vehicleTypes = javafx.collections.FXCollections.observableArrayList();
        vehicleTypes.addAll(wrapper.getVehicleTypeIds());
        comboVType.setItems(vehicleTypes);

        ObservableList<String> vehicleClasses = VehicleClass.toObservableList();
        comboVClass.setItems(vehicleClasses);
        comboVClass.setValue(vehicleClasses.getFirst());

        comboVType.addEventHandler((ActionEvent.ACTION), _ -> handleVehicleTypeSelection());
        btnInjectVehicle.addEventHandler((ActionEvent.ACTION), _ -> handleInjectVehicle());
    }

    /**
     * Handles the injection of a vehicle into the simulation when the inject button is clicked.
     *
     */
    private void handleInjectVehicle() {
        // Code to inject vehicle into the simulation
        // Check for valid connection to SUMO
        if (handleInvalidConnection()) return;

        // Check for valid vehicle ID
        if (handleInvalidVehicleId()) return;

        // Validate input fields and get vehicle ID
        if (handleInvalidArguments()) return;

        // Create new VehicleDTO and set properties
        VehicleType vType = new VehicleType()
                .setId(comboVType.getValue())
                .setVClass(comboVClass.getValue().toLowerCase())
                .setLength(Double.parseDouble(txtLength.getText()))
                .setMinGap(Double.parseDouble(txtMinGap.getText()))
                .setMaxSpeed(Double.parseDouble(txtMaxSpeed.getText()))
                .setAccel(Double.parseDouble(txtAccel.getText()))
                .setDecel(Double.parseDouble(txtDecel.getText()))
                .setTau(Double.parseDouble(txtTau.getText()))
                .setSigma(sliderImperfection.getValue())
                .setSpeedFactor(Double.parseDouble(txtSpeedFactor.getText()));

        String vehicleId = txtVehicleId.getText();
        Color vehicleColor = colorPicker.getValue();

        String routeId = choiceRouteId.getValue();
        boolean createRandomRoute = choiceRouteId.getItems().getFirst().equals(routeId);

        // If a new random route is created, the route will have the same id as the vehicle
        if (createRandomRoute) {
            routeId = vehicleId;
        }

        VehicleDTO vehicleTemplate = new VehicleDTO(vehicleId)
                .setColor(vehicleColor)
                .setRouteId(routeId)
                .setDepart(txtDepart.getText())
                .setVehicleType(vType);

        int amountOfVehicles = Integer.parseInt(txtAmountOfVehicles.getText());

        // Inject vehicles into the simulation
        try {
            for (int i = 0; i < amountOfVehicles; i++) {

                // Generate a copy with a new id
                VehicleDTO newVehicle = vehicleTemplate.setId(vehicleId).copy();

                // Assign a random route if needed and inject the vehicle
                if (createRandomRoute) {
                    newVehicle.setRouteId(vehicleId);
                    wrapper.assignNewRandomRoute(newVehicle);
                }
                else {
                    wrapper.injectVehicle(newVehicle);
                }

                wrapper.injectVehicle(newVehicle);
                state.addVehicle(newVehicle);

                // Increment vehicle id to avoid redundant ids/errors
                vehicleId = incrementVehicleId(vehicleId);
            }
            txtVehicleId.setText(vehicleId);
            DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Success!", "Vehicles Injected", amountOfVehicles + "x Vehicles has been successfully injected into the simulation.");

        }
        catch (Exception ex) {
            logger.log(Level.SEVERE, "Failed to inject vehicle: " + vehicleId, ex);
            DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Error", "Failed to inject vehicle", "An error occurred while injecting the vehicle: " + ex.getMessage());
        }
    }

    /**
     * Checks if there is a valid connection to the SUMO simulation and shows an error alert if not.
     *
     * @return true if the connection is invalid, false otherwise
     */
    private boolean handleInvalidConnection() {
        // Check if SUMO is running
        if (!wrapper.isSimulationRunning()) {
            DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Error", "SUMO is not running", "Please start the simulation before injecting vehicles.");
            return true;
        }
        return false;
    }

    /**
     * Checks if the vehicle ID is unique and shows an error alert if it is not.
     *
     * @return true if the vehicle ID is invalid (not unique), false otherwise
     */
    private boolean handleInvalidVehicleId() {
        String vehicleId = txtVehicleId.getText();
        for (VehicleDTO vehicle : state.getVehicles()) {
            if (vehicle.getId().equals(vehicleId)) {
                // Show an alert
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Error", "Vehicle ID already exists", "Please choose a unique vehicle ID.");
                return true;
            }
        }
        return false;
    }

    private void handleVehicleTypeSelection() {
        String selectedType = (String) comboVType.getValue();
        List<String> vehicleTypes = wrapper.getVehicleTypeIds();

        if (vehicleTypes.contains(selectedType)) {
            VehicleType vType = wrapper.getVehicleType(selectedType);
            if (vType != null) {
                comboVType.setValue(vType.getId());
                comboVClass.setValue(vType.getVClass().toUpperCase());
                txtLength.setText(String.valueOf(vType.getLength()));
                txtMinGap.setText(String.valueOf(vType.getMinGap()));
                txtMaxSpeed.setText(String.valueOf(vType.getMaxSpeed()));
                txtAccel.setText(String.valueOf(vType.getAccel()));
                txtDecel.setText(String.valueOf(vType.getDecel()));
                sliderImperfection.setValue(vType.getSigma());
                txtTau.setText(String.valueOf(vType.getTau()));
                txtSpeedFactor.setText(String.valueOf(vType.getSpeedFactor()));
            }
        }
    }

    /**
     * Validates input fields and shows error alerts for invalid inputs.
     *
     * @return true if any input is invalid, false otherwise
     */
    private boolean handleInvalidArguments() {

        // Check if vehicle ID is unique
        String vehicleId = txtVehicleId.getText();
        for (VehicleDTO vehicle : state.getVehicles()) {
            if (vehicle.getId().equals(vehicleId)) {
                // Show an alert
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Error", "Vehicle ID already exists", "Please choose a unique vehicle ID.");
                return true;
            }
        }

        // Validate input fields and return true if valid, false otherwise
        if (txtVehicleId.getText().isEmpty()) {
            showAlert("Error", "Invalid Input", "Vehicle ID cannot be empty.");
            return true;
        }
        if (choiceRouteId.getValue() == null) {
            showAlert("Error", "Invalid Input", "Route ID cannot be empty.");
            return true;
        }
        if (txtDepart.getText().isEmpty()) {
            showAlert("Error", "Invalid Input", "Departure time cannot be empty.");
            return true;
        }
        if (comboVType.getValue() == null) {
            showAlert("Error", "Invalid Input", "Vehicle type must be selected.");
            return true;
        }
        if (comboVClass.getValue() == null) {
            showAlert("Error", "Invalid Input", "Vehicle class must be selected.");
            return true;
        }
        if (txtLength.getText().isEmpty() || Double.parseDouble(txtLength.getText()) <= 0) {
            showAlert("Error", "Invalid Input", "Vehicle length must be a positive number.");
            return true;
        }
        if (txtMinGap.getText().isEmpty() || Double.parseDouble(txtMinGap.getText()) < 0) {
            showAlert("Error", "Invalid Input", "Minimum gap must be a non-negative number.");
            return true;
        }
        if (txtMaxSpeed.getText().isEmpty() || Double.parseDouble(txtMaxSpeed.getText()) <= 0) {
            showAlert("Error", "Invalid Input", "Maximum speed must be a positive number.");
            return true;
        }
        if (txtAccel.getText().isEmpty() || Double.parseDouble(txtAccel.getText()) <= 0) {
            showAlert("Error", "Invalid Input", "Acceleration must be a positive number.");
            return true;
        }
        if (txtDecel.getText().isEmpty() || Double.parseDouble(txtDecel.getText()) <= 0) {
            showAlert("Error", "Invalid Input", "Deceleration must be a positive number.");
            return true;
        }
        if (txtTau.getText().isEmpty() || Double.parseDouble(txtTau.getText()) <= 0) {
            showAlert("Error", "Invalid Input", "Reaction time must be a positive number.");
            return true;
        }
        if (txtSpeedFactor.getText().isEmpty() || Double.parseDouble(txtSpeedFactor.getText()) <= 0) {
            showAlert("Error", "Invalid Input", "Speed factor must be a positive number.");
            return true;
        }

        return false;
    }

    /**
     * Utility method to show alert dialogs.
     */
    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Increments the numeric suffix of a vehicle ID.
     * If the ID does not end with a number, appends '1'.
     *
     * @param baseId the base vehicle ID
     * @return the incremented vehicle ID
     */
    private String incrementVehicleId(String baseId) {
        if (baseId == null || baseId.isEmpty()) {
            return "vehicle_1";
        }
        int suffix = baseId.length() - 1;

        while (suffix >= 0 && Character.isDigit(baseId.charAt(suffix))) {
            suffix--;
        }

        String prefix = baseId.substring(0, suffix + 1);
        String numberPart = baseId.substring(suffix + 1);
        int number = numberPart.isEmpty() ? 0 : Integer.parseInt(numberPart);
        number++;

        return prefix + number;
    }
}
