package de.fhfrankfurt.viatrix.gui.view.filter;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.filter.factory.FilterPredicateFactory;
import de.fhfrankfurt.viatrix.filter.model.FilterGroup;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.logging.Logger;

/**
 * The root UI component for the filtering system.
 * Manages multiple {@link FilterGroupView} instances and triggers the application of filter logic.
 */
public class FilterView extends VBox {
    private final Logger logger = Logger.getLogger(this.getClass().getName());

    private final List<FilterGroupView> filterGroupViews = new ArrayList<>();

    private final HBox buttonContainer;

    /**
     * Constructs a FilterView.
     * Initializes the view with an "Add Group" and "Apply Filter" button.
     */
    public FilterView() {
        // Create Buttons
        Button addFilterGroupButton = new Button("Add Group");
        Button removeFilterGroupButton = new Button("Remove Last");
        Button applyFiltersButton = new Button("Apply");

        // Style button-container
        this.buttonContainer = new HBox(addFilterGroupButton, removeFilterGroupButton, applyFiltersButton);
        this.buttonContainer.setAlignment(Pos.TOP_RIGHT);
        this.buttonContainer.setPrefWidth(getBoundsInParent().getWidth());
        this.buttonContainer.setPadding(new Insets(6,0,0,0));
        this.buttonContainer.setSpacing(12.0);

        // Add buttons and set padding
        this.getChildren().addAll(buttonContainer);
        this.setSpacing(10.0);
        this.setPadding(new Insets(6));

        // Define ActionEvents for buttons
        addFilterGroupButton.setOnAction(_ -> addFilterGroup());
        removeFilterGroupButton.setOnAction(_ -> removeFilterGroup());
        applyFiltersButton.setOnAction(_ -> applyFilters());
    }

    /**
     * Gathers all filter groups, generates a combined predicate,
     * and applies it to the simulation state.
     */
    private void applyFilters() {
        logger.info("Applying filters...");

        List<FilterGroup> allFilterGroups = new ArrayList<>();
        for (FilterGroupView groupView : filterGroupViews) {
            allFilterGroups.add(groupView.getFilterGroup());
        }
        Predicate<VehicleDTO> combinedFilter = FilterPredicateFactory.createPredicate(allFilterGroups);
        SimulationManager.getInstance().getMapView().setVehicleFilterPredicate(combinedFilter);
    }

    /**
     * Removes the last group container of the filter view.
     */
    private void removeFilterGroup() {
        if (filterGroupViews.isEmpty()) return;
        filterGroupViews.removeLast();
        initLayout();
    }

    /**
     * Adds a new group container to the filter view.
     * Groups are evaluated with OR logic against each other.
     */
    private void addFilterGroup() {
        FilterGroupView newFilterGroup = new FilterGroupView();
        filterGroupViews.add(newFilterGroup);
        initLayout();
    }

    /**
     * Rebuilds the UI based on the current list of groups and places the button container at the end.
     */
    private void initLayout() {
        this.getChildren().clear();
        this.getChildren().addAll(filterGroupViews);
        this.getChildren().add(buttonContainer);
    }
}
