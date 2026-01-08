package de.fhfrankfurt.viatrix.core.models.vehicle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

/**
 * Enum representing different classes of vehicles.
 *
 * <p>Vehicle classes include:</p>
 * <ul>
 *   <li>PASSENGER: Standard passenger vehicles.</li>
 *   <li>EMERGENCY: Emergency vehicles such as ambulances or fire trucks.</li>
 *   <li>AUTHORITY: Vehicles used by authorities, e.g., police cars.</li>
 *   <li>TAXI: Vehicles used as taxis.</li>
 *   <li>BUS: Public or private buses.</li>
 *   <li>DELIVERY: Vehicles used for delivery purposes.</li>
 *   <li>TRUCK: Heavy-duty trucks.</li>
 *   <li>COACH: Long-distance buses or coaches.</li>
 *   <li>MOTORCYCLE: Two-wheeled motorized vehicles.</li>
 *   <li>OTHER: Any other type of vehicle not listed above.</li>
 * </ul>
 *
 * <p>This enum can be used to categorize vehicles in traffic simulations or management systems.</p>
 *
 * @author Oliver Priewe
 */
public enum VehicleClass {
    /** Standard passenger vehicles. */
    PASSENGER,
    /** Emergency vehicles such as ambulances or fire trucks. */
    EMERGENCY,
    /** Vehicles used by authorities, e.g., police cars. */
    AUTHORITY,
    /** Vehicles used as taxis. */
    TAXI,
    /** Public or private buses. */
    BUS,
    /** Vehicles used for delivery purposes. */
    DELIVERY,
    /** Heavy-duty trucks. */
    TRUCK,
    /** Long-distance buses or coaches. */
    COACH,
    /** Two-wheeled motorized vehicles. */
    MOTORCYCLE,
    /** Any other type of vehicle not listed above. */
    OTHER;

    /**
     * Converts the VehicleClass enum values to an ObservableList of their names.
     *
     * @return An ObservableList containing the names of all VehicleClass enum values.
     */
    public static ObservableList<String> toObservableList() {
        ObservableList<String> list = FXCollections.observableArrayList();
        for (VehicleClass vc : VehicleClass.values()) {
            list.add(vc.name());
        }
        return list;
    }

    public static List<String> toList() {
        List<String> list = new ArrayList<>();
        for (VehicleClass vc : VehicleClass.values()) {
            list.add(vc.name().toLowerCase());
        }
        return list;
    }
}