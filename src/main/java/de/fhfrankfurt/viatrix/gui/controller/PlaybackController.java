package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.utils.TimeAdapter;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.ScrollEvent;

/**
 * Controller for the simulation control view, managing playback speed, and other controls.
 */
public class PlaybackController {
    @FXML
    private Slider speedSlider;

    @FXML
    private Label timeLabel;

    @FXML
    private ComboBox viewCombo;

    private SimulationManager manager;

    /**
     * Initializes the simulation control view and sets up listeners.
     */
    @FXML
    public void initialize() {
        manager = SimulationManager.getInstance();
        speedSlider.valueProperty().addListener((_, _, _) -> onSpeedSliderChanged());
        timeLabel.textProperty().bind(Bindings.createStringBinding(() ->
                TimeAdapter.secondsToString(manager.timeProperty().get()),
                manager.timeProperty()));
        viewCombo.getItems().addAll("2D", "3D");
    }

    /**
     * Handles changes to the speed slider and updates the simulation playback speed.
     */
    public void onSpeedSliderChanged() {
        double speed = speedSlider.getValue();
        SimulationManager.getInstance().setPlaybackSpeed(speed);
    }

    /**
     * Handles scroll events on the speed slider to adjust its value.
     * @param event the scroll event
     */
    public void onSpeedSliderScroll(ScrollEvent event) {
        double deltaY = event.getDeltaY();
        double currentValue = speedSlider.getValue();
        double increment = deltaY > 0 ? 0.5 : -0.5;
        speedSlider.setValue(currentValue + increment);
    }

    public void switchPause() {
        manager.switchPause();
    }

    public void doTimeStep() {
        manager.doTimeStep();
    }

    public void reloadSimulation() {
        manager.reloadCurrentSimulation();
    }

    // TODO: Change later
    public void changeView() {

    }

    public void fitToView() {
        manager.getMapView().fitToContent();
    }

}
