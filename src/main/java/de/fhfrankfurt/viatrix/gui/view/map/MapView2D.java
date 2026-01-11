package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.JunctionDTO;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * MapView2D is a JavaFX Pane that provides a 2D view of the simulation map.
 * It supports zooming and panning, and displays laneViews and vehicleViews based on the simulation state.
 *
 * @author Oliver
 */
public class MapView2D extends Pane {
    /** Logger instance for this class. */
    private final Logger logger = Logger.getLogger(MapView2D.class.getName());

    // --- Simulation object tracking ---
    /** List of currently rendered vehicle views. */
    private final List<VehicleView> vehicleViews = new ArrayList<>();
    /** List of currently rendered lane views. */
    private final List<LaneView> laneViews = new ArrayList<>();
    /** List of currently rendered junction views. */
    private final List<JunctionView> junctionViews = new ArrayList<>();
    /** List of currently rendered traffic light views. */
    private final List<TLView> tlViews = new ArrayList<>();
    /** Parent group containing all map elements for transformation. */
    private final Group mapGroup = new Group();

    /** Predicate used to filter which vehicles are rendered on the map. */
    private Predicate<VehicleDTO> vehicleFilterPredicate = _ -> true;

    // --- Interaction and Transformation ---
    /** Translation transform for panning logic. */
    private final Translate translate = new Translate();
    /** Scale transform for zooming logic. */
    private final Scale scale = new Scale();
    /** Stores the last recorded X coordinate for drag calculations. */
    private double lastX;
    /** Stores the last recorded Y coordinate for drag calculations. */
    private double lastY;
    /** Flag indicating if the user is currently dragging the map. */
    private boolean dragging = false;

    /** Clipping rectangle to ensure content stays within the Pane bounds. */
    private final Rectangle clip = new Rectangle();

    /** Reference to the simulation state containing model data. */
    private final SimulationState state;

    /**
     * Constructs a MapView2D instance with zoom and pan capabilities.
     *
     * @param state the current simulation state containing laneViews and vehicleViews
     */
    public MapView2D(SimulationState state) {
        // Initialize transformations
        scale.setY(-1); // invert Y axis for typical map coordinates
        mapGroup.getTransforms().addAll(translate, scale);

        this.getChildren().add(mapGroup); // add the map group to the pane

        setClip(clip); // apply clipping to the pane so content doesn't overflow
        this.state = state;
        createUserControls(); // set up zoom and pan

        // Bind clip size to pane size
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
    }

    /**
     * Resets the map view by clearing all graphical elements and
     * resetting transformations to default values.
     */
    public void resetMapView() {
        mapGroup.getChildren().clear();
        vehicleViews.clear();
        laneViews.clear();
        junctionViews.clear();
        tlViews.clear();
        translate.setX(0);
        translate.setY(0);
        scale.setX(1);
        scale.setY(-1);
    }

    /**
     * Builds or updates the map view based on the current simulation state.
     * It adds laneViews and vehicleViews to the view and updates their positions.
     */
    public void buildView() {
        logger.fine("Building MapView2D...");

        List<LaneDTO> laneDTOS = state.getLanes();
        List<JunctionDTO> junctionDTOS = state.getJunctions();
        List<TrafficLightDTO> tlDTOs = state.getTrafficLights();

        // Add laneViews only once
        if (laneViews.isEmpty()) {
            for (LaneDTO lane : laneDTOS) {
                LaneView laneView = new LaneView(lane);
                laneViews.add(laneView);
                mapGroup.getChildren().add(laneView);
            }
        }

        // Add junctionViews only once
        if (junctionViews.isEmpty()) {
            for (JunctionDTO junctionDTO : junctionDTOS) {
                JunctionView junctionView = new JunctionView(junctionDTO);
                junctionViews.add(junctionView);
                mapGroup.getChildren().add(junctionView);
            }
            // Fit the view to content after adding laneViews and junctionViews
            fitToContent();
        }

        // Add traffic light views only once
        if (tlViews.isEmpty()) {
            for (TrafficLightDTO trafficLightDTO : tlDTOs) {
                TLView tlView = new TLView(trafficLightDTO);
                tlViews.add(tlView);
                tlView.toFront();
                mapGroup.getChildren().add(tlView);
            }
        }

        // Get filtered vehicles based on the current predicate
        List<VehicleDTO> filteredVehicles = state.getVehicles().stream().filter(vehicleFilterPredicate).toList();

        // Remove vehicleViews that are no longer present in the simulation state or filtered out
        vehicleViews.removeIf(v -> {
            boolean remove = state.getVehicles().stream()
                    .noneMatch(dto -> dto.getId().equals(v.getVehicle().getId()))
                    || !vehicleFilterPredicate.test(v.getVehicle());
            if (remove) {
                mapGroup.getChildren().remove(v);
            }
            return remove;
        });

        // Map existing vehicle views for efficient lookup
        Map<String, VehicleView> existingVehicles = vehicleViews.stream()
                .collect(Collectors.toMap(v -> v.getVehicle().getId(), v -> v));

        // Update existing vehicleViews and add new ones
        for (VehicleDTO vehicleDTO : filteredVehicles) {

            VehicleView vehicleView = existingVehicles.get(vehicleDTO.getId());

            // Remove vehicle if it has arrived
            if (vehicleDTO.isArrived()) {
                mapGroup.getChildren().remove(vehicleView);
                vehicleViews.remove(vehicleView);
                continue;
            }

            // Update vehicle if it already exists
            if (vehicleView != null) {
                vehicleView.update();
            } else {
                // Else create and add new vehicle view
                VehicleView newVehicle = new VehicleView(vehicleDTO);
                vehicleViews.add(newVehicle);
                mapGroup.getChildren().add(newVehicle);
            }
        }

        // Update traffic light states
        for (TLView tlView : tlViews) {
            tlView.update();
            tlView.toFront();
        }
    }

