package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;

/**
 * Visual representation of a lane in the simulation.
 * Extends Polyline to draw the lane based on its points.
 */
public class LaneView extends Polyline {
    private final LaneDTO laneDTO; // Associated lane data

    /**
     * Constructs a LaneView based on the provided LaneDTO.
     *
     * @param lane The LaneDTO containing lane data and points.
     */
    public LaneView(LaneDTO lane) {
        super(lane.getPoints()); // Initialize Polyline with lane points
        this.laneDTO = lane; // Store the associated LaneDTO

        double STROKE_WIDTH = 3.5; // average street width in meters
        String COLOR = "#41464F"; // perfect for both themes
        String HOVER_COLOR = "#A0A4A8"; // light gray, for hover effect
        this.setStrokeWidth(STROKE_WIDTH); // set stroke width
        this.setStroke(Paint.valueOf(COLOR));
        this.setStrokeLineJoin(StrokeLineJoin.ROUND); // rounded line joins for better appearance
        this.setStrokeLineCap(StrokeLineCap.ROUND); // rounded line caps for better appearance
        this.setSmooth(false); // disable smoothing for performance
//        this.setCache(true); // enable caching for performance

        // Show Tooltip on hover
        Tooltip laneTooltip = new Tooltip("Lane ID: " + lane.getId() +
                "\n(Click to copy ID to clipboard)");
        laneTooltip.setShowDuration(Duration.INDEFINITE);
        Tooltip.install(this, laneTooltip);

        // Hover effect
        this.setOnMouseEntered(event -> {
            this.setStrokeWidth(STROKE_WIDTH * 1.5);
            this.setStroke(Paint.valueOf(HOVER_COLOR)); // gold color on hover
        });

        // Revert hover effect
        this.setOnMouseExited(event -> {
            this.setStrokeWidth(STROKE_WIDTH);
            this.setStroke(Paint.valueOf(COLOR)); // revert to original color
        });

        // Copy ID to Clipboard on click
        this.setOnMouseClicked(event -> {
            javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
            javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
            content.putString(lane.getId());
            clipboard.setContent(content);
        });
    }

    /**
     * Returns the associated LaneDTO.
     *
     * @return The LaneDTO of this lane.
     */
    public LaneDTO getLaneDTO() {
        return laneDTO;
    }

}
