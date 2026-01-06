package de.fhfrankfurt.viatrix.filter.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class FilterGroup {
    private List<FilterRequest<?>> requestList = new ArrayList<>();

    public FilterGroup() {
    }

    public List<FilterRequest<?>> getRequestList() {
        return this.requestList;
    }

    public void setRequestList(Collection<FilterRequest<?>> requests) {
        this.requestList = new ArrayList<>(requests);
    }

    public void addRequest(FilterRequest<?> requests) {
        this.requestList.add(requests);
    }

    public void removeRequest(FilterRequest<?> request) {
        this.requestList.remove(request);
    }
}
