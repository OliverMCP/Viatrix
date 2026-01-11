package de.fhfrankfurt.viatrix.core.simulation;

import de.fhfrankfurt.viatrix.core.models.JunctionDTO;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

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
        private ObservableList<VehicleDTO> vehicles = FXCollections.observableArrayList();

        /** List of lanes currently in the simulation. */
        private ObservableList<LaneDTO> lanes = FXCollections.observableArrayList();

        /** List of traffic lights currently in the simulation. */
        private ObservableList<TrafficLightDTO> trafficLights = FXCollections.observableArrayList();

        /** List of Junctions in the simulation */
        private ObservableList<JunctionDTO> junctions = FXCollections.observableArrayList();

        /**
         * Constructs a new `SimulationState` with empty lists for vehicles, lanes, and traffic lights.
         */
        public SimulationState() {

        }

        /**
         * Retrieves the list of vehicles in the simulation.
         *
         * @return A list of `VehicleRecord` objects.
         */
        public ObservableList<VehicleDTO> getVehicles() {
            return vehicles;
        }

        /**
         * Sets the list of vehicles in the simulation.
         *
         * @param vehicles A list of `VehicleRecord` objects to set.
         */
        public void setVehicles(List<VehicleDTO> vehicles) {
            this.vehicles = FXCollections.observableArrayList(vehicles);
        }

        /**
         * Adds a single vehicle to the simulation.
         *
         * @param vehicle The `VehicleRecord` object representing the vehicle to add.
         */
        public void addVehicle(VehicleDTO vehicle) {
            this.vehicles.add(vehicle);
        }

        /**
         * Removes a vehicle from the ObservableList of {@link VehicleDTO}
         *
         * @param id the ID of the vehicle to be removed.
         */
        public void removeVehicle(String id) {
            vehicles.removeIf(v -> v.getId().equals(id));
        }


        /**
         * Retrieves the list of lanes in the simulation.
         *
         * @return A list of `LaneRecord` objects.
         */
        public ObservableList<LaneDTO> getLanes() {
            return lanes;
        }

        /**
         * Sets the list of lanes in the simulation.
         *
         * @param lanes A list of `LaneRecord` objects to set.
         */
        public void setLanes(List<LaneDTO> lanes) {
            this.lanes = FXCollections.observableArrayList();
        }


        /**
         * Retrieves a vehicle by its unique identifier.
         *
         * @param id The unique identifier of the vehicle.
         * @return The `VehicleRecord` object representing the vehicle.
         * @throws Exception If the vehicle does not exist.
         */
        public VehicleDTO getVehicle(String id) throws Exception {
            for (VehicleDTO vehicle : vehicles) {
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
        public ObservableList<TrafficLightDTO> getTrafficLights() {
            return trafficLights;
        }

        /**
         * Sets the list of traffic lights in the simulation.
         *
         * @param trafficLights A list of `TrafficLight` objects to set.
         */
        public void setTrafficLights(List<TrafficLightDTO> trafficLights) {
            this.trafficLights = FXCollections.observableArrayList(trafficLights);
        }

        public ObservableList<JunctionDTO> getJunctions() {
            return junctions;
        }

        public void setJunctions(List<JunctionDTO> junctions) {
            this.junctions = FXCollections.observableArrayList(junctions);
        }

        public void resetState() {
            vehicles = FXCollections.observableArrayList();
            lanes = FXCollections.observableArrayList();
            trafficLights = FXCollections.observableArrayList();
        }
    }