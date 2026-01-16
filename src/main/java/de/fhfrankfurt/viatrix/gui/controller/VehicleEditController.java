package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleClass;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleType;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for editing vehicle properties inside the simulation.
 */
public class VehicleEditController {
    private final Logger logger = Logger.getLogger(this.getClass().getName());
    @FXML
    private TableView<VehicleDTO> vehicleTableView;

    @FXML
    private TableColumn<VehicleDTO, String> tableColumnID,
            tableColumnLane,
            tableColumnPosX,
            tableColumnPosY,
            tableColumnSpeed;

    @FXML
    private ComboBox<String> comboVType;

    @FXML
    private ComboBox<VehicleClass> comboVClass;

    @FXML
    private TextField txtLength,
            txtMinGap,
            txtMaxSpeed,
            txtAccel,
            txtDecel,
            txtTau,
            txtSpeedFactor;

    @FXML
    private Slider sliderImperfection;

    @FXML
    private ColorPicker colorPicker;

    private ObservableList<VehicleDTO> vehicleData;
    private VehicleDTO selectedVehicle;
    private SimulationManager manager;
    private TraasWrapper wrapper;

    /**
     * Initializes the controller.
     * Called automatically after the FXML has been loaded.
     */
    @FXML
    public void initialize() {
        logger.info("Initializing VehicleEditController...");

        manager = SimulationManager.getInstance();
        wrapper = manager.getTraasWrapper();
        vehicleData = manager.getSimulationState().getVehicles();

        tableColumnID.setCellValueFactory(new PropertyValueFactory<>("id"));
        tableColumnLane.setCellValueFactory(cell -> cell.getValue().laneProperty());
        tableColumnPosX.setCellValueFactory(cell -> cell.getValue().xProperty());
        tableColumnPosY.setCellValueFactory(cell -> cell.getValue().yProperty());
        tableColumnSpeed.setCellValueFactory(cell -> cell.getValue().speedProperty());

        vehicleTableView.setItems(vehicleData);
        vehicleTableView.getSelectionModel()
                .selectedItemProperty()
                .addListener((_, _, newVehicle) -> {
                    selectedVehicle = newVehicle;
                    if (newVehicle != null) {
                        fillUI(newVehicle);
                    }
                });

        comboVType.setItems(FXCollections.observableArrayList(wrapper.getVehicleTypeIds()));
        comboVClass.setItems(FXCollections.observableArrayList(VehicleClass.values()));

        comboVType.setOnAction(_ -> handleVehicleTypeSelection());
    }

    /**
     * Populates all UI fields with data from the selected vehicle.
     *
     * @param vehicle the selected VehicleDTO
     */
    private void fillUI(VehicleDTO vehicle) {
        logger.info("Selected vehicle: " + vehicle.getId());

        VehicleType type = vehicle.getVehicleType();

        comboVType.setValue(type.getId());
        comboVClass.setValue(VehicleClass.fromSumoValue(type.getVClass()));
        txtLength.setText(String.valueOf(type.getLength()));
        txtMinGap.setText(String.valueOf(type.getMinGap()));
        txtMaxSpeed.setText(String.valueOf(type.getMaxSpeed()));
        txtAccel.setText(String.valueOf(type.getAccel()));
        txtDecel.setText(String.valueOf(type.getDecel()));
        txtTau.setText(String.valueOf(type.getTau()));
        txtSpeedFactor.setText(String.valueOf(type.getSpeedFactor()));
        sliderImperfection.setValue(type.getSigma());
        colorPicker.setValue(vehicle.getColor());
    }

    /**
     * Handles vehicle type selection and updates the UI accordingly.
     */
    private void handleVehicleTypeSelection() {
        String selectedTypeId = comboVType.getValue();
        if (selectedTypeId == null) return;

        VehicleType vType = wrapper.getVehicleType(selectedTypeId);
        if (vType == null) return;

        comboVType.setValue(vType.getId());
        comboVClass.setValue(VehicleClass.fromSumoValue(vType.getVClass()));
        txtLength.setText(String.valueOf(vType.getLength()));
        txtMinGap.setText(String.valueOf(vType.getMinGap()));
        txtMaxSpeed.setText(String.valueOf(vType.getMaxSpeed()));
        txtAccel.setText(String.valueOf(vType.getAccel()));
        txtDecel.setText(String.valueOf(vType.getDecel()));
        txtTau.setText(String.valueOf(vType.getTau()));
        txtSpeedFactor.setText(String.valueOf(vType.getSpeedFactor()));
        sliderImperfection.setValue(vType.getSigma());
    }

    /**
     * Updates the selected vehicle and synchronizes changes with SUMO.
     */
    @FXML
    private void onUpdateVehicleClicked() {
        if (selectedVehicle == null) {
            DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Error", "No Vehicle Selected", "Please select a vehicle first.");
            return;
        }
        logger.info("Updating Vehicle: " + selectedVehicle.getId());
        VehicleType type = selectedVehicle.getVehicleType();

        VehicleClass selectedClass = comboVClass.getValue();
        if (selectedClass != null) {
            type.setVClass(selectedClass.toSumoValue());
        }

        type.setLength(Double.parseDouble(txtLength.getText()));
        type.setMinGap(Double.parseDouble(txtMinGap.getText()));
        type.setMaxSpeed(Double.parseDouble(txtMaxSpeed.getText()));
        type.setAccel(Double.parseDouble(txtAccel.getText()));
        type.setDecel(Double.parseDouble(txtDecel.getText()));
        type.setTau(Double.parseDouble(txtTau.getText()));
        type.setSpeedFactor(Double.parseDouble(txtSpeedFactor.getText()));
        type.setSigma(sliderImperfection.getValue());

        selectedVehicle.setColor(colorPicker.getValue());
        try {
            manager.getSimulationState().getVehicle(selectedVehicle.getId()).setColor(colorPicker.getValue());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating vehicle color in simulation state: " + selectedVehicle.getId(), e);
        }
        wrapper.updateVehicleType(type);


        DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Success", "Vehicle Updated", "Successfully updated vehicle: " + selectedVehicle.getId());
    }

    /**
     * Deletes the selected vehicle from the simulation and UI.
     */
    @FXML
    private void onDeleteVehicleClicked() {
        if (selectedVehicle == null) {
            DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Error", "No Vehicle Selected", "Please select a vehicle first.");
            return;
        }
        logger.info("Deleting Vehicle: " + selectedVehicle.getId());

        try {
            String id = selectedVehicle.getId();
            wrapper.removeVehicle(selectedVehicle.getId());
            manager.getSimulationState().removeVehicle(selectedVehicle.getId());
            DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Success", "Vehicle Deleted", "Successfully deleted vehicle: " + id);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error deleting vehicle: " + selectedVehicle.getId(), e);
            DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Error", "Error deleting vehicle: " + selectedVehicle.getId(), e.getMessage());
        }

        vehicleTableView.getSelectionModel().clearSelection();
        selectedVehicle = null;
    }
}