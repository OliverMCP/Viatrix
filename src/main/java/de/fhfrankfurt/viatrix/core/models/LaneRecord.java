package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.objects.SumoPosition2D;
import javafx.geometry.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * This class contains all parameters of an edge that are important for the Application.
 * An edge consists of an id, two Junctions (from, to) and a double for speed (m/s).
 * @author Oliver Priewe
 */
public class LaneRecord {
    private String id;
    private final List<SumoPosition2D> positions;

    public LaneRecord(String id, List<SumoPosition2D> positions) {
        this.id = id;
        this.positions = positions;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<SumoPosition2D> getPositions() {
        return positions;
    }
}
