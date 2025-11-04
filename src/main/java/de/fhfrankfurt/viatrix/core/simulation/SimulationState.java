package de.fhfrankfurt.viatrix.core.simulation;

import de.fhfrankfurt.viatrix.core.models.LaneRecord;
import de.fhfrankfurt.viatrix.core.models.TrafficLight;
import de.fhfrankfurt.viatrix.core.models.VehicleRecord;

import java.util.ArrayList;
import java.util.List;

public class SimulationState {
    private List<VehicleRecord> vehicles;
    private List<LaneRecord> lanes;
    private List<TrafficLight> trafficLights;

    public SimulationState() {
        vehicles = new ArrayList<>();
        lanes = new ArrayList<>();
        trafficLights = new ArrayList<>();
    }

    public List<VehicleRecord> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<VehicleRecord> vehicles) {
        this.vehicles = vehicles;
    }

    public List<LaneRecord> getLanes() {
        return lanes;
    }

    public void setLanes(List<LaneRecord> lanes) {
        this.lanes = lanes;
    }

    public boolean addEdge(String id, LaneRecord edge) {
        if (lanes.contains(id)) {
            return false;
        }
        lanes.add(edge);
        return true;
    }

    public VehicleRecord getVehicle(String id) throws Exception {
        for (VehicleRecord vehicle : vehicles) {
            if (vehicle.getId().equals(id)) {
                return vehicle;
            }
        }
        throw new Exception("Vehicle does not exist");
    }

    public List<TrafficLight> getTrafficLights() {
        return trafficLights;
    }

    public void setTrafficLights(List<TrafficLight> trafficLights) {
        this.trafficLights = trafficLights;
    }



}
