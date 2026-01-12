package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.tudresden.sumo.objects.SumoPosition2D;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Scale;

import java.util.ArrayList;
import java.util.List;

/**
 * CORRECT IMPLEMENTATION: Displays traffic lights as circles for each controlled lane.
 * Each position in getControlledLanesPositions() gets a circle.
 * The color is determined from the current phase (e.g., "GGrr").
 */
public class TLView extends Group { // Group, not ImageView!

    /**
     * The traffic light data transfer object containing all traffic light information.
     */
    private final TrafficLightDTO trafficLightDTO;

    /**
     * Stores the current phase-string to detect changes and optimize updates.
     */
    private String currentPhase = "";

    /**
     * List to keep references to all lane circles for easy updating.
     */
    private final List<Circle> laneCircles = new ArrayList<>();

    private final Label idLabel = new Label();

    /**
     * Constructor: Initializes the TLView with traffic light data.
     *
     * @param dto The traffic light data object.
     */
    public TLView(TrafficLightDTO dto) {
        this.trafficLightDTO = dto;
        initialize(); // Set up the visual representation
    }

    /**
     * Initializes all visual elements (circles) for this traffic light.
     * Sets up the lane indicators and the junction marker.
     */
    private void initialize() {
        // 1. Get positions of controlled lanes FROM THE DTO
        // These are the actual lane positions where circles should be placed
        List<SumoPosition2D> lanePositions = trafficLightDTO.getControlledLanesPositions();

        // 2. Create a circle for each lane position
        // Each circle represents one controlled lane
        for (SumoPosition2D position : lanePositions) {
            Circle circle = getCircle(position);

            // Store reference for later updates and add to visual group
            laneCircles.add(circle);
            this.getChildren().add(circle);
        }

        // 3. Add ONE additional larger circle for the traffic light itself (at Junction)
        // This circle marks the actual traffic light location, not the lanes
        if (trafficLightDTO.getJunction() != null &&
                trafficLightDTO.getJunction().getPosition() != null) {

            String tlID = trafficLightDTO.getJunction().getId();
            tlID = tlID.substring(0,Math.min(16, tlID.length()));
            if (tlID.length() != trafficLightDTO.getJunction().getId().length()) tlID += "...";

            idLabel.setText(tlID);
            idLabel.setScaleX(1);
            idLabel.setScaleY(-1);
            idLabel.setTranslateX(trafficLightDTO.getJunction().getPosition().x);
            idLabel.setTranslateY(trafficLightDTO.getJunction().getPosition().y + 5);
            idLabel.setTextFill(Color.BLACK);

            Color bgColor = Color.WHITE;
            CornerRadii bgRadii = new CornerRadii(3);
            Insets bgPadding = new Insets(0, 0, 0, 0);

            idLabel.setBackground(new Background(new BackgroundFill(bgColor, bgRadii, bgPadding)));
            idLabel.setOpacity(0.5);
            this.getChildren().add(idLabel);
            Circle trafficLightCircle = createCircle();

            // Add to the visual group (but NOT to laneCircles list - it doesn't change color)
            this.getChildren().add(trafficLightCircle);
        }

        // 4. Set initial colors based on current phase
        update(); // Apply current phase colors
    }

    /**
     * Creates the primary junction marker circle for the traffic light.
     *
     * @return A styled JavaFX Circle representing the traffic light origin.
     */
    private Circle createCircle() {
        Circle trafficLightCircle = new Circle(); // Circle for traffic light itself
        SumoPosition2D junctionPos = trafficLightDTO.getJunction().getPosition();
        trafficLightCircle.setCenterX(junctionPos.x); // Junction X position
        trafficLightCircle.setCenterY(junctionPos.y); // Junction Y position
        trafficLightCircle.setRadius(5.0); // Larger radius for traffic light
        trafficLightCircle.setStroke(Color.BLACK); // Black border
        trafficLightCircle.setStrokeWidth(1.0); // Thicker border than lane circles
        trafficLightCircle.setFill(Color.TRANSPARENT); // Hollow (only outline visible)
        return trafficLightCircle;
    }

