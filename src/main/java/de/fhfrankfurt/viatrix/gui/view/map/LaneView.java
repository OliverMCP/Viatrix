package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import javafx.scene.CacheHint;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.shape.StrokeType;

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
        this.setStrokeWidth(STROKE_WIDTH); // set stroke width
        setStroke(Paint.valueOf("#41464F")); // perfect for both themes
//        this.setCache(true);
//        this.setCacheHint(CacheHint.QUALITY); // QUALITY ist hier besser als SPEED, da Lanes statisch sind
        this.setSmooth(false);
        this.setStrokeMiterLimit(1.0);
        setStrokeLineJoin(StrokeLineJoin.ROUND); // rounded line joins for better appearance
        setStrokeLineCap(StrokeLineCap.ROUND); // rounded line caps for better appearance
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
