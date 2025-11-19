package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.objects.SumoGeometry;

/**
 * This class represents a lane record, which contains information about a specific lane.
 * It includes an identifier and the geometric positions of the lane.
 *
 * <p>Attributes:</p>
 * <ul>
 *   <li>id: A unique identifier for the lane.</li>
 *   <li>positions: The geometric positions of the lane, represented as a SumoGeometry object.</li>
 * </ul>
 *
 * <p>Methods:</p>
 * <ul>
 *   <li>{@link #getId()}: Retrieves the lane's identifier.</li>
 *   <li>{@link #setId(String)}: Updates the lane's identifier.</li>
 *   <li>{@link #getPositions()}: Retrieves the geometric positions of the lane.</li>
 * </ul>
 *
 * @author Oliver Priewe
 */
public class LaneRecord {
    /** The unique identifier for the lane. */
    private String id;

    /** The geometric positions of the lane. */
    private final SumoGeometry positions;

    /**
     * Constructs a new LaneRecord with the specified identifier and positions.
     *
     * @param id The unique identifier for the lane.
     * @param positions The geometric positions of the lane.
     */
    public LaneRecord(String id, SumoGeometry positions) {
        this.id = id;
        this.positions = positions;
    }

    /**
     * Retrieves the unique identifier of the lane.
     *
     * @return The lane's identifier.
     */
    public String getId() {
        return id;
    }

    /**
     * Updates the unique identifier of the lane.
     *
     * @param id The new identifier for the lane.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Retrieves the geometric positions of the lane.
     *
     * @return The positions of the lane as a SumoGeometry object.
     */
    public SumoGeometry getPositions() {
        return positions;
    }
}
