package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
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
    private SimulationManager manager;

    /**
     * Initializes the controller class.
     * This method is automatically called after the fxml file has been loaded.
     *
     */
    @FXML
    public void initialize() {
        // Initialization code here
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

}
