package de.fhfrankfurt.viatrix.filter.factory;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterGroup;
import de.fhfrankfurt.viatrix.filter.model.FilterRequest;
import de.fhfrankfurt.viatrix.filter.model.FilterType;
import de.fhfrankfurt.viatrix.filter.strategy.*;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Factory class responsible for compiling GUI filter structures into executable Java Predicates.
 */
public class FilterPredicateFactory {
    private static final Map<FilterType, FilterStrategy> strategies = Map.of(
            FilterType.VTYPE, new VTypeFilter(),
            FilterType.VCLASS, new VClassFilter(),
            FilterType.COLOR, new ColorFilter(),
            FilterType.SPEED, new SpeedFilter(),
            FilterType.LANE, new LaneFilter(),
            FilterType.POS_X, new PositionXFilter(),
            FilterType.POS_Y, new PositionYFilter()
    );

    /**
     * Creates a combined {@link Predicate} from a list of {@link FilterGroup}s.
     * Internal Logic:
     * - Requests inside a group are combined using 'AND'.
     * - Multiple groups are combined using 'OR'.
     *
     * @param filterGroups The list of groups defined in the UI.
     * @return A single predicate to filter {@link VehicleDTO}s.
     */
    public static Predicate<VehicleDTO> createPredicate(List<FilterGroup> filterGroups) {

        // Edge case: If there is no filter to be applied (reset filters)
        if (filterGroups == null || filterGroups.isEmpty()) return vehicle -> true;

        // Default: Start with false (for OR combination)
        Predicate<VehicleDTO> combinedGroups = vehicleDTO -> false;

        for (FilterGroup group : filterGroups) {

            // Default: Start with true (for AND combination)
            Predicate<VehicleDTO> combinedRequests = vehicleDTO -> true;

            for (FilterRequest request : group.getRequestList()) {
                FilterStrategy filterStrategy = strategies.get(request.getType());
                Predicate<VehicleDTO> newPredicate = filterStrategy.buildFilter(request.getOperator(), request.getValue());

                // Requests within a group use AND
                combinedRequests = combinedRequests.and(newPredicate);
            }

            // Groups use OR
            combinedGroups = combinedGroups.or(combinedRequests);
        }

        return combinedGroups;
    }
}