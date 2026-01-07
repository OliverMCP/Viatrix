package de.fhfrankfurt.viatrix.filter.factory;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterGroup;
import de.fhfrankfurt.viatrix.filter.model.FilterRequest;
import de.fhfrankfurt.viatrix.filter.model.FilterType;
import de.fhfrankfurt.viatrix.filter.strategy.*;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class FilterPredicateFactory {
    private static final Map<FilterType, FilterStrategy> strategies = Map.of(
            FilterType.VTYPE, new VTypeFilter(),
            FilterType.VCLASS, new VClassFilter(),
            FilterType.COLOR, new ColorFilter(),
            FilterType.SPEED, new SpeedFilter()
    );

    public static Predicate<VehicleDTO> createPredicate(List<FilterGroup> filterGroups) {

        Predicate<VehicleDTO> combinedGroups = vehicleDTO -> false;
        for (FilterGroup group : filterGroups) {

            Predicate<VehicleDTO> combinedRequests = vehicleDTO -> true;
            for (FilterRequest request : group.getRequestList()) {

                FilterStrategy filterStrategy = strategies.get(request.getType());
                Predicate<VehicleDTO> newPredicate = filterStrategy.buildFilter(request.getOperator(), request.getValue());
                combinedRequests = combinedRequests.and(newPredicate);
            }

            combinedGroups = combinedGroups.or(combinedRequests);
        }

        return combinedGroups;
    }
}
