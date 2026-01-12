package de.fhfrankfurt.viatrix.core.models.vehicle;

import de.tudresden.sumo.objects.SumoPosition2D;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.paint.Color;

/**
 * Represents a SUMO vehicle and stores commonly used simulation parameters and
 * runtime state for that vehicle.
 *
 * <p>The class acts as a simple data holder (POJO) for vehicle-related attributes
 * used by the simulation. It provides fluent setters to make construction and
 * updates concise, and standard getters to access stored values.</p>
 *
 * <p>Fields include identifiers, type and route information, dynamic state such
 * as position and speed, and appearance information like color.</p>
 *
 * <br />
 * <p><b>Usage:</b></p>
 * <pre>
 * VehicleRecord v = new VehicleRecord("veh1")
 *     .setRouteId("r1")
 *     .setDepart(0)
 *     .setSpeed(13.9);
 * </pre>
 *
 * @author Oliver
 */
public class VehicleDTO {
    /** Unique vehicle identifier. */
    private String id;

    /** Vehicle type descriptor. */
    private VehicleType vehicleType;

    /** Identifier of the route this vehicle will follow (optional). */
    private String routeId;

    /** Departure time (simulation time unit) for the vehicle. */
    private String depart;

    /** Current or planned speed for the vehicle (m/s). */
    private DoubleProperty speed = new SimpleDoubleProperty();

    /** Current 2D position of the vehicle in the simulation. */
    private DoubleProperty x = new SimpleDoubleProperty();
    private DoubleProperty y = new SimpleDoubleProperty();

    /** Identifier of the lane the vehicle is currently on. */
    private StringProperty laneId = new SimpleStringProperty();

    /** Longitudinal position along the lane (meters). */
    private double lanePos;

    /** Orientation angle of the vehicle (degrees). */
    private double angle;

    /** Visual color used for rendering the vehicle. */
    private Color color = Color.WHITE;

    private Boolean arrived = false;

    /**
     * Create a new VehicleRecord with the given identifier.
     *
     * @param id unique id of the vehicle
     */
    public VehicleDTO(String id) {
        this.id = id;
    }

    //region JavaBean Get-/Set-Methods

    /**
     * Set the vehicle identifier.
     *
     * @param id new id
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setId(String id) {
        this.id = id;
        return this;
    }

    /**
     * Get the vehicle identifier.
     *
     * @return vehicle id
     */
    public String getId() {
        return id;
    }

    /**
     * Set the vehicle type descriptor.
     *
     * @param vehicleType vehicle type
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
        return this;
    }

    /**
     * Get the vehicle type descriptor.
     *
     * @return vehicle type
     */
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    /**
     * Set the route id assigned to this vehicle.
     *
     * @param routeId route identifier
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setRouteId(String routeId) {
        this.routeId = routeId;
        return this;
    }

    /**
     * Get the route id assigned to this vehicle.
     *
     * @return route id or {@code null} if not set
     */
    public String getRouteId() {
        return routeId;
    }

    /**
     * Set the departure time for this vehicle (simulation time unit).
     *
     * @param entryTime departure time
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setDepart(String entryTime) {
        this.depart = entryTime;
        return this;
    }

    /**
     * Get the departure time of this vehicle.
     *
     * @return departure time
     */
    public String getDepart() {
        return depart;
    }

    /**
     * Set the current or planned speed for the vehicle (m/s).
     *
     * @param speed speed in m/s
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setSpeed(double speed) {
        this.speed.set(speed);
        return this;
    }

    /**
     * Get the current or planned speed for the vehicle (m/s).
     *
     * @return speed in m/s
     */
    public double getSpeed() {
        return speed.getValue();
    }

    public ObservableValue<String> speedProperty() {
        return speed.asString();
    }

    /**
     * Set the absolute 2D position object for this vehicle.
     *
     * @param position SumoPosition2D instance describing x/y coordinates
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setPosition(SumoPosition2D position) {
        x.set(position.x);
        y.set(position.y);
        return this;
    }

    /**
     * Set the X coordinate of the vehicle.
     *
     * @param x new X coordinate
     * @return this VehicleRecord (fluent)
     * @throws NullPointerException if {@code position} is {@code null}
     */
    public VehicleDTO setX(double x) {
        this.x.set(x);
        return this;
    }

