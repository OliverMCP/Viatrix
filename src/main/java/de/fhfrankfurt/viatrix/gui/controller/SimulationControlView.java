package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.input.ScrollEvent;

/**
 * Controller for the simulation control view, managing playback speed and other controls.
 */
public class SimulationControlView {
    @FXML
    Slider speedSlider;

    /**
     * Initializes the simulation control view and sets up listeners.
     */
    @FXML
    public void initialize() {
        speedSlider.valueProperty().addListener((_, _, _) -> onSpeedSliderChanged());
    }

    /**
     * Handles changes to the speed slider and updates the simulation playback speed.
     */
    @FXML
    public void onSpeedSliderChanged() {
        double speed = speedSlider.getValue();
        SimulationManager.getInstance().setPlaybackSpeed(speed);
    }

    /**
     * Handles scroll events on the speed slider to adjust its value.
     * @param event the scroll event
     */
    @FXML
    public void onSpeedSliderScroll(ScrollEvent event) {
        double deltaY = event.getDeltaY();
        double currentValue = speedSlider.getValue();
        double increment = deltaY > 0 ? 0.5 : -0.5;
        speedSlider.setValue(currentValue + increment);

    }

}
