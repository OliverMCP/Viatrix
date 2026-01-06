package de.fhfrankfurt.viatrix.filter.factory;

import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.filter.model.FilterGroup;
import de.fhfrankfurt.viatrix.filter.model.FilterRequest;
import de.fhfrankfurt.viatrix.filter.model.FilterType;
import de.fhfrankfurt.viatrix.filter.strategy.*;

import java.security.InvalidParameterException;
import java.util.List;
import java.util.function.Predicate;

public class FilterPredicateFactory {

    public static Predicate<VehicleDTO> createPredicate(List<FilterGroup> filterGroups) {
        Predicate<VehicleDTO> combinedGroups = vehicleDTO -> true;

        for (FilterGroup group : filterGroups) {
            Predicate<VehicleDTO> combinedRequests = vehicleDTO -> true;

            for (FilterRequest<?> request : group.getRequestList()) {
                Predicate<VehicleDTO> newPredicate;
                FilterStrategy filterStrategy;

                switch (request.getType()) {
                    case FilterType.COLOR: {
                        filterStrategy = new ColorFilter();
                        newPredicate = filterStrategy.buildFilter(request.getOperator(), request.getValue());
                        break;
                    }
                    case FilterType.SPEED: {
                        filterStrategy = new SpeedFilter();
                        newPredicate = filterStrategy.buildFilter(request.getOperator(), request.getValue());
                        break;
                    }
                    case FilterType.VCLASS: {
                        filterStrategy = new VClassFilter();
                        newPredicate = filterStrategy.buildFilter(request.getOperator(), request.getValue());
                        break;
                    }
                    case FilterType.VTYPE: {
                        filterStrategy = new VTypeFilter();
                        newPredicate = filterStrategy.buildFilter(request.getOperator(), request.getValue());
                        break;
                    }
                    default: throw new InvalidParameterException("Invalid Parameter. Make sure FilterType is never null");
                }

                combinedRequests = combinedRequests.and(newPredicate);
            }
            combinedGroups = combinedGroups.or(combinedRequests);
        }

        return combinedGroups;
    }
}
