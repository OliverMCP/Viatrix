package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.utils.AdapterUtils;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.ScrollEvent;

/**
 * Controller for the simulation control view, managing playback speed, and other controls.
 * This class coordinates the user interface elements with the underlying simulation logic.
 */
public class PlaybackController {

    /** Slider used to adjust the simulation playback speed. */
    @FXML
    private Slider speedSlider;

    /** Label that displays the current simulation time formatted as a string. */
    @FXML
    private Label timeLabel;

    /** Dropdown menu to switch between different visualization modes (e.g., 2D, 3D). */
    @FXML
    private ComboBox viewCombo;

    /** Reference to the simulation manager instance. */
    private SimulationManager manager;

    /**
     * Initializes the simulation control view and sets up listeners.
     * Binds the time label to the simulation time property and populates the view options.
     */
    @FXML
    public void initialize() {
        manager = SimulationManager.getInstance();
        speedSlider.valueProperty().addListener((_, _, _) -> onSpeedSliderChanged());
        timeLabel.textProperty().bind(Bindings.createStringBinding(() ->
                        AdapterUtils.secondsToString(manager.timeProperty().get()),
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
     * @param event the scroll event containing the scroll direction and magnitude
     */
    public void onSpeedSliderScroll(ScrollEvent event) {
        double deltaY = event.getDeltaY();
        double currentValue = speedSlider.getValue();
        double increment = deltaY > 0 ? 0.5 : -0.5;
        speedSlider.setValue(currentValue + increment);
    }

    /**
     * Toggles the pause state of the simulation via the manager.
     */
    public void switchPause() {
        manager.switchPause();
    }

    /**
     * Advances the simulation by exactly one time step.
     */
    public void doTimeStep() {
        manager.doTimeStep();
    }

    /**
     * Triggers a reload of the current simulation scenario.
     */
    public void reloadSimulation() {
        manager.reloadCurrentSimulation();
    }

    /**
     * Placeholder method for changing the camera or visualization view.
     */
    public void changeView() {

    }

    /**
     * Resets the map view to fit all simulation content within the current window.
     */
    public void fitToView() {
        manager.getMapView().fitToContent();
    }

}