    /**
     * Adjusts the view to fit all content within the visible area.
     * Calculates scale and translation based on the bounds of all map elements.
     */
    public void fitToContent() {
        logger.info("Fitting MapView2D to Pane...");

        // Avoid fitting if there is no content
        if (mapGroup.getChildren().isEmpty()) return;

        // Get resolution of all content in mapGroup
        Bounds bounds = mapGroup.getLayoutBounds();
        double contentWidth = bounds.getWidth();
        double contentHeight = bounds.getHeight();

        // Avoid division by zero
        if (contentWidth == 0 || contentHeight == 0) return;

        // Get the size of the Pane
        double viewWidth = getWidth();
        double viewHeight = getHeight();

        if (viewWidth <= 0 || viewHeight <= 0) return;

        // Calculate the minimum scale factor to fit content within the view and update
        double scaleX = viewWidth / contentWidth;
        double scaleY = viewHeight / contentHeight;
        double scaleFactor = Math.min(scaleX, scaleY) * 0.9; // add padding
        scale.setX(scaleFactor);
        scale.setY(-scaleFactor);

        // Center the content in the view
        double offsetX = (viewWidth - contentWidth * scaleFactor) / 2;
        double offsetY = (viewHeight - contentHeight * scaleFactor) / 2;
        translate.setX(offsetX);
        translate.setY(viewHeight - offsetY);
    }

    /**
     * Sets up user controls for panning and zooming the map view.
     * Panning is implemented via mouse dragging, zooming via mouse wheel.
     */
    private void createUserControls() {
        logger.info("Creating user controls...");

        // Handle mouse press to start dragging
        this.setOnMousePressed(event -> {
            dragging = true;
            lastX = event.getX();
            lastY = event.getY();
        });

        // Handle dragging to move the view
        this.setOnMouseDragged(event -> {
            if (dragging) {
                // Calculate the change in mouse position
                double deltaX = event.getX() - lastX;
                double deltaY = event.getY() - lastY;

                // Update the translation based on mouse movement
                translate.setX(translate.getX() + deltaX);
                translate.setY(translate.getY() + deltaY);

                // Update last mouse position
                lastX = event.getX();
                lastY = event.getY();
            }
        });

        // Stop dragging on mouse release
        this.setOnMouseReleased(_ -> dragging = false);

        // Zooming with mouse scroll
        addEventFilter(ScrollEvent.SCROLL, event -> {
            // Determine the zoom factor based on the scroll direction
            double zoomFactor = (event.getDeltaY() > 0) ? 1.2 : 0.8;

            // Get relative mouse position
            double mouseX = event.getX();
            double mouseY = event.getY();

            // Transformations
            double oldScale = scale.getX();
            double newScale = oldScale * zoomFactor;

            // Calculate pivot offset so zoom points to the mouse position
            double f = (newScale / oldScale) - 1;
            double dx = (mouseX - translate.getX());
            double dy = (mouseY - translate.getY());

            // Animate the zooming for better visual effect
            int ANIMATION_DURATION_MS = 42;
            Timeline srollTimeline = new Timeline(
                    new KeyFrame(Duration.millis(ANIMATION_DURATION_MS),
                            new KeyValue(scale.xProperty(), newScale, Interpolator.LINEAR),
                            new KeyValue(scale.yProperty(), -newScale, Interpolator.LINEAR),
                            // Adjust translation to keep mouse position stable
                            new KeyValue(translate.xProperty(), translate.getX() - f * dx, Interpolator.LINEAR),
                            new KeyValue(translate.yProperty(), translate.getY() - f * dy, Interpolator.LINEAR)
                    )
            );

            srollTimeline.play();
        });
    }

    /**
     * Sets the predicate to filter the vehicles and forces a rebuild to update the map.
     * This Method is called by the FilterView after applying filters.
     *
     * @param vehicleFilter the predicate containing the filter logic.
     */
    public void setVehicleFilterPredicate(Predicate<VehicleDTO> vehicleFilter) {
        this.vehicleFilterPredicate = vehicleFilter;
        buildView();
    }
}