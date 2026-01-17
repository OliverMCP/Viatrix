package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.JunctionDTO;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import javafx.geometry.Bounds;
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    /** Static bounds of the map for culling purposes. */
    private Bounds staticMapBounds;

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
    /** Dedicated group for lanes to utilize caching and culling efficiently. */
    private final Group laneGroup = new Group();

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
        widthProperty().addListener((obs, oldVal, newVal) -> updateCulling());
        heightProperty().addListener((obs, oldVal, newVal) -> updateCulling());
    }

    /**
     * Resets the map view by clearing all graphical elements and
     * resetting transformations to default values.
     */
    public void resetMapView() {
        mapGroup.getChildren().clear();
        laneGroup.getChildren().clear();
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
    public void updateView() {
        logger.fine("Building MapView2D...");

        // --- Infrastructure (Lanes, Junctions, Traffic Lights) ---
        initializeInfrastructure();

        // --- Dynamic Entities (Vehicles) ---
        updateVehicleViews();

        // --- Traffic Light State Update ---
        updateTrafficLightViews();
    }

    /**
     * Initializes static map elements only if they are not already present.
     */
    private void initializeInfrastructure() {
        // Add laneViews only once
        if (laneViews.isEmpty()) {
            double minX = Double.MAX_VALUE;
            double minY = Double.MAX_VALUE;
            double maxX = -Double.MAX_VALUE;
            double maxY = -Double.MAX_VALUE;

            for (LaneDTO lane : state.getLanes()) {
                LaneView laneView = new LaneView(lane);
                laneViews.add(laneView);
                laneGroup.getChildren().add(laneView);

                // Get static coordinates of the lane
                Bounds b = laneView.getLayoutBounds();
                minX = Math.min(minX, b.getMinX());
                minY = Math.min(minY, b.getMinY());
                maxX = Math.max(maxX, b.getMaxX());
                maxY = Math.max(maxY, b.getMaxY());
            }

            // Store the bounds permanently so they never change, regardless of culling
            if (minX != Double.MAX_VALUE) {
                staticMapBounds = new javafx.geometry.BoundingBox(minX, minY, maxX - minX, maxY - minY);
            }

            laneGroup.setCache(true);
            laneGroup.setCacheHint(CacheHint.QUALITY);
            mapGroup.getChildren().add(laneGroup);

            fitToContent();
        }

        // Add junctionViews only once
        if (junctionViews.isEmpty()) {
            for (JunctionDTO junctionDTO : state.getJunctions()) {
                JunctionView junctionView = new JunctionView(junctionDTO);
                junctionViews.add(junctionView);
                laneGroup.getChildren().add(junctionView);
            }
            fitToContent();
        }

        // Add traffic light views only once
        if (tlViews.isEmpty()) {
            for (TrafficLightDTO trafficLightDTO : state.getTrafficLights()) {
                TLView tlView = new TLView(trafficLightDTO);
                tlViews.add(tlView);
                tlView.toFront();
                mapGroup.getChildren().add(tlView);
            }
            fitToContent();
        }
    }

    /**
     * Synchronizes vehicle views with the simulation state and applies filtering.
     */
    private void updateVehicleViews() {
        List<VehicleDTO> activeVehicles = state.getVehicles();
        Set<String> activeIds = activeVehicles.stream()
                .map(VehicleDTO::getId)
                .collect(Collectors.toSet());

        // 1. Remove vehicleViews that are no longer present or are filtered out
        List<VehicleView> toRemove = vehicleViews.stream()
                .filter(v -> !activeIds.contains(v.getVehicle().getId()) || !vehicleFilterPredicate.test(v.getVehicle()))
                .toList();

        mapGroup.getChildren().removeAll(toRemove);
        vehicleViews.removeAll(toRemove);

        // 2. Map remaining views for efficient lookup
        Map<String, VehicleView> existingViewsMap = vehicleViews.stream()
                .collect(Collectors.toMap(v -> v.getVehicle().getId(), v -> v));

        // 3. Update existing or add new vehicle views
        for (VehicleDTO dto : activeVehicles) {
            if (!vehicleFilterPredicate.test(dto)) continue;


            VehicleView vehicleView = existingViewsMap.get(dto.getId());

            if (dto.isArrived()) {
                if (vehicleView != null) {
                    mapGroup.getChildren().remove(vehicleView);
                    vehicleViews.remove(vehicleView);
                }
                continue;
            }

            if (vehicleView != null) {
                vehicleView.update();
            } else {
                VehicleView newVehicle = new VehicleView(dto);
                vehicleViews.add(newVehicle);
                mapGroup.getChildren().add(newVehicle);
            }
        }
    }

    /**
     * Updates the visual representation of all traffic lights.
     */
    private void updateTrafficLightViews() {
        for (TLView tlView : tlViews) {
            tlView.update();
        }
    }

    /**
     * Adjusts the view to fit all content within the visible area.
     * Calculates scale and translation based on the bounds of all map elements.
     */
    public void fitToContent() {
        logger.info("Fitting MapView2D to Pane...");

        if (staticMapBounds == null) return;

        double contentWidth = staticMapBounds.getWidth();
        double contentHeight = staticMapBounds.getHeight();

        double viewWidth = getWidth();
        double viewHeight = getHeight();

        if (viewWidth <= 0 || viewHeight <= 0) return;

        // Calculate scale factor
        double scaleFactor = Math.min(viewWidth / contentWidth, viewHeight / contentHeight) * 0.9;

        scale.setX(scaleFactor);
        scale.setY(-scaleFactor);

        // Center the view based on the static bounds
        double mapMidX = staticMapBounds.getMinX() + contentWidth / 2.0;
        double mapMidY = staticMapBounds.getMinY() + contentHeight / 2.0;

        translate.setX((viewWidth / 2.0) - (mapMidX * scaleFactor));
        translate.setY((viewHeight / 2.0) + (mapMidY * scaleFactor));

        updateCulling();
    }

    /**
     * Sets up user controls for panning and zooming the map view.
     * Panning is implemented via mouse dragging, zooming via mouse wheel.
     */
    private void createUserControls() {
        logger.info("Creating user controls...");

        this.setOnMousePressed(event -> {
            dragging = true;
            lastX = event.getX();
            lastY = event.getY();
        });

        this.setOnMouseDragged(event -> {
            if (dragging) {
                translate.setX(translate.getX() + (event.getX() - lastX));
                translate.setY(translate.getY() + (event.getY() - lastY));
                lastX = event.getX();
                lastY = event.getY();
                updateCulling();
            }
        });

        this.setOnMouseReleased(_ -> dragging = false);

        addEventFilter(ScrollEvent.SCROLL, event -> {
            laneGroup.setCache(false);

            double zoomFactor = (event.getDeltaY() > 0) ? 1.2 : 0.8;
            double oldScale = scale.getX();
            double newScale = Math.clamp(oldScale * zoomFactor, 0.05, 5.0);

            double f = (newScale / oldScale) - 1;
            double dx = (event.getX() - translate.getX());
            double dy = (event.getY() - translate.getY());

            scale.setX(newScale);
            scale.setY(-newScale);
            translate.setX(translate.getX() - f * dx);
            translate.setY(translate.getY() - f * dy);

            laneGroup.setCache(true);
            updateCulling();
        });
    }

    /**
     * Hides lanes that are out of bounds to skip rendering which improves the performance.
     */
    private void updateCulling() {
        Bounds viewportBounds = getLayoutBounds();
        Bounds localViewport = mapGroup.parentToLocal(viewportBounds);

        for (LaneView lane : laneViews) {
            lane.setVisible(lane.getBoundsInParent().intersects(localViewport));
        }
        for (JunctionView junction : junctionViews) {
            junction.setVisible(junction.getBoundsInParent().intersects(localViewport));
        }
        for (VehicleView vehicleView : vehicleViews) {
            vehicleView.setVisible(vehicleView.getBoundsInParent().intersects(localViewport));
        }
        for (TLView tlView : tlViews) {
            tlView.setVisible(tlView.getBoundsInParent().intersects(localViewport));
        }
    }

    /**
     * Sets the predicate to filter the vehicles and forces a rebuild to update the map.
     * This Method is called by the FilterView after applying filters.
     *
     * @param vehicleFilter the predicate containing the filter logic.
     */
    public void setVehicleFilterPredicate(Predicate<VehicleDTO> vehicleFilter) {
        this.vehicleFilterPredicate = vehicleFilter;
        updateView();
    }
}