package de.fhfrankfurt.viatrix.gui.view.filter;

import de.fhfrankfurt.viatrix.filter.model.FilterGroup;
import de.fhfrankfurt.viatrix.filter.model.FilterRequest;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * A container for multiple FilterRowViews representing a logical 'AND' group.
 */
public class FilterGroupView extends VBox {
    private final List<FilterRowView> filterRows = new ArrayList<>();
    private final HBox buttonContainer = new HBox();
    private final Button addFilterButton;
    private final Button deleteFilterButton;

    /**
     * Constructs the FilterGroupView with controls to manage rows.
     */
    public FilterGroupView() {
        this.addFilterButton = new Button("Add Filter");
        this.deleteFilterButton = new Button("Remove Last");

        this.addFilterButton.setOnAction(_ -> addFilterRow());
        this.deleteFilterButton.setOnAction(_ -> deleteFilterRow());

        this.buttonContainer.getChildren().setAll(deleteFilterButton, addFilterButton);
        this.buttonContainer.setSpacing(12);
        this.buttonContainer.setPadding(new Insets(0, 0, 6, 0));
        this.buttonContainer.setAlignment(Pos.TOP_RIGHT);

        this.setStyle("-fx-border-color: gray; -fx-border-width: 1; -fx-border-radius: 5;");
        this.getChildren().add(buttonContainer);
        this.setSpacing(6);
        this.setPadding(new Insets(10));
    }

    /**
     * Adds a new FilterRowView to this specific group.
     */
    public void addFilterRow() {
        filterRows.add(new FilterRowView());
        initLayout();
    }

    /**
     * Removes the most recently added filter row from the group.
     */
    private void deleteFilterRow() {
        if (!filterRows.isEmpty()) {
            filterRows.removeLast();
            initLayout();
        }
    }

    /**
     * Refreshes the internal layout of the group.
     */
    private void initLayout() {
        this.getChildren().setAll(filterRows);
        this.getChildren().add(buttonContainer);
    }

    /**
     * Extracts all configured filter data from the rows into a model.
     * @return a FilterGroup containing all valid FilterRequests.
     */
    public FilterGroup getFilterGroup() {
        FilterGroup group = new FilterGroup();
        for (FilterRowView row : filterRows) {
            FilterRequest request = row.getFilterRequest();
            if (request != null) {
                group.addRequest(request);
            }
        }
        return group;
    }
}