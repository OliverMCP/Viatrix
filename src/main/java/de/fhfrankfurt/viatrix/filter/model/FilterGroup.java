package de.fhfrankfurt.viatrix.filter.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Container class that groups multiple {@link FilterRequest} objects.
 * Logic: All requests within a group are typically treated as a single logical unit.
 */
public class FilterGroup {
    private final List<FilterRequest> requestList = new ArrayList<>();

    /**
     * Default constructor.
     */
    public FilterGroup() {
    }

    /**
     * Retrieves the list of all filter requests in this group.
     * @return The request list.
     */
    public List<FilterRequest> getRequestList() {
        return this.requestList;
    }

    /**
     * Adds a filter request to this group.
     * @param requests The request to add.
     */
    public void addRequest(FilterRequest requests) {
        this.requestList.add(requests);
    }
}