    /**
     * Creates a circle for a specific lane position.
     *
     * @param position The coordinates for the lane circle.
     * @return A styled JavaFX Circle for lane status indication.
     */
    private static Circle getCircle(SumoPosition2D position) {
        Circle circle = new Circle(); // Create new circle for this lane
        circle.setCenterX(position.x); // Set X coordinate from position
        circle.setCenterY(position.y); // Set Y coordinate from position
        circle.setRadius(3.0); // Small radius for lane indicators
        circle.setStroke(Color.BLACK); // Black border around circle
        circle.setStrokeWidth(0.5); // Thin border width
        circle.setFill(Color.GRAY); // Initial color (before phase is known)
        return circle;
    }

    /**
     * Updates the traffic light display based on current phase.
     * Called periodically to reflect phase changes.
     */
    public void update() {

        // 1. Get current phase from DTO (e.g., "GGrr", "yyGG", "rrrr")
        String newPhase = trafficLightDTO.getCurrentPhase();

        // 2. Only update if phase has actually changed (performance optimization)
        // Prevents unnecessary color updates when phase hasn't changed
        if (newPhase == null || newPhase.equals(currentPhase)) {
            return; // Exit early if no change
        }

        // 3. Update circle colors according to new phase
        updateCircleColors(newPhase);

        // Store new phase for next comparison
        currentPhase = newPhase;
    }

    /**
     * Updates the fill color of each circle based on phase string.
     * One lane may correspond to multiple phase characters (links).
     * A lane is green if ANY of its phase characters is green,
     * yellow if none is green, but at least one is yellow, otherwise red.
     *
     * @param phase The phase string from SUMO (e.g. "GGggrrrr")
     */
    private void updateCircleColors(String phase) {
        int laneCount = laneCircles.size();

        if (phase == null || phase.isEmpty() || laneCount == 0) {
            return;
        }

        // Number of phase characters belonging to one lane
        int charsPerLane = phase.length() / laneCount;

        // Safety fallback in case SUMO delivers unexpected data
        if (charsPerLane <= 0) {
            for (Circle c : laneCircles) {
                c.setFill(Color.GRAY);
            }
            return;
        }

        // Iterate over all lane circles
        for (int laneIndex = 0; laneIndex < laneCount; laneIndex++) {
            boolean hasGreen = false;
            boolean hasYellow = false;

            int start = laneIndex * charsPerLane;
            int end = Math.min(start + charsPerLane, phase.length());

            // Evaluate all phase characters belonging to this lane
            for (int i = start; i < end; i++) {

                char state = phase.charAt(i);
                switch (Character.toUpperCase(state)) {
                    case 'G' -> hasGreen = true;
                    case 'Y' -> hasYellow = true;
                }

                // Green dominates everything else
                if (hasGreen) {
                    break;
                }
            }

            // Determine representative state for this lane
            char laneState;
            if (hasGreen) {
                laneState = 'G';
            } else if (hasYellow) {
                laneState = 'Y';
            } else {
                laneState = 'R';
            }

            // Reuse existing color mapping logic
            laneCircles.get(laneIndex).setFill(getColorFromState(laneState));
        }
    }

    /**
     * Converts a phase character to a JavaFX Color.
     *
     * @param state The character from phase string (G/g, Y/y, R/r).
     * @return Corresponding JavaFX Color object.
     */
    private Color getColorFromState(char state) {
        // Note: SUMO uses lowercase for some states too!
        // G = Green, g = green (dimmed), Y = Yellow, y = yellow, R = Red, r = red
        return switch (Character.toUpperCase(state)) { // Convert to uppercase for comparison
            case 'G' -> Color.GREEN; // Green for 'G' or 'g'
            case 'Y' -> Color.YELLOW; // Yellow for 'Y' or 'y'
            case 'R' -> Color.RED; // Red for 'R' or 'r'
            default -> Color.GRAY; // Gray for unknown characters

        };
    }
}
