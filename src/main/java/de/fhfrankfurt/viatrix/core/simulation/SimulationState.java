package de.fhfrankfurt.viatrix.core.simulation;

    import de.fhfrankfurt.viatrix.core.models.LaneRecord;
    import de.fhfrankfurt.viatrix.core.models.TrafficLight;
    import de.fhfrankfurt.viatrix.core.models.VehicleRecord;

    import java.util.ArrayList;
    import java.util.List;

    /**
     * Represents the state of the simulation, including vehicles, lanes, and traffic lights.
     *
     * <p>This class acts as a container for the dynamic elements of the simulation,
     * such as the list of vehicles, lanes, and traffic lights. It provides methods
     * to access, modify, and manage these elements.</p>
     *
     * <p>Usage:</p>
     * <pre>
     * SimulationState state = new SimulationState();
     * state.setVehicles(vehicleList);
     * state.addEdge("lane1", laneRecord);
     * </pre>
     */
    public class SimulationState {
        /** List of vehicles currently in the simulation. */
        private List<VehicleRecord> vehicles;

        /** List of lanes currently in the simulation. */
        private List<LaneRecord> lanes;

        /** List of traffic lights currently in the simulation. */
        private List<TrafficLight> trafficLights;

        /**
         * Constructs a new `SimulationState` with empty lists for vehicles, lanes, and traffic lights.
         */
        public SimulationState() {
            vehicles = new ArrayList<>();
            lanes = new ArrayList<>();
            trafficLights = new ArrayList<>();
        }

        /**
         * Retrieves the list of vehicles in the simulation.
         *
         * @return A list of `VehicleRecord` objects.
         */
        public List<VehicleRecord> getVehicles() {
            return vehicles;
        }

        /**
         * Sets the list of vehicles in the simulation.
         *
         * @param vehicles A list of `VehicleRecord` objects to set.
         */
        public void setVehicles(List<VehicleRecord> vehicles) {
            this.vehicles = vehicles;
        }

        /**
         * Retrieves the list of lanes in the simulation.
         *
         * @return A list of `LaneRecord` objects.
         */
        public List<LaneRecord> getLanes() {
            return lanes;
        }

        /**
         * Sets the list of lanes in the simulation.
         *
         * @param lanes A list of `LaneRecord` objects to set.
         */
        public void setLanes(List<LaneRecord> lanes) {
            this.lanes = lanes;
        }

        /**
         * Adds a lane to the simulation if it does not already exist.
         *
         * @param id The unique identifier of the lane.
         * @param edge The `LaneRecord` object representing the lane.
         * @return `true` if the lane was added, `false` if it already exists.
         */
        public boolean addEdge(String id, LaneRecord edge) {
            if (lanes.contains(id)) {
                return false;
            }
            lanes.add(edge);
            return true;
        }

        /**
         * Retrieves a vehicle by its unique identifier.
         *
         * @param id The unique identifier of the vehicle.
         * @return The `VehicleRecord` object representing the vehicle.
         * @throws Exception If the vehicle does not exist.
         */
        public VehicleRecord getVehicle(String id) throws Exception {
            for (VehicleRecord vehicle : vehicles) {
                if (vehicle.getId().equals(id)) {
                    return vehicle;
                }
            }
            throw new Exception("Vehicle does not exist");
        }

        /**
         * Retrieves the list of traffic lights in the simulation.
         *
         * @return A list of `TrafficLight` objects.
         */
        public List<TrafficLight> getTrafficLights() {
            return trafficLights;
        }

        /**
         * Sets the list of traffic lights in the simulation.
         *
         * @param trafficLights A list of `TrafficLight` objects to set.
         */
        public void setTrafficLights(List<TrafficLight> trafficLights) {
            this.trafficLights = trafficLights;
        }
    }