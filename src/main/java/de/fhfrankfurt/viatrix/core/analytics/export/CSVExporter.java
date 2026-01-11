package de.fhfrankfurt.viatrix.core.analytics.export;

import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * CSVExporter is responsible for exporting simulation data such as vehicles,
 * lanes, traffic lights, and analytics results to CSV files.
 */
public class CSVExporter {

    private CSVExporter() {
        // Private constructor to prevent instantiation
    }

    // ------------------------- VEHICLES --------------------------------------

    /**
     * Exports a list of vehicles to a CSV file.
     *
     * @param vehicles the list of vehicles to export
     * @param filePath the path of the CSV file to write to
     * @throws IOException if an I/O error occurs
     */
    public static void exportVehicles(List<VehicleDTO> vehicles, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("VehicleID,Type,RouteID,Depart\n");

        for (VehicleDTO v : vehicles) {
            writer.write(String.join(",",
                    v.getId(),
                    safe(v.getVehicleType() != null ? v.getVehicleType().getId() : null),
                    safe(v.getRouteId()),
                    safe(v.getDepart())
            ));
            writer.write("\n");
        }

        writer.close();
    }

    // --------------------------- LANES ---------------------------------------

    /**
     * Exports a list of lanes to a CSV file.
     *
     * @param lanes    the list of lanes to export
     * @param filePath the path of the CSV file to write to
     * @throws IOException if an I/O error occurs
     */
    public static void exportLanes(List<LaneDTO> lanes, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("LaneID,ShapePoints\n");

        for (int i = 0; i < lanes.size(); i++) {
            LaneDTO lane = lanes.get(i);
            String coords = String.format("%.2f",  lane.getPositions().coords.get(i).x)
                    + "," + String.format("%.2f", lane.getPositions().coords.get(i).y);

            writer.write(String.join(",",
                    lane.getId(),
                    safe(coords)
            ));
            writer.write("\n");
        }

        writer.close();
    }

    // ------------------------ TRAFFIC LIGHTS ---------------------------------

    /**
     * Exports a list of traffic lights to a CSV file.
     *
     * @param tls      the list of traffic lights to export
     * @param filePath the path of the CSV file to write to
     * @throws IOException if an I/O error occurs
     */
    public static void exportTrafficLights(List<TrafficLightDTO> tls, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("TrafficLightID,Position,CurrentPhase\n");


        // TODO: Fix this
        for (TrafficLightDTO t : tls) {
            writer.write(String.join(",",
                    t.getJunction().getId(),
                    safe(t.getJunction().getPosition() != null ? t.getJunction().getPosition().toString() : null),
                    "N/A"
                    //safe(t.getTlsController() != null ? t.getTlsController().getProgramID() : null)
            ));
            writer.write("\n");
        }

        writer.close();
    }

    // ------------------------ ANALYTICS RESULT -------------------------------

    /**
     * Exports analytics results to a CSV file.
     *
     * @param r        the analytics result to export
     * @param filePath the path of the CSV file to write to
     * @throws IOException if an I/O error occurs
     */
    public static void exportAnalytics(AnalyticsResult r, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("Metric,Value\n");

        writer.write("TotalDistance," + r.getTotalDistance() + "\n");
        writer.write("AvgDistance," + r.getAvgDistance() + "\n");

        writer.write("AvgSpeed," + r.getAvgSpeed() + "\n");

        writer.write("AvgAcceleration," + r.getAvgAcceleration() + "\n");
        writer.write("AvgDeceleration," + r.getAvgDeceleration() + "\n");

        writer.write("AvgSpeedDeviation," + r.getAvgSpeedDeviation() + "\n");

        writer.write("StoppedCount," + r.getStoppedCount() + "\n");

        writer.write("TotalFuelConsumption," + r.getTotalFuelConsumption() + "\n");
        writer.write("AvgFuelConsumption," + r.getAvgFuelConsumption() + "\n");

        writer.write("TotalElectricityConsumption," + r.getTotalElectricityConsumption() + "\n");
        writer.write("AvgElectricityConsumption," + r.getAvgElectricityConsumption() + "\n");

        writer.write("TotalCO2," + r.getTotalCO2() + "\n");
        writer.write("AvgCO2," + r.getAvgCO2() + "\n");

        writer.write("TotalCO," + r.getTotalCO() + "\n");
        writer.write("AvgCO," + r.getAvgCO() + "\n");

        writer.write("TotalHC," + r.getTotalHC() + "\n");
        writer.write("AvgHC," + r.getAvgHC() + "\n");

        writer.write("TotalNOx," + r.getTotalNOx() + "\n");
        writer.write("AvgNOx," + r.getAvgNOx() + "\n");

        writer.write("TotalPMx," + r.getTotalPMx() + "\n");
        writer.write("AvgPMx," + r.getAvgPMx() + "\n");

        writer.write("AvgNoise," + r.getAvgNoise() + "\n");

        writer.close();
    }

    // ------------------------- UTIL ------------------------------------------

    /**
     * Safely converts an object to a string, replacing commas to avoid CSV issues.
     *
     * @param o the object to convert
     * @return the safe string representation
     */
    private static String safe(Object o) {
        return o == null ? "N/A" : o.toString().replace(",", ";");
    }
}
