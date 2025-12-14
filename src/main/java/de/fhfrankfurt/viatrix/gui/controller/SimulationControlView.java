package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.ScrollEvent;

public class SimulationControlView {
    @FXML
    Slider speedSlider;

    @FXML
    public void initialize() {
        speedSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> onSpeedSliderChanged()
        );
    }


    @FXML
    public void onSpeedSliderChanged() {
        double speed = speedSlider.getValue();
        SimulationManager.getInstance().setPlaybackSpeed(speed);
    }

    @FXML
    public void onSpeedSliderScroll(ScrollEvent event) {
        double deltaY = event.getDeltaY();
        double currentValue = speedSlider.getValue();
        double increment = deltaY > 0 ? 0.5 : -0.5;
        speedSlider.setValue(currentValue + increment);

    }

}
