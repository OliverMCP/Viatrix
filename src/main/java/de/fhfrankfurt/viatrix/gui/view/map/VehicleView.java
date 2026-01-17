package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.Objects;

/**
 * VehicleView represents a visual representation of a vehicle in the simulation.
 * It extends Circle and updates its position and rotation based on the associated VehicleDTO.
 * @author Oliver
 */
public class VehicleView extends Rectangle {
    private final VehicleDTO vehicle;
    private final double stepLength;
    private static final double WIDTH = 2; // Avg vehicle width
    private final SimulationManager manager;
    private Timeline timeline;
    private boolean isHighlighted = false;

    /**
     * Constructs a VehicleView for the given VehicleDTO.
     *
     * @param vehicle the VehicleDTO to represent
     */
    public VehicleView(VehicleDTO vehicle) {
        super(vehicle.getX(), vehicle.getY(), WIDTH, vehicle.getVehicleType().getLength());
        this.setWidth(WIDTH);
        this.setHeight(vehicle.getVehicleType().getLength());
        this.setX(vehicle.getX() - getWidth() / 2);
        this.setY(vehicle.getY() - getHeight() / 2);
        this.setRotate(-vehicle.getAngle());
        this.manager = SimulationManager.getInstance();
        this.vehicle = vehicle;
        this.stepLength = manager.getTraasWrapper().getStepLength();

        // Set color based on vehicle's color or default to red
        final double STROKE_WIDTH = 0.6;
        this.setStrokeWidth(STROKE_WIDTH);
        Color color = vehicle.getColor();
        this.setFill(Objects.requireNonNullElse(color, Color.RED));
        this.setStroke(Color.BLACK);
        update();

        // Add tooltip showing vehicle Infos
        String tooltipText = "Vehicle ID: " + vehicle.getId() +
                "\nx: " + String.format("%.2f", vehicle.getX()) + " m" +
                "\ny: " + String.format("%.2f", vehicle.getY()) + " m";
        Tooltip tooltip = new Tooltip(tooltipText);
        tooltip.setShowDuration(Duration.INDEFINITE);
        Tooltip.install(this, tooltip);

        // Hover effect
        this.setOnMouseEntered(event -> {
            isHighlighted = true;
            this.setStrokeWidth(STROKE_WIDTH * 1.5);
            setHighlightedColor(color);
        });

        this.setOnMouseExited(event -> {
            isHighlighted = false;
            this.setStrokeWidth(STROKE_WIDTH);
            this.setFill(Objects.requireNonNullElse(color, Color.RED));
        });

    }

    /**
     * Updates the VehicleView's position and rotation based on the provided VehicleDTO.
     *
     */
    public void update() {
        if (timeline != null) {
            timeline.stop();
        }

        // Update appearance
        this.setRotate(-vehicle.getAngle());
        this.setHeight(vehicle.getVehicleType().getLength());

        Color color = vehicle.getColor();

        if (!isHighlighted) {
            // Set color based on vehicle's color or default to red
            this.setFill(Objects.requireNonNullElse(color, Color.RED));
        } else {
            setHighlightedColor(color);
        }


        double playbackSpeed = manager.getPlaybackSpeed();
        int animationDuration = (int) (stepLength / playbackSpeed * 1000);
        // Animate movement to new position for smooth transition
        // Create a timeline that consists of two keyframes: one at the start (current position) and one at the end (new position)
        timeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(xProperty(), getX()),
                        new KeyValue(yProperty(), getY())
                ),
                new KeyFrame(Duration.millis(animationDuration),
                        new KeyValue(xProperty(), vehicle.getX() - getWidth() / 2, Interpolator.LINEAR),
                        new KeyValue(yProperty(), vehicle.getY() - getHeight() / 2, Interpolator.LINEAR)
                )
        );
        timeline.play();
    }

    private void setHighlightedColor(Color color) {
        // Highlighted: choose between red and orange depending on original color
        if (!color.equals(Color.RED)) {
            this.setFill(Color.RED);
        } else {
            this.setFill(Color.ORANGE);
        }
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
