package de.fhfrankfurt.viatrix.core.analytics.export;

import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.Vehicle.VehicleDTO;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVExporter {
    // ------------------------- VEHICLES --------------------------------------

    public static void exportVehicles(List<VehicleDTO> vehicles, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("VehicleID,Type,RouteID,Depart,Speed,X,Y,LaneID,LanePos,Angle\n");

        for (VehicleDTO v : vehicles) {
            writer.write(String.join(",",
                    v.getId(),
                    safe(v.getVehicleType() != null ? v.getVehicleType().getId() : null),
                    safe(v.getRouteId()),
                    safe(v.getDepart()),
                    String.valueOf(v.getSpeed()),
                    String.valueOf(v.getX()),
                    String.valueOf(v.getY()),
                    safe(v.getLaneId()),
                    String.valueOf(v.getLanePos()),
                    String.valueOf(v.getAngle())
            ));
            writer.write("\n");
        }

        writer.close();
    }

    // --------------------------- LANES ---------------------------------------

    public static void exportLanes(List<LaneDTO> lanes, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("LaneID,ShapePoints\n");

        for (LaneDTO lane : lanes) {
            writer.write(String.join(",",
                    lane.getId(),
                    safe(lane.getShape() != null ? lane.getShape().toString() : null)
            ));
            writer.write("\n");
        }

        writer.close();
    }

    // ------------------------ TRAFFIC LIGHTS ---------------------------------

    public static void exportTrafficLights(List<TrafficLightDTO> tls, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("TrafficLightID,Position,CurrentPhase\n");

        for (TrafficLightDTO t : tls) {
            writer.write(String.join(",",
                    t.getJunction().getId(),
                    safe(t.getJunction().getPosition() != null ? t.getJunction().getPosition().toString() : null),
                    safe(t.getTlsController() != null ? t.getTlsController().getProgramID() : null)
            ));
            writer.write("\n");
        }

        writer.close();
    }

    // ------------------------ ANALYTICS RESULT -------------------------------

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

    private static String safe(Object o) {
        return o == null ? "N/A" : o.toString().replace(",", ";");
    }
}
