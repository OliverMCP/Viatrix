package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Controller class for editing vehicle properties in the simulation.
 */
public class VehicleEditController {

    @FXML
    private TableColumn tableColumnID,
            tableColumnVType,
            tableColumnRoute,
            tableColumnLane,
            tableColumnLanePos,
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
        vehicleData = javafx.collections.FXCollections.observableArrayList(manager.getSimulationState().getVehicles());

        // TODO: Set up table columns and other UI components
    }



}
