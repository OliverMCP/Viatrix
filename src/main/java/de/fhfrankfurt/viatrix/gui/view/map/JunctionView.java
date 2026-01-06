package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.JunctionDTO;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public class JunctionView extends Polygon {

    private JunctionDTO junction;

    public JunctionView(JunctionDTO junction) {
        super(junction.getShape());
        this.junction = junction;

        // Polygon appearance
        double STROKE_WIDTH = 0; // average street width in meters
        setStrokeWidth(STROKE_WIDTH); // set stroke width
        setFill(Paint.valueOf("#41464F")); // perfect for both themes
        setStroke(Paint.valueOf("#41464F"));
        setStrokeLineJoin(StrokeLineJoin.ROUND); // rounded line joins for better appearance
        setStrokeLineCap(StrokeLineCap.ROUND); // rounded line caps for better appearance
    }

}
