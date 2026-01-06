package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.Objects;

/**
 * VehicleView represents a visual representation of a vehicle in the simulation.
 * It extends Circle and updates its position and rotation based on the associated VehicleDTO.
 * @author Oliver
 */
public class VehicleView extends Circle {
    private final VehicleDTO vehicle;
    private final double stepLength;
    /**
     * Constructs a VehicleView for the given VehicleDTO.
     *
     * @param vehicle the VehicleDTO to represent
     */
    public VehicleView(VehicleDTO vehicle) {
        //super(vehicle.getX(), vehicle.getY(), 1.6); // radius 1.6 meters approx
        super(vehicle.getX(), vehicle.getY(), 6); // radius 1.6 meters approx
        this.vehicle = vehicle;
        this.stepLength = SimulationManager.getInstance().getTraasWrapper().getStepLength();

        Color color = vehicle.getColor();
        // Set color based on vehicle's color or default to red
        setFill(Objects.requireNonNullElse(color, Color.RED));
        setStroke(Color.BLACK);
    }

    /**
     * Updates the VehicleView's position and rotation based on the provided VehicleDTO.
     *
     * @param vehicle the VehicleDTO containing the new position and angle
     */
    public void update(VehicleDTO vehicle) {
        //this.setCenterX(vehicle.getX());
        //this.setCenterY(vehicle.getY());

        // Update position and rotation
        setRotate(-vehicle.getAngle());
        SimulationManager manager = SimulationManager.getInstance();

        double playbackSpeed = manager.getPlaybackSpeed();
        int animationDuration = (int) (stepLength / playbackSpeed * 1000);

        // Animate movement to new position for smooth transition
        // Create a timeline that consists of two keyframes: one at the start (current position) and one at the end (new position)
        Timeline timeline = new Timeline(

                new KeyFrame(Duration.ZERO,
                        new KeyValue(centerXProperty(), getCenterX()),
                        new KeyValue(centerYProperty(), getCenterY())
                ),
                new KeyFrame(Duration.millis(animationDuration),
                        new KeyValue(centerXProperty(), vehicle.getX(), Interpolator.LINEAR),
                        new KeyValue(centerYProperty(), vehicle.getY(), Interpolator.LINEAR)
                )
        );
        timeline.play();


    }

    /**
     * Gets the associated VehicleDTO.
     *
     * @return the VehicleDTO associated with this VehicleView
     */
    public VehicleDTO getVehicle() {
        return vehicle;
    }

    /**
     * Overrides equals to compare VehicleViews based on their VehicleDTO IDs.
     *
     * @param obj the object to compare
     * @return true if the VehicleViews represent the same vehicle, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        VehicleView that = (VehicleView) obj;
        return vehicle.getId().equals(that.vehicle.getId());
    }
}
