package de.fhfrankfurt.viatrix.core.analytics.export;

import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * CSVExporter is responsible for exporting simulation data such as vehicles,
 * lanes, traffic lights, and analytics results to CSV files.
 */
public class CSVExporter {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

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
        filePath = ensureWritableFile(filePath);

        try (FileWriter writer = new FileWriter(filePath)) {
            // PROFESSIONELLER HEADER
            writer.write("# Viatrix Vehicle Export - SUMO Simulation\n");
            writer.write("# Generated: " + DATE_FORMAT.format(new Date()) + "\n");
            writer.write("# Total Vehicles: " + vehicles.size() + "\n");
            writer.write("# File: " + new File(filePath).getName() + "\n");
            writer.write("=".repeat(70) + "\n\n");

            // TABELLENHEADER
            writer.write("VEHICLE_ID,VEHICLE_TYPE,ROUTE_ID,DEPARTURE_TIME,STATUS\n");
            writer.write("-".repeat(70) + "\n");

            // DATEN
            for (VehicleDTO v : vehicles) {
                writer.write(String.join(",",
                        safe(v.getId()),
                        safe(v.getVehicleType() != null ? v.getVehicleType().getId() : "UNKNOWN"),
                        safe(v.getRouteId()),
                        safe(v.getDepart() != null ? v.getDepart() : "N/A"),
                        "ACTIVE"
                ));
                writer.write("\n");
            }

            // FOOTER
            writer.write("\n" + "=".repeat(70) + "\n");
            writer.write("# Export Summary:\n");
            writer.write("# - Active Vehicles: " + vehicles.size() + "\n");
            writer.write("# - File: " + new File(filePath).getName() + "\n");
            writer.write("# - Export completed successfully\n");
        }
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
        filePath = ensureWritableFile(filePath);

        try (FileWriter writer = new FileWriter(filePath)) {
            // HEADER
            writer.write("# Viatrix Lane Export - SUMO Simulation\n");
            writer.write("# Generated: " + DATE_FORMAT.format(new Date()) + "\n");
            writer.write("# Total Lanes: " + lanes.size() + "\n");
            writer.write("=".repeat(70) + "\n\n");

            // LANE MIT DETAILS
            writer.write("LANE_ID,COORDINATE_COUNT,FIRST_X,FIRST_Y,LAST_X,LAST_Y,ALL_COORDINATES\n");
            writer.write("-".repeat(70) + "\n");

            for (LaneDTO lane : lanes) {
                String laneId = safe(lane.getId());
                int coordCount = 0;
                String firstX = "0.00";
                String firstY = "0.00";
                String lastX = "0.00";
                String lastY = "0.00";
                StringBuilder allCoords = new StringBuilder();

                if (lane.getPositions() != null && lane.getPositions().coords != null) {
                    coordCount = lane.getPositions().coords.size();

                    if (coordCount > 0) {
                        // Erste Koordinate
                        firstX = String.format("%.2f", lane.getPositions().coords.get(0).x);
                        firstY = String.format("%.2f", lane.getPositions().coords.get(0).y);

                        // Letzte Koordinate
                        lastX = String.format("%.2f", lane.getPositions().coords.get(coordCount - 1).x);
                        lastY = String.format("%.2f", lane.getPositions().coords.get(coordCount - 1).y);

                        // Alle Koordinaten als String
                        for (int i = 0; i < coordCount; i++) {
                            if (i > 0) allCoords.append(";");
                            allCoords.append(String.format("%.2f", lane.getPositions().coords.get(i).x))
                                    .append(",")
                                    .append(String.format("%.2f", lane.getPositions().coords.get(i).y));
                        }
                    }
                }

                writer.write(String.join(",",
                        laneId,
                        String.valueOf(coordCount),
                        firstX,
                        firstY,
                        lastX,
                        lastY,
                        safe(allCoords.toString())
                ));
                writer.write("\n");
            }

            // FOOTER
            writer.write("\n" + "=".repeat(70) + "\n");
            writer.write("# Total lanes exported: " + lanes.size() + "\n");
            writer.write("# Coordinates per lane: " + calculateAvgCoordinates(lanes) + " (average)\n");
        }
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
        filePath = ensureWritableFile(filePath);