    /**
     * Get the X coordinate of the vehicle.
     *
     * @return X coordinate
     * @throws NullPointerException if {@code position} is {@code null}
     */
    public double getX() {
        if (this.x == null) return 0;
        return x.getValue();
    }

    /**
     * The x-position of the vehicle as an observable value.
     * The GUI calls this method to monitor vehicle data.
     *
     * @return the ObservableValue of the x-coordinate.
     */
    public ObservableValue<String> xProperty() {
        return x.asString();
    }

    /**
     * Set the Y coordinate of the vehicle.
     *
     * @param y new Y coordinate
     * @return this VehicleRecord (fluent)
     * @throws NullPointerException if {@code position} is {@code null}
     */
    public VehicleDTO setY(double y) {
        this.y.set(y);
        return this;
    }

    /**
     * Get the Y coordinate of the vehicle.
     *
     * @return Y coordinate
     * @throws NullPointerException if {@code position} is {@code null}
     */
    public double getY() {
        // Return 0 if position is not set to avoid race conditions,
        // Sometimes vehicles are created without position initially, and the thread wants to read it (e.g. for rendering)
        if (this.y == null) return 0;
        return y.getValue();
    }

    /**
     * The y-position of the vehicle as an observable value.
     * The GUI calls this method to monitor vehicle data.
     *
     * @return the ObservableValue of the y-coordinate.
     */
    public ObservableValue<String> yProperty() {
        return y.asString();
    }

    /**
     * Set the longitudinal position along the lane (meters).
     *
     * @param lanePos longitudinal lane position
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setLanePos(double lanePos) {
        this.lanePos = lanePos;
        return this;
    }

    /**
     * Get the longitudinal position along the lane (meters).
     *
     * @return lane position in meters
     */
    public double getLanePos() {
        return lanePos;
    }

    /**
     * Set the id of the lane the vehicle occupies.
     *
     * @param laneId lane identifier
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setLaneId(String laneId) {
        this.laneId.set(laneId);
        return this;
    }

    /**
     * Get the id of the lane the vehicle occupies.
     *
     * @return lane id or {@code null} if not set
     */
    public String getLaneId() {
        return laneId.getValue();
    }

    /**
     * The lane of the vehicle as a property.
     * The GUI calls this method to monitor vehicle data.
     *
     * @return the ObservableValue of the y-coordinate.
     */
    public StringProperty laneProperty() {
        return laneId;
    }

    /**
     * Set the vehicle orientation angle in degrees.
     *
     * @param angle orientation angle
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setAngle(double angle) {
        this.angle = angle;
        return this;
    }

    /**
     * Get the vehicle orientation angle in degrees.
     *
     * @return orientation angle
     */
    public double getAngle() {
        return angle;
    }

    /**
     * Set the display color for the vehicle.
     *
     * @param color Color used for rendering
     * @return this VehicleRecord (fluent)
     */
    public VehicleDTO setColor(Color color) {
        this.color = color;
        return this;
    }

    /**
     * Get the display color for the vehicle.
     *
     * @return Color or {@code null} if not set
     */
    public Color getColor() {
        return color;
    }

    /**
     * Check if the vehicle has arrived its destination.
     * @return true if arrived
     */
    public Boolean isArrived() {
        return arrived;
    }

    /**
     * Set the arrived attribute. This method is called after a vehicle arrived its destination.
     * @param arrived true if it is arrived.
     * @return the copy of the vehicle.
     */
    public VehicleDTO setArrived(Boolean arrived) {
        this.arrived = arrived;
        return this;
    }
    //endregion

    /**
     * Creates a new Copy of the vehicle.
     *
     * @return the copy of the vehicle.
     */
    public VehicleDTO copy() {
        VehicleDTO copy = new VehicleDTO(this.id);
        copy.setColor(this.color);
        copy.setRouteId(this.routeId);
        copy.setDepart(this.depart);
        copy.setVehicleType(this.vehicleType);
        return copy;
    }
}
