package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import de.tudresden.sumo.objects.SumoTLSPhase;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListView;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.util.converter.IntegerStringConverter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Logger;

/**
 * Controller for editing traffic lights inside the simulation.
 * Automatically updates the UI when simulation state changes.
 */
public class EditTrafficLightController {

    private static final Logger logger = Logger.getLogger(EditTrafficLightController.class.getName());

    @FXML
    private ChoiceBox<TrafficLightDTO> tlsChoiceBox;
    @FXML
    private ListView<Integer> phaseDurationListView;
    @FXML
    private ListView<String> allPhaseListView;

    private TraasWrapper wrapper;
    private SimulationState simulationState;
    private final HashMap<String, TrafficLightDTO> trafficLightMap = new HashMap<>();
    private TrafficLightDTO selectedDTO;

    /**
     * Initializes the UI, loads important instances and sets up EventHandlers.
     */
    @FXML
    public void initialize() {
        // Set up CellFactories to make the Rows of the ListView editable
        phaseDurationListView.setCellFactory(TextFieldListCell.forListView(new IntegerStringConverter()));
        allPhaseListView.setCellFactory(TextFieldListCell.forListView());

        // Set up EventHandlers
        phaseDurationListView.setOnEditCommit(event -> {
            int index = event.getIndex();
            Integer newValue = event.getNewValue();
            phaseDurationListView.getItems().set(index, newValue);
        });

        allPhaseListView.setOnEditCommit(event -> {
            int index = event.getIndex();
            String newValue = event.getNewValue();
            allPhaseListView.getItems().set(index, newValue);
        });

        wrapper = SimulationManager.getInstance().getTraasWrapper();
        simulationState = SimulationManager.getInstance().getSimulationState();

        // Listen for changes in the simulation's traffic light list
        simulationState.getTrafficLights().addListener((ListChangeListener<TrafficLightDTO>) change -> {
            logger.info("Traffic light list changed, refreshing UI");
            Platform.runLater(this::refreshTLSChoiceBox);
        });

        // When a user selects a TLS
        tlsChoiceBox.setOnAction(_ -> {
            fillUI();
        });
    }

    /**
     * Refreshes the TLS ChoiceBox with current traffic lights from SimulationState.
     */
    private void refreshTLSChoiceBox() {
        List<TrafficLightDTO> tlsList = new ArrayList<>(simulationState.getTrafficLights());
        tlsChoiceBox.getItems().setAll(tlsList);

        // Set first item selected if available
        if (!tlsList.isEmpty()) {
            tlsChoiceBox.setValue(tlsList.get(0));
        } else {
            selectedDTO = null;
            phaseDurationListView.getItems().clear();
            allPhaseListView.getItems().clear();
            logger.warning("No traffic lights found in simulation state!");
        }
    }

    /**
     * Fills the UI with the selected TrafficLightDTO's program and phase info.
     */
    private void fillUI() {
        selectedDTO = tlsChoiceBox.getValue();
        if (selectedDTO == null) return;

        // Populate phase lists
        phaseDurationListView.getItems().clear();
        allPhaseListView.getItems().clear();

        selectedDTO.getProgram().phases.forEach(phase -> {
            phaseDurationListView.getItems().add((int) phase.duration);
            allPhaseListView.getItems().add(phase.phasedef);
        });

        logger.info("Loaded TLS: " + selectedDTO.getJunction().getId() + ", phases: " + selectedDTO.getProgram().phases.size());
    }

    /**
     * Updates the traffic light in SUMO with the values from the UI.
     */
    public void updateTLS() {
        if (selectedDTO == null) return;

        int maxEntries = Math.min(
                phaseDurationListView.getItems().size(),
                allPhaseListView.getItems().size());

        ArrayList<SumoTLSPhase> allPhases = new ArrayList<>();
        for (int i = 0; i < maxEntries; i++) {
            allPhases.add(new SumoTLSPhase(
                    phaseDurationListView.getItems().get(i),
                    allPhaseListView.getItems().get(i)
            ));
        }

        selectedDTO.getProgram().phases = allPhases;
        wrapper.updateTrafficLight(selectedDTO);
        DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Success", "Traffic light updated", "Successfully updated traffic light at junction ID: " + selectedDTO.getJunction().getId());
        logger.info("Updated TLS: " + selectedDTO.getJunction().getId());
    }

    /**
     * Skips the current phase of the selected TLS in SUMO.
     */
    public void skipTLS() {
        if (selectedDTO == null) return;
        wrapper.skipTLSPhase(selectedDTO);
        logger.info("Skipped TLS phase: " + selectedDTO.getJunction().getId());
    }

    /**
     * Removes the last phase from the ListViews, showing the phase and duration.
     */
    public void removePhase() {
        phaseDurationListView.getItems().removeLast();
        allPhaseListView.getItems().removeLast();
    }

    /**
     * Adds a new row to the ListViews.
     */
    public void addPhase() {
        SumoTLSPhase phaseCopy = selectedDTO.getProgram().phases.getLast();
        phaseDurationListView.getItems().add((int) phaseCopy.duration);
        allPhaseListView.getItems().add(phaseCopy.phasedef);
    }

}
