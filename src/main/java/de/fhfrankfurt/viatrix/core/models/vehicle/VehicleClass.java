package de.fhfrankfurt.viatrix.core.models.vehicle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Enum representing different classes of vehicles and their emission/fuel parameters.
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
 * <p>Each vehicle class has associated parameters to calculate fuel consumption and
 * CO2 emissions locally, without querying SUMO/TraCI.</p>
 *
 * <p>The parameters include:</p>
 * <ul>
 *     <li>fuelBase – base fuel consumption coefficient</li>
 *     <li>fuelSpeed – linear coefficient for speed</li>
 *     <li>fuelSpeedSq – quadratic coefficient for speed</li>
 *     <li>fuelAccel – coefficient for acceleration impact</li>
 *     <li>co2Factor – grams of CO2 emitted per unit of fuel</li>
 * </ul>
 *
 * <p>This allows the simulation to calculate fuel and emissions locally, avoiding
 * performance bottlenecks from querying external services.</p>
 *
 * Usage example:
 * <pre>
 * VehicleEmissionParams params = vehicle.getVehicleClass().getEmissionParams();
 * double fuelDelta = params.fuelBase() + params.fuelSpeed() * speed + ...;
 * </pre>
 *
 * @author Oliver
 */
public enum VehicleClass {

    /** Standard passenger vehicles */
    PASSENGER(new VehicleEmissionParams(0.2, 0.01, 0.0005, 0.02, 3.09)),

    /** Vehicles used as taxis */
    TAXI(new VehicleEmissionParams(0.22, 0.011, 0.00055, 0.022, 3.09)),

    /** Vehicles used for delivery purposes */
    DELIVERY(new VehicleEmissionParams(0.3, 0.015, 0.0008, 0.03, 3.17)),

    /** Heavy-duty trucks */
    TRUCK(new VehicleEmissionParams(0.5, 0.03, 0.0015, 0.06, 3.17)),

    /** Public or private buses */
    BUS(new VehicleEmissionParams(0.45, 0.028, 0.0012, 0.05, 3.17)),

    /** Long-distance coaches */
    COACH(new VehicleEmissionParams(0.48, 0.029, 0.0013, 0.055, 3.17)),

    /** Two-wheeled motorized vehicles */
    MOTORCYCLE(new VehicleEmissionParams(0.1, 0.008, 0.0003, 0.015, 3.09)),

    /** Emergency vehicles like ambulances or fire trucks */
    EMERGENCY(new VehicleEmissionParams(0.35, 0.02, 0.001, 0.04, 3.09)),

    /** Vehicles used by authorities, e.g., police cars */
    AUTHORITY(new VehicleEmissionParams(0.3, 0.018, 0.0009, 0.035, 3.09)),

    /** Other or unspecified vehicle types */
    OTHER(new VehicleEmissionParams(0.25, 0.015, 0.0007, 0.03, 3.1)),

    /** Street trams */
    TRAM(new VehicleEmissionParams(0, 0, 0, 0, 0)),

    /** Bicycles treated as vehicles in SUMO */
    BICYCLE(new VehicleEmissionParams(0, 0, 0, 0, 0)),

    /** Trains or rail vehicles */
    RAIL(new VehicleEmissionParams(0.05, 0.002, 0.0001, 0.01, 3.09)),

    /** Hybrid tram-bus vehicles */
    TRAM_BUS(new VehicleEmissionParams(0.45, 0.028, 0.0012, 0.05, 3.17)),

    /** Trailers attached to trucks */
    TRAILER(new VehicleEmissionParams(0, 0, 0, 0, 0)),

    /** Tram-train vehicles (mixed tram/rail usage). */
    TRAM_TRAIN(new VehicleEmissionParams(0.4, 0.02, 0.001, 0.04, 3.17)),

    /** Bus-tram hybrid class. */
    BUS_TRAM(new VehicleEmissionParams(0.45, 0.028, 0.0012, 0.05, 3.17)),

    /** Special or unusual vehicle types. */
    SPECIAL(new VehicleEmissionParams(0, 0, 0, 0, 0)),

    /** Electric vehicles (zero local fuel/emission params). */
    ELECTRIC_VEHICLE(new VehicleEmissionParams(0, 0, 0, 0, 0)),

    /** Emergency buses (buses with emergency role). */
    EMERGENCY_BUS(new VehicleEmissionParams(0.35, 0.02, 0.001, 0.04, 3.09)),

    /** Electrically assisted bicycles. */
    BICYCLE_ELECTRIC(new VehicleEmissionParams(0, 0, 0, 0, 0)),

    /** Light trucks / small rigid trucks. */
    TRUCK_LIGHT(new VehicleEmissionParams(0.35, 0.02, 0.001, 0.035, 3.17)),

    /** Ships or boats */
    SHIP(new VehicleEmissionParams(0, 0, 0, 0, 0));

    private final VehicleEmissionParams emissionParams;

    /**
     * Constructor for the vehicle class.
     *
     * @param emissionParams the emission/fuel parameters for this vehicle class
     */
    VehicleClass(VehicleEmissionParams emissionParams) {
        this.emissionParams = emissionParams;
    }

    /**
     * Returns the emission/fuel parameters for this vehicle class.
     *
     * @return the {@link VehicleEmissionParams} associated with this vehicle class
     */
    public VehicleEmissionParams getEmissionParams() {
        return emissionParams;
    }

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

    /**
     * Get a List of Strings containing all VehicleClasses in lowercase.
     * @return the List of VehicleClasses.
     */
    public static List<String> toList() {
        List<String> list = new ArrayList<>();
        for (VehicleClass vc : VehicleClass.values()) {
            list.add(vc.name().toLowerCase());
        }
        return list;
    }

    /**
     * Maps a SUMO vClass string to the corresponding enum value.
     *
     * @param value SUMO vClass string
     * @return matching VehicleClass or null
     */
    public static VehicleClass fromSumoValue(String value) {
        if (value == null) return null;

        return Arrays.stream(values())
                .filter(v -> v.name().equalsIgnoreCase(value))
                .findFirst()
                .orElse(null);
    }

    /**
     * Converts this enum value to a SUMO-compatible vClass string.
     *
     * @return lowercase SUMO vClass
     */
    public String toSumoValue() {
        return name().toLowerCase();
    }
}
