package de.fhfrankfurt.viatrix.core.simulation;

import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.util.HashMap;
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
        private final HashMap<String, VehicleDTO> vehicles;

        /** List of lanes currently in the simulation. */
        private final HashMap<String, LaneDTO> lanes;

        /** List of traffic lights currently in the simulation. */
        private final HashMap<String, TrafficLightDTO> trafficLights;

        /**
         * Constructs a new `SimulationState` with empty lists for vehicles, lanes, and traffic lights.
         */
        public SimulationState() {
            vehicles = new HashMap<>();
            lanes = new HashMap<>();
            trafficLights = new HashMap<>();
        }

        /**
         * Retrieves the list of vehicles in the simulation.
         *
         * @return A list of `VehicleRecord` objects.
         */
        public List<VehicleDTO> getVehicles() {
            return vehicles.values().stream().toList();
        }

        /**
         * Sets the list of vehicles in the simulation.
         *
         * @param vehicles A list of `VehicleRecord` objects to set.
         */
        public void setVehicles(List<VehicleDTO> vehicles) {
            for (VehicleDTO vehicle : vehicles) {
                this.vehicles.put(vehicle.getId(), vehicle);
            }
        }

        /**
         * Adds a single vehicle to the simulation.
         *
         * @param vehicle The `VehicleRecord` object representing the vehicle to add.
         */
        public void addVehicle(VehicleDTO vehicle) {
            this.vehicles.put(vehicle.getId(), vehicle);
        }

        /**
         * Retrieves the list of lanes in the simulation.
         *
         * @return A list of `LaneRecord` objects.
         */
        public List<LaneDTO> getLanes() {
            return lanes.values().stream().toList();
        }

        /**
         * Sets the list of lanes in the simulation.
         *
         * @param lanes A list of `LaneRecord` objects to set.
         */
        public void setLanes(List<LaneDTO> lanes) {
            for (LaneDTO lane : lanes) {
                this.lanes.put(lane.getId(), lane);
            }
        }

        /**
         * Adds a lane to the simulation if it does not already exist.
         *
         * @param id The unique identifier of the lane.
         * @param lane The `LaneRecord` object representing the lane.
         * @return `true` if the lane was added, `false` if it already exists.
         */
        public boolean addEdge(String id, LaneDTO lane) {
            if (lanes.containsKey(id)) {
                return false;
            }
            lanes.put(id, lane);
            return true;
        }

        /**
         * Retrieves a vehicle by its unique identifier.
         *
         * @param id The unique identifier of the vehicle.
         * @return The `VehicleRecord` object representing the vehicle.
         * @throws Exception If the vehicle does not exist.
         */
        public VehicleDTO getVehicle(String id) throws Exception {
            if (!vehicles.containsKey(id)){
                throw new Exception("Vehicle does not exist");
            }
            return vehicles.get(id);
        }

        /**
         * Retrieves the list of traffic lights in the simulation.
         *
         * @return A list of `TrafficLight` objects.
         */
        public List<TrafficLightDTO> getTrafficLights() {
            return trafficLights.values().stream().toList();
        }

        /**
         * Sets the list of traffic lights in the simulation.
         *
         * @param trafficLights A list of `TrafficLight` objects to set.
         */
        public void setTrafficLights(List<TrafficLightDTO> trafficLights) {
            for (TrafficLightDTO trafficLight : trafficLights) {
                this.trafficLights.put(trafficLight.getJunction().getId(), trafficLight);
            }
        }
    }