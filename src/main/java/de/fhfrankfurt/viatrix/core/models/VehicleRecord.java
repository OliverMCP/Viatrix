package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.objects.SumoColor;
import de.tudresden.sumo.objects.SumoPosition2D;

/**
 * This Class represents a SUMO Vehicle with all important Parameters
 */
public class VehicleRecord {
    private String id;
    private VehicleType vehicleType;
    private String routeId;
    private int depart;
    private double speed;

    private SumoPosition2D position;
    private String laneId;
    private double lanePos;
    private double angle;
    private SumoColor color;

    public VehicleRecord(String id) {
        this.id = id;
    }

    //region JavaBean Get-/Set-Methods
    public VehicleRecord setId(String id) {
        this.id = id;
        return this;
    }

    public String getId() {
        return id;
    }

    public VehicleRecord setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
        return this;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public VehicleRecord setRouteId(String routeId) {
        this.routeId = routeId;
        return this;
    }

    public String getRouteId() {
        return routeId;
    }

    public VehicleRecord setDepart(int entryTime) {
        this.depart = entryTime;
        return this;
    }

    public double getDepart() {
        return depart;
    }

    public VehicleRecord setSpeed(double speed) {
        this.speed = speed;
        return this;
    }

    public double getSpeed() {
        return speed;
    }

    public VehicleRecord setPosition(SumoPosition2D position) {
        this.position = position;
        return this;
    }

    public SumoPosition2D getPosition() {
        return position;
    }

    public VehicleRecord setX(double x) {
        this.position.x = x;
        return this;
    }

    public double getX() {
        return this.position.x;
    }

    public VehicleRecord setY(double y) {
        this.position.y = y;
        return this;
    }

    public double getY() {
        return this.position.y;
    }

    public VehicleRecord setLanePos(double lanePos) {
        this.lanePos = lanePos;
        return this;
    }

    public double getLanePos() {
        return lanePos;
    }

    public VehicleRecord setLaneId(String laneId) {
        this.laneId = laneId;
        return this;
    }

    public String getLaneId() {
        return laneId;
    }

    public VehicleRecord setAngle(double angle) {
        this.angle = angle;
        return this;
    }

    public double getAngle() {
        return angle;
    }

    public VehicleRecord setColor(SumoColor color) {
        this.color = color;
        return this;
    }

    public SumoColor getColor() {
        return color;
    }
    //endregion

}
