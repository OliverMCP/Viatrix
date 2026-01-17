package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.JunctionDTO;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Graphical representation of a road junction in the simulation map.
 * * <p>This class extends {@link Polygon} to render the shape of a junction
 * based on the coordinates provided by a {@link JunctionDTO}.</p>
 */
public class JunctionView extends Polygon {

    /** The data transfer object containing the junction's model data. */
    private final JunctionDTO junction;

    /**
     * Constructs a new JunctionView based on the provided JunctionDTO.
     *
     * @param junction The {@link JunctionDTO} containing the shape coordinates and data.
     */
    public JunctionView(JunctionDTO junction) {
        super(junction.getShape());
        this.junction = junction;

        // Polygon appearance
        double STROKE_WIDTH = 0; // average street width in meters
        setStrokeWidth(STROKE_WIDTH); // set stroke width
        setFill(Paint.valueOf("#41464F")); // perfect for both themes
        setStroke(Paint.valueOf("#41464F"));
        this.setSmooth(false); // disable smoothing for performance
        setStrokeLineJoin(StrokeLineJoin.ROUND); // rounded line joins for better appearance
        setStrokeLineCap(StrokeLineCap.ROUND); // rounded line caps for better appearance
    }

}