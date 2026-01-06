package de.fhfrankfurt.viatrix.gui.view.filter;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class FilterView extends VBox {
    private final List<FilterGroupView> filterGroupViews = new ArrayList<>();

    private final HBox buttonContainer;
    private final Button addFilterGroupButton, removeFilterGroupButton, applyFiltersButton;

    public FilterView() {
        this.addFilterGroupButton = new Button("Add Group");
        this.removeFilterGroupButton = new Button("Remove Last");
        this.applyFiltersButton = new Button("Apply");
        this.buttonContainer = new HBox(addFilterGroupButton, removeFilterGroupButton, applyFiltersButton);
        this.buttonContainer.setSpacing(12.0);
        this.buttonContainer.setPadding(new Insets(6,0,0,0));
        this.setPadding(new Insets(6));
        this.buttonContainer.setPrefWidth(getBoundsInParent().getWidth());
        this.buttonContainer.setAlignment(Pos.TOP_RIGHT);
        this.getChildren().addAll(buttonContainer);
        addFilterGroupButton.setOnAction(actionEvent -> addFilterGroup());
        removeFilterGroupButton.setOnAction(actionEvent -> removeFilterGroup());
        applyFiltersButton.setOnAction(actionEvent -> applyFilters());
    }

    private void applyFilters() {
        // TODO
    }

    private void removeFilterGroup() {
        if (filterGroupViews.isEmpty()) return;
        filterGroupViews.removeLast();
        initLayout();
    }

    private void addFilterGroup() {
        FilterGroupView newFilterGroup = new FilterGroupView();
        filterGroupViews.add(newFilterGroup);
        initLayout();
    }

    private void initLayout() {
        this.getChildren().clear();
        this.getChildren().addAll(filterGroupViews);
        this.getChildren().add(buttonContainer);
    }
}
