package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleType;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controller class for editing vehicle properties in the simulation.
 */
public class VehicleEditController {

    @FXML
    private TableView vehicleTableView;

    @FXML
    private TableColumn<VehicleDTO, String> tableColumnID,
            tableColumnLane,
            tableColumnPosX,
            tableColumnPosY,
            tableColumnSpeed;

    @FXML
    private ComboBox comboTypeID,
            comboVClass;

    @FXML
    private ChoiceBox vTypeBox;

    @FXML
    private TextField txtVehicleId,
            txtRouteId,
            txtDepart,
            txtLength,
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

    @FXML
    private Button btnUpdateVehicle,
            btnDeleteVehicle;

    private ObservableList<VehicleDTO> vehicleData;
    private VehicleDTO selectedVehicle;
    private SimulationManager manager;

    /**
     * initializes the controller class.
     * Tthis method is automatically called after the fxml file has been loaded.
     *
     */
    @FXML
    public void initialize() {

        vehicleTableView.setOnMouseClicked(event -> {
            this.selectedVehicle = (VehicleDTO) vehicleTableView.getSelectionModel().getSelectedItem();
            if (this.selectedVehicle != null) {
                fillUI(this.selectedVehicle);
            }
        });


        manager = SimulationManager.getInstance();
        vehicleData = manager.getSimulationState().getVehicles();

        // TODO: Set up table columns and other UI components
        tableColumnID.setCellValueFactory(new PropertyValueFactory<>("id"));
        tableColumnLane.setCellValueFactory(cell -> cell.getValue().laneProperty());
        tableColumnPosX.setCellValueFactory(cell -> cell.getValue().xProperty());
        tableColumnPosY.setCellValueFactory(cell -> cell.getValue().yProperty());
        tableColumnSpeed.setCellValueFactory(cell -> cell.getValue().speedProperty());

        vehicleTableView.setItems(vehicleData);


    }

    /**
     * fills all UI fields with data from the selected vehicle
     *
     * @param vehicle selected VehicleDTO
     */
    private void fillUI(VehicleDTO vehicle) {

        VehicleType type = vehicle.getVehicleType();

        txtVehicleId.setText(vehicle.getId());
        txtRouteId.setText(vehicle.getRouteId());
        txtDepart.setText(vehicle.getDepart());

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



    @FXML
    private void onUpdateVehicleClicked() {

        if (selectedVehicle == null) {
            return;
        }

        VehicleType type = selectedVehicle.getVehicleType();

        // Read values from UI and write back to DTO
        type.setLength(Double.parseDouble(txtLength.getText()));
        type.setMinGap(Double.parseDouble(txtMinGap.getText()));
        type.setMaxSpeed(Double.parseDouble(txtMaxSpeed.getText()));
        type.setAccel(Double.parseDouble(txtAccel.getText()));
        type.setDecel(Double.parseDouble(txtDecel.getText()));
        type.setTau(Double.parseDouble(txtTau.getText()));
        type.setSpeedFactor(Double.parseDouble(txtSpeedFactor.getText()));
        type.setSigma(sliderImperfection.getValue());

        selectedVehicle.setColor(colorPicker.getValue());

        // Only after updating DTO → sync with SUMO
        SimulationManager.getInstance()
                .getTraasWrapper()
                .updateVehicleType(type);
    }


    /**
     * Delete button handler
     */
    @FXML
    private void onDeleteVehicleClicked() {

        if (selectedVehicle == null) {
            return;
        }

        try {
            SimulationManager.getInstance()
                    .getTraasWrapper()
                    .removeVehicle(selectedVehicle.getId());

            selectedVehicle = null;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}