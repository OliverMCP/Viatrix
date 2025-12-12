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
public class LaneDTO {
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
    public LaneDTO(String id, SumoGeometry positions) {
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

    /**
     * Retrieves the coordinates of the lane's positions as a flat array of doubles.
     * The array alternates between x and y values for each coordinate. We need this format
     * for rendering the lane in JavaFX since it expects a flat array of doubles for polyline points.
     *
     * @return A double array containing the x and y coordinates of the lane's positions.
     */
    public double[] getPoints() {

        // Each coordinate has an x and y value, so we need twice the size
        double[] coords = new double[positions.coords.size() * 2];

        // Fill the array with x and y values
        for (int i = 0; i < positions.coords.size(); i++) {
            coords[i * 2] = positions.coords.get(i).x;
            coords[i * 2 + 1] = positions.coords.get(i).y;
        }
        return coords;
    }

}
