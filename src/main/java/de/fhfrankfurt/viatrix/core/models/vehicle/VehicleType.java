package de.fhfrankfurt.viatrix.core.models.vehicle;

/**
 * Represents a vehicle type with various attributes such as dimensions, speed, and behavior parameters.
 *
 * <p>This class is used to define the characteristics of a specific vehicle type in a traffic simulation.
 * It includes properties like length, width, acceleration, and color, which can be used to model
 * different types of vehicles.</p>
 *
 * <p>Attributes:</p>
 * <ul>
 *   <li>id: Unique identifier for the vehicle type.</li>
 *   <li>vClass: Vehicle class (e.g., passenger, bus, truck).</li>
 *   <li>length, width, height: Dimensions of the vehicle.</li>
 *   <li>minGap: Minimum gap maintained by the vehicle.</li>
 *   <li>maxSpeed: Maximum speed of the vehicle.</li>
 *   <li>accel: Acceleration capability of the vehicle.</li>
 *   <li>decel: Deceleration capability of the vehicle.</li>
 *   <li>sigma: Driver imperfection factor.</li>
 *   <li>tau: Reaction time of the driver.</li>
 *   <li>seedFactor: Speed factor of the driver</li>
 * </ul>
 *
 * <p>Methods:</p>
 * <ul>
 *   <li>Getter and setter methods for all attributes.</li>
 * </ul>
 *
 * <p>This class provides a fluent API for setting attributes.</p>
 *
 * @author Oliver
 */
public class VehicleType {
    /**
     * Unique identifier for the vehicle type.
     */
    private String id;

    /**
     * Vehicle class (e.g., passenger, bus, truck).
     */
    private String vClass;

    /**
     * Length of the vehicle.
     */
    private double length;

    /**
     * Width of the vehicle.
     */
    private double width;

    /**
     * Height of the vehicle.
     */
    private double height;

    /**
     * Minimum gap maintained by the vehicle.
     */
    private double minGap;

    /**
     * Maximum speed of the vehicle.
     */
    private double maxSpeed;

    /**
     * Acceleration capability of the vehicle.
     */
    private double accel;

    /**
     * Deceleration capability of the vehicle.
     */
    private double decel;

    /**
     * Driver imperfection factor.
     */
    private double sigma;

    /**
     * Reaction time of the driver.
     */
    private double tau;

    /**
     * Speed factor of the driver.
     */
    private double speedFactor;

    /**
     * Sets the unique identifier for the vehicle type.
     *
     * @param id The unique identifier.
     * @return The current VehicleType instance.
     */
    public VehicleType setId(String id) {
        this.id = id;
        return this;
    }

    /**
     * Sets the vehicle class.
     *
     * @param vClass The vehicle class.
     * @return The current VehicleType instance.
     */
    public VehicleType setVClass(String vClass) {
        this.vClass = vClass;
        return this;
    }

    /**
     * Sets the length of the vehicle.
     *
     * @param length The length.
     * @return The current VehicleType instance.
     */
    public VehicleType setLength(double length) {
        this.length = length;
        return this;
    }

    /**
     * Sets the width of the vehicle.
     *
     * @param width The width.
     * @return The current VehicleType instance.
     */
    public VehicleType setWidth(double width) {
        this.width = width;
        return this;
    }

    /**
     * Sets the height of the vehicle.
     *
     * @param height The height.
     * @return The current VehicleType instance.
     */
    public VehicleType setHeight(double height) {
        this.height = height;
        return this;
    }

    /**
     * Sets the minimum gap maintained by the vehicle.
     *
     * @param minGap The minimum gap.
     * @return The current VehicleType instance.
     */
    public VehicleType setMinGap(double minGap) {
        this.minGap = minGap;
        return this;
    }

    /**
     * Sets the maximum speed of the vehicle.
     *
     * @param maxSpeed The maximum speed.
     * @return The current VehicleType instance.
     */
    public VehicleType setMaxSpeed(double maxSpeed) {
        this.maxSpeed = maxSpeed;
        return this;
    }

    /**
     * Sets the acceleration capability of the vehicle.
     *
     * @param accel The acceleration.
     * @return The current VehicleType instance.
     */
    public VehicleType setAccel(double accel) {
        this.accel = accel;
        return this;
    }

    /**
     * Sets the deceleration capability of the vehicle.
     *
     * @param decel The deceleration.
     * @return The current VehicleType instance.
     */
    public VehicleType setDecel(double decel) {
        this.decel = decel;
        return this;
    }

    /**
     * Sets the driver imperfection factor.
     *
     * @param sigma The imperfection factor.
     * @return The current VehicleType instance.
     */
    public VehicleType setSigma(double sigma) {
        this.sigma = sigma;
        return this;
    }

    /**
     * Sets the reaction time of the driver.
     *
     * @param tau The reaction time.
     * @return The current VehicleType instance.
     */
    public VehicleType setTau(double tau) {
        this.tau = tau;
        return this;
    }

    /**
     * Gets the unique identifier for the vehicle type.
     *
     * @return The unique identifier.
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the vehicle class.
     *
     * @return The vehicle class.
     */
    public String getVClass() {
        return vClass;
    }

    /**
     * Gets the length of the vehicle.
     *
     * @return The length.
     */
    public double getLength() {
        return length;
    }

    /**
     * Gets the width of the vehicle.
     *
     * @return The width.
     */
    public double getWidth() {
        return width;
    }

    /**
     * Gets the height of the vehicle.
     *
     * @return The height.
     */
    public double getHeight() {
        return height;
    }

    /**
     * Gets the minimum gap maintained by the vehicle.
     *
     * @return The minimum gap.
     */
    public double getMinGap() {
        return minGap;
    }

    /**
     * Gets the maximum speed of the vehicle.
     *
     * @return The maximum speed.
     */
    public double getMaxSpeed() {
        return maxSpeed;
    }

    /**
     * Gets the acceleration capability of the vehicle.
     *
     * @return The acceleration.
     */
    public double getAccel() {
        return accel;
    }

    /**
     * Gets the deceleration capability of the vehicle.
     *
     * @return The deceleration.
     */
    public double getDecel() {
        return decel;
    }

    /**
     * Gets the driver imperfection factor.
     *
     * @return The imperfection factor.
     */
    public double getSigma() {
        return sigma;
    }

    /**
     * Gets the reaction time of the driver.
     *
     * @return The reaction time.
     */
    public double getTau() {
        return tau;
    }

    /**
     * Sets the speed factor of the driver.
     *
     * @param speedFactor The speed factor.
     * @return The current VehicleType instance.
     */
    public VehicleType setSpeedFactor(double speedFactor) {
        this.speedFactor = speedFactor;
        return this;
    }

    /**
     * Gets the speed factor of the driver.
     *
     * @return The speed factor.
     */
    public double getSpeedFactor() {
        return speedFactor;
    }

    /**
     * Creates a copy of a VehicleType. (Might as well be removed to avoid redundant objects)
     *
     * @return the copy of the VehicleType
     */
    public VehicleType copy() {
        VehicleType copy = new VehicleType();
        copy.setId(this.getId());
        copy.setVClass(this.getVClass());
        copy.setLength(this.getLength());
        copy.setMinGap(this.getMinGap());
        copy.setMaxSpeed(this.getMaxSpeed());
        copy.setAccel(this.getAccel());
        copy.setDecel(this.getDecel());
        copy.setTau(this.getTau());
        copy.setSigma(this.getSigma());
        copy.setSpeedFactor(this.getSpeedFactor());
        return copy;
    }
}
