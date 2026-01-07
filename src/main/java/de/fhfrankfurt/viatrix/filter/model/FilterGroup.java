package de.fhfrankfurt.viatrix.filter.model;

import java.util.ArrayList;
import java.util.List;

public class FilterGroup {
    private final List<FilterRequest> requestList = new ArrayList<>();

    public FilterGroup() {
    }

    public List<FilterRequest> getRequestList() {
        return this.requestList;
    }

    public void addRequest(FilterRequest requests) {
        this.requestList.add(requests);
    }
}
