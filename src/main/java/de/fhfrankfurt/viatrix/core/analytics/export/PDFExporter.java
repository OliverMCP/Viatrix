package de.fhfrankfurt.viatrix.core.analytics.export;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.Vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;

import java.io.FileOutputStream;
import java.util.List;

public class PDFExporter {

    private static Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
    private static Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
    private static Font cellFont = new Font(Font.FontFamily.HELVETICA, 11);

    // ------------------------ VEHICLES ----------------------------------------

    public static void exportVehicles(List<VehicleDTO> vehicles, String filePath) throws Exception {
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        document.add(new Paragraph("Vehicles in Simulation", titleFont));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(100);

        addHeader(table, "VehicleID");
        addHeader(table, "Type");
        addHeader(table, "RouteID");
        addHeader(table, "Depart");
        addHeader(table, "Speed");
        addHeader(table, "X");
        addHeader(table, "Y");
        addHeader(table, "LaneID");
        addHeader(table, "LanePos");
        addHeader(table, "Angle");

        for (VehicleDTO v : vehicles) {
            addCell(table, v.getId());
            addCell(table, safe(v.getVehicleType() != null ? v.getVehicleType().getId() : null));
            addCell(table, safe(v.getRouteId()));
            addCell(table, safe(v.getDepart()));
            addCell(table, String.format("%.2f", v.getSpeed()));
            addCell(table, String.valueOf(v.getX()));
            addCell(table, String.valueOf(v.getY()));
            addCell(table, safe(v.getLaneId()));
            addCell(table, String.format("%.2f", v.getLanePos()));
            addCell(table, String.format("%.2f", v.getAngle()));
        }

        document.add(table);
        document.close();
    }

    // ------------------------ LANES -------------------------------------------

    public static void exportLanes(List<LaneDTO> lanes, String filePath) throws Exception {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        document.add(new Paragraph("Lanes in Simulation", titleFont));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        addHeader(table, "LaneID");
        addHeader(table, "ShapePoints");

        for (LaneDTO lane : lanes) {
            addCell(table, lane.getId());
            addCell(table, safe(lane.getShape() != null ? lane.getShape().toString() : null));
        }

        document.add(table);
        document.close();
    }

    // ------------------------ TRAFFIC LIGHTS ----------------------------------

    public static void exportTrafficLights(List<TrafficLightDTO> tls, String filePath) throws Exception {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        document.add(new Paragraph("Traffic Lights in Simulation", titleFont));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);

        addHeader(table, "TrafficLightID");
        addHeader(table, "Position");
        addHeader(table, "CurrentPhase");

        for (TrafficLightDTO t : tls) {
            addCell(table, t.getJunction().getId());
            addCell(table, safe(t.getJunction().getPosition() != null ? t.getJunction().getPosition().toString() : null));
            addCell(table, safe(t.getTlsController() != null ? t.getTlsController().getProgramID() : null));
        }

        document.add(table);
        document.close();
    }

    // ------------------------ ANALYTICS ---------------------------------------

    public static void exportAnalytics(AnalyticsResult r, String filePath) throws Exception {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        document.add(new Paragraph("Analytics Summary", titleFont));
        document.add(Chunk.NEWLINE);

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

        document.add(table);
        document.close();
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
    public static void addImages(Document document, List<Image> images) throws Exception {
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

