package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import de.tudresden.sumo.objects.SumoTLSPhase;
import de.tudresden.sumo.objects.SumoTLSProgram;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListView;
import javafx.scene.control.Button;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class EditTrafficLightController {

    @FXML
    private ChoiceBox<String> editTLSVChoiceBox;
    @FXML
    private ListView<String> editTLSVListView;
    @FXML
    private Button editTLSVButton;

    private final TraasWrapper wrapper =
            SimulationManager.getInstance().getTraasWrapper(); //Controller

    private final HashMap<String, TrafficLightDTO> trafficLightMap = new HashMap<>();

    private final SimulationState simulationState =
            SimulationManager.getInstance().getSimulationState();

    public EditTrafficLightController() {  }


    /*public void setTraasWrapper(TraasWrapper wrapper){  ////Entfernen
        System.out.println(">>> setTraasWrapper CALLED");
        this.wrapper = wrapper;
        loadTrafficLights();
    }*/

    /*private void loadTrafficLights() { >>>> Ersetzt durch lindTrafficLights

        System.out.println(">>> loadTrafficLights called");

        editTLSVChoiceBox.getItems().clear(); //ChoiceBox leeren
        // ChoiceBox
        try { // Try and Catch, Error Handling während das Programm läuft ohne das es zusammenbricht
            //List<String> tlIDs = new ArrayList<>();

            List<TrafficLightDTO> trafficLightDTOs = wrapper.getTrafficLightList(); // <-soll gelöscht werden
            System.out.println(">>> TL COUNT = " + trafficLightDTOs.size()); // Test Beweis

            for (TrafficLightDTO dto : trafficLightDTOs) {
                trafficLightMap.put(dto.getJunction().getId(), dto);
                System.out.println(dto.getJunction().getId());
            }

//            editTLSVChoiceBox.getItems().addAll(trafficLightMap.keySet());//Methoden Chaining, Methoden von ChoiceBox
            editTLSVChoiceBox.getItems().addAll(trafficLightMap.keySet());
        } catch (Exception e) {
            e.printStackTrace(); // Später einen Alert anzeigen
        }
    }*/

    @FXML
    public void initialize() { //Nimm alle TrafficLightDTOs und zeige sie ind er ChoiceBox an
        System.out.println(">>> EditTrafficLightController initialize");
        setupListeners();
        bindTrafficLights();
    }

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

    private void addTrafficLight(TrafficLightDTO dto) {
        String id = dto.getJunction().getId();

        if (!trafficLightMap.containsKey(id)) {
            trafficLightMap.put(id, dto);
            editTLSVChoiceBox.getItems().add(id);
            System.out.println(">>> TrafficLight added: " + id);
        }
    }

    private void setupListeners() {
        editTLSVChoiceBox.getSelectionModel() //Was war ausgewählt und was ist ausgewählt
                .selectedItemProperty() //Wert kann sich ändern, wir reagieren darauf
                .addListener((obs, oldValure, newValue) -> { //Lambda-Funktion obs = die Property selbst, oldValue = Vorherige Ampel, new = neue Ampel
                    showPhases(newValue);
                });
    }

    private void showPhases(String id) {
        editTLSVListView.getItems().clear();

        if (id == null) {
            return;
        }

        SumoTLSProgram program = trafficLightMap.get(id).getProgram();

        for (SumoTLSPhase phase : program.phases) {
            editTLSVListView.getItems().add(
                    "Dauer: " + phase.duration + " | Zustand: " + phase.phasedef
            );
        }

    }


    // Was das? Ein Listener -> Reagiert auf änderungen, Benutzer wählt eine andere Ampel aus
    /* EditTLSVChoiceBox.getSelectionModel() // weiß was gerade ausgewählt wurde
            .selectedItemProperty() //Eine Property, beobachtbar, ändert sich bei Auswahl wechsel
    .addListener((obs, old, selected) -> { //Rufe diesen Code auf wenn sich etwas ändert -> Lambda Funktion, old= Vorherige auswahl, selected = neue Auswahl
        showPhases(selected); //
    });    */
}
