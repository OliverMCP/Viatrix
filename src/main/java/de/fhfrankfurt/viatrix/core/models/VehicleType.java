package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.cmd.Vehicle;
import de.tudresden.sumo.objects.SumoColor;
import de.tudresden.sumo.objects.SumoStringList;

import java.util.List;
import java.util.Optional;

public class VehicleType {
    private String id;
    private String vClass;
    private SumoColor color;
    private double length;
    private double minGap;
    private double maxSpeed;
    private double accel;
    private double decel;
    private double sigma;
    private double tau;

    public VehicleType setId(String id) {
        this.id = id;
        return this;
    }

    public VehicleType setVClass(String vClass) {
        this.vClass = vClass;
        return this;
    }

    public VehicleType setColor(SumoColor color) {
        this.color = color;
        return this;
    }

    public VehicleType setLength(double length) {
        this.length = length;
        return this;
    }

    public VehicleType setMinGap(double minGap) {
        this.minGap = minGap;
        return this;
    }

    public VehicleType setMaxSpeed(double maxSpeed) {
        this.maxSpeed = maxSpeed;
        return this;
    }

    public VehicleType setAccel(double accel) {
        this.accel = accel;
        return this;
    }

    public VehicleType setDecel(double decel) {
        this.decel = decel;
        return this;
    }

    public VehicleType setSigma(double sigma) {
        this.sigma = sigma;
        return this;
    }

    public VehicleType setTau(double tau) {
        this.tau = tau;
        return this;
    }

    public String getId() {
        return id;
    }

    public String getVClass() {
        return vClass;
    }

    public SumoColor getColor() {
        return color;
    }

    public double getLength() {
        return length;
    }

    public double getMinGap() {
        return minGap;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getAccel() {
        return accel;
    }

    public double getDecel() {
        return decel;
    }

    public double getSigma() {
        return sigma;
    }

    public double getTau() {
        return tau;
    }
}