package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import de.tudresden.sumo.objects.SumoTLSPhase;
import de.tudresden.sumo.objects.SumoTLSProgram;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Controller for the "Edit Traffic Light" view.
 * <p>
 * This controller allows the user to:
 * <ul>
 *   <li>Select a traffic light</li>
 *   <li>View it's signal phases</li>
 *   <li>Edit the duration and phase definition</li>
 *   <li>Send live updates to the SUMO simulation</li>
 * </ul>
 */

public class EditTrafficLightController {

    @FXML
    private ChoiceBox<String> editTLSVChoiceBox;
    @FXML
    private ListView<SumoTLSPhase> editTLSVListView;

    @FXML
    private TextField editTLSVTFDuration;

    @FXML
    private TextField editTLSVTFPhase;

    @FXML
    private Button editTLSVButtonUpdate;

    /** Wrapper for communicating with SUMO via TraCI */
    private final TraasWrapper wrapper =
            SimulationManager.getInstance().getTraasWrapper(); //Controller

    /** Mapping of traffic light IDs to their DTO representation, receiving strings as key and objects as value */
    private final HashMap<String, TrafficLightDTO> trafficLightMap = new HashMap<>();

    /** Current simulation state */
    private final SimulationState simulationState =
            SimulationManager.getInstance().getSimulationState();

    /** Index of the currently active phase in SUMO */
    private int activePhaseIndex = -1;


    public EditTrafficLightController() {  }

    /**
     * Initializes the controller after the FXML has been loaded.
     * <p>
     * Sets up listeners, binds traffic lights to the ChoiceBox,
     * and configures the phase ListView.
     */
    @FXML
    public void initialize() {
        System.out.println(">>> EditTrafficLightController initialize");
        setupListeners();
        bindTrafficLights();
        setupPhaseListView();
    }

    /**
     * Binds all traffic lights from the simulation state to the ChoiceBox.
     * <p>
     * Existing traffic lights are loaded immediately, and future additions
     * are handled via a ListChangeListener.
     */
    private void bindTrafficLights() {
        System.out.println(simulationState.getTrafficLights().size() + "Ampeln");
        // Initial laden (falls schon vorhanden)
        for (TrafficLightDTO dto : simulationState.getTrafficLights()) {
            addTrafficLight(dto);
        }

        // Reagieren auf spätere Änderungen
        simulationState.getTrafficLights().addListener(
               // (javafx.collections.ListChangeListener<TrafficLightDTO>) change -> { // testweise gestrichen
                (ListChangeListener<TrafficLightDTO>) change -> {
                    while (change.next()) {
                        if (change.wasAdded()) {
                            for (TrafficLightDTO dto : change.getAddedSubList()) {
                                addTrafficLight(dto);
                            }
                        }
                    }
                }
        );
    }

    /**
     * Adds a traffic light to the internal map and the ChoiceBox if it is not already present.
     *
     * @param dto the TrafficLightDTO to add
     */
    private void addTrafficLight(TrafficLightDTO dto) {
        String id = dto.getJunction().getId();

        if (!trafficLightMap.containsKey(id)) {
            trafficLightMap.put(id, dto);
            editTLSVChoiceBox.getItems().add(id);
            System.out.println(">>> TrafficLight added: " + id);
        }
    }

    /**
     * Sets up all UI listeners.
     * <p>
     * Reacts to traffic light selection changes and phase selection changes.
     */
    private void setupListeners() {
        editTLSVChoiceBox.getSelectionModel() //Was war ausgewählt und was ist ausgewählt
                .selectedItemProperty() //Wert kann sich ändern, wir reagieren darauf
                .addListener((obs, oldValure, newValue) -> { //Lambda-Funktion obs = die Property selbst, oldValue = Vorherige Ampel, new = neue Ampel
                    showPhases(newValue);
                });
        editTLSVListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldPhase, selectedPhase) -> {

                    if (selectedPhase == null) {
                        editTLSVTFDuration.clear();
                        editTLSVTFPhase.clear();
                        return;}

                    editTLSVTFDuration.setText(
                            String.valueOf(selectedPhase.duration)
                    );
                    editTLSVTFPhase.setText(
                            selectedPhase.phasedef
                    );
                });
    }

    /**
     * Configures the ListView to display traffic light phases
     * and visually highlight the currently active phase.
     */
    private void setupPhaseListView() {
        editTLSVListView.setCellFactory(lv -> new ListCell<SumoTLSPhase>() {
            @Override
            protected void updateItem(SumoTLSPhase phase, boolean empty) {
                super.updateItem(phase, empty);

                if (empty || phase == null) {
                    setText(null);
                    setStyle("");
                    return;}
                int index = getIndex();

                setText("[" + index + "]  Duration: " + phase.duration +
                        " | Phase: " + phase.phasedef);

                if (index == activePhaseIndex) {
                    setStyle("-fx-font-weight: bold; -fx-background-color: #cce5ff;");
                } else {
                    setStyle("");}
            }
        });
    }

    /**
     * Displays all phases of the selected traffic light.
     *
     * @param id the ID of the selected traffic light
     */
    private void showPhases(String id) {
        editTLSVListView.getItems().clear();

        if (id == null) return;

        TrafficLightDTO tls = trafficLightMap.get(id);
        SumoTLSProgram program = tls.getProgram();

        activePhaseIndex = wrapper.getActivePhaseIndex(id);

        editTLSVListView.getItems().addAll(program.phases);

    }

    @FXML
    private void onUpdatePhaseClicked() {
        //System.out.println(">>> UPDATE BUTTON CLICKED");
        System.out.println(">>> Update clicked");

        String tlId = editTLSVChoiceBox.getValue();
        SumoTLSPhase selectedPhase =
                editTLSVListView.getSelectionModel().getSelectedItem();

        if (tlId == null || selectedPhase == null) {
            System.out.println(">>> No traffic light or phase selected");
            return;
        }

        try {
            double newDuration =
                    Double.parseDouble(editTLSVTFDuration.getText());

            String newPhaseDef =
                    editTLSVTFPhase.getText();

            System.out.println(">>> Old duration = " + selectedPhase.duration);
            System.out.println(">>> Old phasedef = " + selectedPhase.phasedef);

            selectedPhase.duration = newDuration;
            selectedPhase.phasedef = newPhaseDef;

            System.out.println(">>> New duration = " + selectedPhase.duration);
            System.out.println(">>> New phasedef = " + selectedPhase.phasedef);

            TrafficLightDTO trafficLight =
                    trafficLightMap.get(tlId);

            SimulationManager.getInstance()
                    .getTraasWrapper()
                    .updateTrafficLightProgram(trafficLight);

            System.out.println(">>> Phase update sent to SUMO");

            editTLSVListView.refresh();

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
