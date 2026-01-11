package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleType;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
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
            VehicleDTO selectedVehicle = (VehicleDTO) vehicleTableView.getSelectionModel().getSelectedItem();
            if (selectedVehicle != null) {
                fillUI(selectedVehicle);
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
        txtVehicleId.setText(vehicle.getId());
        txtRouteId.setText(vehicle.getRouteId());
        txtDepart.setText(vehicle.getDepart());
        txtLength.setText(String.valueOf(vehicle.getVehicleType().getLength()));
        txtMinGap.setText(String.valueOf(vehicle.getVehicleType().getMinGap()));
        txtMaxSpeed.setText(String.valueOf(vehicle.getVehicleType().getMaxSpeed()));
        txtAccel.setText(String.valueOf(vehicle.getVehicleType()));
                sliderImperfection.setValue(vehicle.getVehicleType().getSigma());
        colorPicker.setValue(vehicle.getColor());
    }



    @FXML
    private void onUpdateVehicleClicked() {
        if (selectedVehicle == null) {
            return;
        }

        // get VehicleType from selected vehicle
        VehicleType type = selectedVehicle.getVehicleType();

        // synchronize only sumo relevant values
        SimulationManager.getInstance()
                .getTraasWrapper()
                .updateVehicleType(type);
    }

    // Delete button will write it soon i still dont understand it


}