        try (FileWriter writer = new FileWriter(filePath)) {
            // HEADER
            writer.write("# Viatrix Traffic Lights Export - SUMO Simulation\n");
            writer.write("# Generated: " + DATE_FORMAT.format(new Date()) + "\n");
            writer.write("# Total Traffic Lights: " + tls.size() + "\n");
            writer.write("=".repeat(70) + "\n\n");

            // VERBESSERTE HEADER - basierend auf verfügbaren Daten
            writer.write("JUNCTION_ID,POSITION_X,POSITION_Y,PROGRAM_ID,PHASE\n");
            writer.write("-".repeat(70) + "\n");

            for (TrafficLightDTO t : tls) {
                // Extrahiere Junction ID (wahrscheinlich TrafficLight ID)
                String junctionId = "UNKNOWN";
                if (t.getJunction() != null && t.getJunction().getId() != null) {
                    junctionId = t.getJunction().getId();
                }

                // Positionen
                String posX = "0.00";
                String posY = "0.00";
                if (t.getJunction() != null && t.getJunction().getPosition() != null) {
                    posX = String.format("%.2f", t.getJunction().getPosition().x);
                    posY = String.format("%.2f", t.getJunction().getPosition().y);
                }

                writer.write(String.join(",",
                        safe(junctionId),
                        posX,
                        posY,
                        "N/A",  // Program ID - TODO wenn verfügbar
                        "N/A"   // Current Phase - TODO wenn verfügbar
                ));
                writer.write("\n");
            }

            // FOOTER
            writer.write("\n" + "=".repeat(70) + "\n");
            writer.write("# Traffic lights exported: " + tls.size() + "\n");
            writer.write("# Note: Phase and program data not yet available\n");
        }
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
        filePath = ensureWritableFile(filePath);

