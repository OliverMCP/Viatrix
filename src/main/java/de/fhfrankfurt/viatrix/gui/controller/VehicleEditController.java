package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class VehicleEditController {

    @FXML
    private TableColumn tableColumnID;
    @FXML
    private TableColumn tableColumnVType;
    @FXML
    private TableColumn tableColumnRoute;
    @FXML
    private TableColumn tableColumnLane;
    @FXML
    private TableColumn tableColumnLanePos;
    @FXML
    private TableColumn tableColumnPosX;
    @FXML
    private TableColumn tableColumnPosY;
    @FXML
    private TableColumn tableColumnSpeed;


    @FXML
    private TextField txtVehicleId;
    @FXML
    private TextField txtRouteId;
    @FXML
    private TextField txtDepart;
    @FXML
    private ComboBox comboTypeID;
    @FXML
    private ComboBox comboVClass;
    @FXML
    private ChoiceBox vTypeBox;
    @FXML
    private ColorPicker colorPicker;
    @FXML
    private TextField txtLength;
    @FXML
    private TextField txtMinGap;
    @FXML
    private TextField txtMaxSpeed;
    @FXML
    private TextField txtAccel;
    @FXML
    private TextField txtDecel;
    @FXML
    private Slider sliderImperfection;
    @FXML
    private TextField txtTau;
    @FXML
    private TextField txtSpeedFactor;



    @FXML
    private Button btnUpdateVehicle;
    @FXML
    private Button btnDeleteVehicle;

    private ObservableList<VehicleDTO> vehicleData;
    private SimulationManager manager;

    public VehicleEditController() {
        vehicleData = javafx.collections.FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        // Initialization code here
        manager = SimulationManager.getInstance();
        vehicleData = javafx.collections.FXCollections.observableArrayList(manager.getSimulationState().getVehicles());

        for (VehicleDTO vehicle : vehicleData) {
            tableColumnID.setCellValueFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> vehicle.getId())));
            tableColumnVType.setCellValueFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> vehicle.getVehicleType().getId())));
            tableColumnRoute.setCellValueFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> vehicle.getRouteId())));
            tableColumnLane.setCellFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> vehicle.getLaneId())));
            tableColumnLanePos.setCellValueFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> String.valueOf(vehicle.getLanePos()))));
            tableColumnPosX.setCellValueFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> String.valueOf(vehicle.getPosition().x))));
            tableColumnPosY.setCellValueFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> String.valueOf(vehicle.getPosition().y))));
            tableColumnSpeed.setCellValueFactory(cellData -> javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> String.valueOf(vehicle.getSpeed()))));
        }
    }



}
