package de.fhfrankfurt.viatrix.gui.view;

import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * MapView2D is a JavaFX Pane that provides a 2D view of the simulation map.
 * It supports zooming and panning, and displays lanes and vehicles based on the simulation state.
 * @autor Oliver
 */
public class MapView2D extends Pane {
    private final Logger logger = Logger.getLogger(MapView2D.class.getName());

    @FXML
    BorderPane mainBorderPane;

    // For simulation objects
    private final List<VehicleView> vehicles = new ArrayList<>();
    private final List<LaneView> lanes = new ArrayList<>();
    private final Group mapGroup = new Group();

    // For user controls
    private final Translate translate = new Translate();
    private final Scale scale = new Scale();
    private double lastX, lastY;
    private boolean dragging = false;

    private final Rectangle clip = new Rectangle(); // clipping rectangle

    private final SimulationState state;

    /**
     * Constructs a MapView2D instance with zoom and pan capabilities.
     */
    public MapView2D(SimulationState state) {

        // CSS Background colors
        setStyle("-fx-background-color: #31363F;"); // dark gray
        setStyle("-fx-background-color: #EEEEEE;");

        scale.setY(-1); // invert Y axis for typical map coordinates
        mapGroup.getTransforms().addAll(translate, scale);

        this.getChildren().add(mapGroup); // add map group to the pane

        setClip(clip); // apply clipping to the pane so content doesn't overflow
        this.state = state;
        createUserControls(); // set up zoom and pan
    }

    /**
     * Updates the clipping rectangle to match the current size of the pane.
     */
    private void updateClip() {
        clip.setWidth(getWidth());
        clip.setHeight(getHeight());
    }

    /**
     * Builds or updates the map view based on the current simulation state.
     * It adds lanes and vehicles to the view and updates their positions.
     */
    public void buildView() {
        logger.fine("Building MapView2D...");

        // Ensure the view size and clipping are up to date
        updateClip();
        // Add lanes only once
        if (lanes.isEmpty()) {
            for (LaneDTO lane : state.getLanes()) {
                LaneView laneView = new LaneView(lane);
                lanes.add(laneView);
                mapGroup.getChildren().add(laneView);
            }
            // Fit the view to content after adding lanes
            fitToContent();
        }
        List<VehicleDTO> allVehicles = state.getVehicles();

        if (vehicles.isEmpty()) {
            for (VehicleDTO vehicleDTO : allVehicles) {
                VehicleView vehicleView = new VehicleView(vehicleDTO);
                vehicles.add(vehicleView);
                mapGroup.getChildren().add(vehicleView);
            }
            return;
        }

        TraasWrapper wrapper = SimulationManager.getInstance().getTraasWrapper();
        wrapper.pollDynamicVehicleData(allVehicles);

        // Idea: Use a map for efficient lookup of existing vehicles by ID

        // Update or add vehicles
        Map<String, VehicleView> existingVehicles = vehicles.stream()
                .collect(Collectors.toMap(v -> v.getVehicle().getId(), v -> v));

        // Update existing vehicles and add new ones
        for (VehicleDTO vehicleDTO : state.getVehicles()) {
            VehicleView vehicleView = existingVehicles.get(vehicleDTO.getId());

            // Update vehicle if it already exists
            if (vehicleView != null) {
                vehicleView.update(vehicleDTO);
                continue;
            }

            // Else add new vehicle
            VehicleView newVehicle = new VehicleView(vehicleDTO);
            vehicles.add(newVehicle);
            mapGroup.getChildren().add(newVehicle);

        }

        // Remove vehicles that are no longer present in the simulation state
        vehicles.removeIf(v -> state.getVehicles().stream().noneMatch(rec -> rec.getId().equals(v.getVehicle().getId())));
    }

    /**
     * Adjusts the view to fit all content within the visible area.
     */
    public void fitToContent() {
        logger.fine("Fitting MapView2D to Pane...");

        // Avoid fitting if there is no content
        if (mapGroup.getChildren().isEmpty()) return;

        // Get resolution of all content in mapGroup
        Bounds bounds = mapGroup.getBoundsInParent();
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
        translate.setX(offsetX - bounds.getMinX() * scaleFactor);
        translate.setY(offsetY - bounds.getMinY() * scaleFactor);
    }

    /**
     * Sets up user controls for panning and zooming the map view.
     */
    private void createUserControls() {

        // Handle mouse press to start dragging
        this.setOnMousePressed(event -> {
            dragging = true;
            lastX = event.getX();
            lastY = event.getY();
        });

        // Handle dragging to move the view
        this.setOnMouseDragged(event -> {
            if (dragging) {
                double deltaX = event.getX() - lastX;
                double deltaY = event.getY() - lastY;
                translate.setX(translate.getX() + deltaX);
                translate.setY(translate.getY() + deltaY);
                lastX = event.getX();
                lastY = event.getY();
            }
        });

        // Stop dragging on mouse release
        this.setOnMouseReleased(event -> {
            dragging = false;
        });

        // Zooming with mouse scroll
        addEventFilter(ScrollEvent.SCROLL, event -> {
            // determine the zoom factor based on scroll direction
            double zoomFactor = (event.getDeltaY() > 0) ? 1.2 : 0.8;

            // get relative mouse position
            double mouseX = event.getX();
            double mouseY = event.getY();

            // Old Scale
            double oldScale = scale.getX();

            // New Scale
            double newScale = oldScale * zoomFactor;
            scale.setX(newScale);
            scale.setY(-newScale);

            // Get diffrence, so the zoom points to the mouse position
            double f = (newScale / oldScale) - 1;
            translate.setX(translate.getX() - f * (mouseX - translate.getX()));
            translate.setY(translate.getY() - f * (mouseY - translate.getY()));

        });
        logger.fine("User controls for MapView2D created.");
    }

}