        try (FileWriter writer = new FileWriter(filePath)) {
            // PROFESSIONELLER HEADER
            writer.write("# Viatrix Analytics Report - SUMO Simulation\n");
            writer.write("# Generated: " + DATE_FORMAT.format(new Date()) + "\n");
            writer.write("# Report Type: Complete Simulation Analysis\n");
            writer.write("=".repeat(70) + "\n\n");

            // KATEGORISIERTE TABELLE
            writer.write("CATEGORY,METRIC,VALUE,UNIT,DESCRIPTION\n");
            writer.write("-".repeat(70) + "\n");

            // 1. DISTANCE METRICS
            writer.write("DISTANCE,Total Distance," + formatNumber(r.getTotalDistance()) + ",meters,Total distance traveled by all vehicles\n");
            writer.write("DISTANCE,Average Distance," + formatNumber(r.getAvgDistance()) + ",meters,Average distance per vehicle\n");

            // 2. SPEED METRICS
            writer.write("SPEED,Average Speed," + formatNumber(r.getAvgSpeed()) + ",km/h,Average speed of all vehicles\n");
            writer.write("SPEED,Stopped Vehicles," + r.getStoppedCount() + ",count,Number of vehicles currently stopped\n");

            // 3. FUEL & ENERGY
            writer.write("ENERGY,Total Fuel," + formatNumber(r.getTotalFuelConsumption()) + ",ml,Total fuel consumption\n");
            writer.write("ENERGY,Avg Fuel," + formatNumber(r.getAvgFuelConsumption()) + ",ml,Average fuel per vehicle\n");
            writer.write("ENERGY,Total Electricity," + formatNumber(r.getTotalElectricityConsumption()) + ",Wh,Total electricity consumption\n");
            writer.write("ENERGY,Avg Electricity," + formatNumber(r.getAvgElectricityConsumption()) + ",Wh,Average electricity per vehicle\n");

            // 4. EMISSIONS (gruppiert)
            writer.write("EMISSIONS,CO2 Total," + formatNumber(r.getTotalCO2(), 3) + ",g,Total CO2 emissions\n");
            writer.write("EMISSIONS,CO2 Average," + formatNumber(r.getAvgCO2(), 3) + ",g,Average CO2 per vehicle\n");
            writer.write("EMISSIONS,CO Total," + formatNumber(r.getTotalCO(), 1) + ",g,Total CO emissions\n");
            writer.write("EMISSIONS,CO Average," + formatNumber(r.getAvgCO(), 1) + ",g,Average CO per vehicle\n");
            writer.write("EMISSIONS,HC Total," + formatNumber(r.getTotalHC(), 5) + ",g,Total HC emissions\n");
            writer.write("EMISSIONS,HC Average," + formatNumber(r.getAvgHC(), 5) + ",g,Average HC per vehicle\n");
            writer.write("EMISSIONS,NOx Total," + formatNumber(r.getTotalNOx(), 3) + ",g,Total NOx emissions\n");
            writer.write("EMISSIONS,NOx Average," + formatNumber(r.getAvgNOx(), 3) + ",g,Average NOx per vehicle\n");
            writer.write("EMISSIONS,PMx Total," + formatNumber(r.getTotalPMx(), 5) + ",g,Total particulate matter\n");
            writer.write("EMISSIONS,PMx Average," + formatNumber(r.getAvgPMx(), 5) + ",g,Average PMx per vehicle\n");

            // 5. NOISE
            writer.write("ENVIRONMENT,Average Noise," + formatNumber(r.getAvgNoise(), 1) + ",dB,Average noise level\n");

            // FOOTER MIT ZUSAMMENFASSUNG
            writer.write("\n" + "=".repeat(70) + "\n");
            writer.write("# REPORT SUMMARY\n");
            writer.write("# Categories: 5 (Distance, Speed, Energy, Emissions, Environment)\n");
            writer.write("# Total Metrics: 18\n");
            writer.write("# Most Critical Metric: " + getMostCriticalMetric(r) + "\n");
            writer.write("# Export Status: COMPLETE\n");
        }
    }

    // ------------------------- UTIL METHODEN ---------------------------------

    /**
     * Safely converts an object to a string, replacing commas to avoid CSV issues.
     *
     * @param o the object to convert
     * @return the safe string representation
     */
    private static String safe(Object o) {
        return o == null ? "N/A" : o.toString().replace(",", ";");
    }

    /**
     * Formats a number with 2 decimal places.
     */
    private static String formatNumber(double value) {
        return String.format("%.2f", value);
    }

    /**
     * Formats a number with specified decimal places.
     */
    private static String formatNumber(double value, int decimals) {
        return String.format("%." + decimals + "f", value);
    }

    /**
     * Identifies the most critical metric for summary.
     */
    private static String getMostCriticalMetric(AnalyticsResult r) {
        if (r.getTotalCO2() > 1000) return "High CO2 Emissions";
        if (r.getAvgSpeed() < 10) return "Low Average Speed";
        if (r.getTotalFuelConsumption() > 10000) return "High Fuel Consumption";
        return "All metrics within normal range";
    }

    /**
     * Calculates average coordinates per lane.
     */
    private static String calculateAvgCoordinates(List<LaneDTO> lanes) {
        if (lanes.isEmpty()) return "0";

        int totalCoords = 0;
        for (LaneDTO lane : lanes) {
            if (lane.getPositions() != null && lane.getPositions().coords != null) {
                totalCoords += lane.getPositions().coords.size();
            }
        }
        return String.format("%.1f", (double) totalCoords / lanes.size());
    }

    /**
     * Ensures file is writable, creates alternative name if locked.
     */
    private static String ensureWritableFile(String filePath) {
        File file = new File(filePath);

        // If file doesn't exist or is writable, return original path
        if (!file.exists() || file.canWrite()) {
            return filePath;
        }

        // File exists but is locked - create alternative name
        String parent = file.getParent();
        String name = file.getName();

        // Remove .csv extension
        if (name.toLowerCase().endsWith(".csv")) {
            name = name.substring(0, name.length() - 4);
        }

        // Add timestamp
        String timestamp = String.valueOf(System.currentTimeMillis());
        String newName = name + "_" + timestamp.substring(timestamp.length() - 4) + ".csv";

        String alternativePath = parent != null ?
                parent + File.separator + newName : newName;

        System.out.println(" File locked: " + filePath);
        System.out.println(" Using alternative: " + alternativePath);

        return alternativePath;
    }
}