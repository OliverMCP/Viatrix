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

public class FilterGroupView extends VBox {

    private final List<FilterRowView> filterRows = new ArrayList<>();
    private final HBox buttonContainer = new HBox();
    private final Button addFilterButton;
    private final Button deleteFilterButton;


    public FilterGroupView() {
        this.addFilterButton = new Button("Add Filter");
        this.deleteFilterButton = new Button("Remove Last");
        this.addFilterButton.setOnAction(_ -> addFilterRow());
        this.deleteFilterButton.setOnAction(_ -> deleteFilterRow());
        this.buttonContainer.getChildren().setAll(deleteFilterButton, addFilterButton);
        this.buttonContainer.setSpacing(12);
        this.buttonContainer.setPadding(new Insets(0, 0, 6, 0));
        this.buttonContainer.setAlignment(Pos.TOP_RIGHT);
        this.getChildren().add(buttonContainer);
        this.setSpacing(6);
        this.setPadding(new Insets(6));
    }

    private void deleteFilterRow() {
        if (filterRows.isEmpty()) return;
        filterRows.removeLast();
        initLayout();
    }

    public void addFilterRow() {
        filterRows.add(new FilterRowView());
        this.getChildren().setAll(filterRows);
        initLayout();
    }

    private void initLayout() {
        this.getChildren().setAll(filterRows);
        this.getChildren().add(buttonContainer);
    }

    public FilterGroup getFilterGroup() {
        FilterGroup group = new FilterGroup();
        for (FilterRowView filterRow : filterRows) {
            FilterRequest request = filterRow.getFilterRequest();
            if (request == null) continue;
            group.addRequest(request);
        }
        return group;
    }


}
