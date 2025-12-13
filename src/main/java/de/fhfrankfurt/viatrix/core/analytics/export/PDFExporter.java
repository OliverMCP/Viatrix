package de.fhfrankfurt.viatrix.core.analytics.export;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.io.FileOutputStream;
import java.util.List;

public class PDFExporter {

    private static Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
    private static Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
    private static Font cellFont = new Font(Font.FontFamily.HELVETICA, 11);
    private static Document document;


    // ------------------------ DOCUMENT SETUP -----------------------------------
    public static void newDocument(String filePath) throws Exception {
        document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();
    }

    public static void exportDocument() throws Exception {
        if (document != null) {
            document.close();
        }
        // Clear reference
        document = null;
    }


    // ------------------------ VEHICLES ----------------------------------------

    public static void addVehicles(List<VehicleDTO> vehicles) throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);

        addHeader(table, "VehicleID");
        addHeader(table, "Type");
        addHeader(table, "RouteID");
        addHeader(table, "Depart");

        for (VehicleDTO v : vehicles) {
            addCell(table, v.getId());
            addCell(table, safe(v.getVehicleType() != null ? v.getVehicleType().getId() : null));
            addCell(table, safe(v.getRouteId()));
            addCell(table, safe(v.getDepart()));
        }

        document.add(new Paragraph("Vehicles in Simulation", titleFont));
        document.add(Chunk.NEWLINE);
        document.add(table);
    }

    // ------------------------ LANES -------------------------------------------

    public static void addLanes(List<LaneDTO> lanes) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        addHeader(table, "LaneID");
        addHeader(table, "ShapePoints");

        for (int i = 0; i < lanes.size(); i++) {
            LaneDTO lane = lanes.get(i);
            String coords = String.format("%.2f",  lane.getPositions().coords.get(i).x)
                    + "," + String.format("%.2f", lane.getPositions().coords.get(i).y);

            addCell(table, lane.getId());
            addCell(table, safe(coords));
        }

        document.add(new Paragraph("Lanes in Simulation", titleFont));
        document.add(Chunk.NEWLINE);
        document.add(table);
    }

    // ------------------------ TRAFFIC LIGHTS ----------------------------------

    public static void addTrafficLights(List<TrafficLightDTO> tls) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);

        addHeader(table, "TrafficLightID");
        addHeader(table, "Position");
        addHeader(table, "CurrentPhase");


        // TODO:
        //  - Fix position formatting
        //  - Fix TrafficlightDTO
        for (TrafficLightDTO t : tls) {
            addCell(table, t.getJunction().getId());
            addCell(table, safe(t.getJunction().getPosition() != null ? t.getJunction().getPosition().toString() : null));
            //addCell(table, safe(t.getTlsController() != null ? t.getTlsController().getProgramID() : null));
            addCell(table, "N/A");
        }

        document.add(new Paragraph("Traffic Lights in Simulation", titleFont));
        document.add(Chunk.NEWLINE);
        document.add(table);
    }

    // ------------------------ ANALYTICS ---------------------------------------

    public static void addAnalytics(AnalyticsResult r) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        addHeader(table, "Metric");
        addHeader(table, "Value");

        addMetric(table, "Total Distance", r.getTotalDistance());
        addMetric(table, "Average Distance", r.getAvgDistance());

        addMetric(table, "Average Speed", r.getAvgSpeed());

        addMetric(table, "Average Acceleration", r.getAvgAcceleration());
        addMetric(table, "Average Deceleration", r.getAvgDeceleration());

        addMetric(table, "Speed Deviation", r.getAvgSpeedDeviation());

        addMetric(table, "Stopped Count", r.getStoppedCount());

        addMetric(table, "Total Fuel Consumption", r.getTotalFuelConsumption());
        addMetric(table, "Avg Fuel Consumption", r.getAvgFuelConsumption());

        addMetric(table, "Total Electricity", r.getTotalElectricityConsumption());
        addMetric(table, "Avg Electricity", r.getAvgElectricityConsumption());

        addMetric(table, "Total CO2", r.getTotalCO2());
        addMetric(table, "Avg CO2", r.getAvgCO2());

        addMetric(table, "Total CO", r.getTotalCO());
        addMetric(table, "Avg CO", r.getAvgCO());

        addMetric(table, "Total HC", r.getTotalHC());
        addMetric(table, "Avg HC", r.getAvgHC());

        addMetric(table, "Total NOx", r.getTotalNOx());
        addMetric(table, "Avg NOx", r.getAvgNOx());

        addMetric(table, "Total PMx", r.getTotalPMx());
        addMetric(table, "Avg PMx", r.getAvgPMx());

        addMetric(table, "Average Noise", r.getAvgNoise());

        document.add(new Paragraph("Analytics Summary", titleFont));
        document.add(Chunk.NEWLINE);
        document.add(table);
    }

    // ------------------------ UTILS -------------------------------------------

    private static void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, headerFont));
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private static void addCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "N/A", cellFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private static void addMetric(PdfPTable table, String metric, double value) {
        addCell(table, metric);
        addCell(table, String.valueOf(value));
    }

    private static String safe(Object o) {
        return o == null ? "N/A" : o.toString();
    }

    // ------------------------ IMAGE SUPPORT -----------------------------

    /**
     * Adds a list of images to the document (fully optional).
     */
    public static void addImages(List<Image> images) throws Exception {
        if (images == null || images.isEmpty()) return;

        document.add(Chunk.NEWLINE);
        document.add(new Paragraph("Attached Images:", titleFont));
        document.add(Chunk.NEWLINE);

        for (Image img : images) {
            img.scaleToFit(500, 350);
            img.setAlignment(Element.ALIGN_CENTER);
            document.add(img);
            document.add(Chunk.NEWLINE);
        }
    }

    /**
     * Loads PNG/JPG from a file on disk.
     */
    public static Image loadImage(String path) {
        try {
            return Image.getInstance(path);
        } catch (Exception e) {
            System.err.println("Could not load image: " + path);
            return null;
        }
    }

    /**
     * Converts BufferedImage → iText Image (useful for JavaFX snapshots & charts)
     */
    public static Image fromBufferedImage(java.awt.image.BufferedImage bImg) {
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(bImg, "png", baos);
            return Image.getInstance(baos.toByteArray());
        } catch (Exception e) {
            System.err.println("Failed to convert BufferedImage");
            return null;
        }
    }
}

