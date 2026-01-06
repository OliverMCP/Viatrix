package de.fhfrankfurt.viatrix.core.analytics.export;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.tudresden.sumo.objects.SumoPosition2D;

import java.io.FileOutputStream;
import java.util.List;

/**
 * PDFExporter is responsible for exporting simulation data such as vehicles,
 * lanes, traffic lights, analytics results and images of charts to a PDF document.
 */
public class PDFExporter {

    // ------------------------ FORMATTING --------------------------------------
    private static final Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
    private static final Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
    private static final Font cellFont = new Font(Font.FontFamily.HELVETICA, 11);
    private static Document document;

    private PDFExporter() {
        // Static class
    }

    // ------------------------ DOCUMENT SETUP -----------------------------------
    /**
     * Creates a new PDF document at the specified file path.
     *
     * @param filePath The path where the PDF document will be saved.
     * @throws Exception If document creation fails.
     */
    public static void newDocument(String filePath) throws Exception {
        document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();
    }

    /**
     * Exports and closes the current PDF document.
     *
     * @throws Exception If exporting fails.
     */
    public static void exportDocument() throws Exception {
        if (document != null) {
            document.close();
        }
        // Clear reference
        document = null;
    }


    // ------------------------ VEHICLES ----------------------------------------

    /**
     * Adds a table of vehicles to the PDF document.
     *
     * @param vehicles The list of VehicleDTOs to add.
     * @throws Exception If adding vehicles fails.
     */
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

    /**
     * Adds a table of lanes to the PDF document.
     *
     * @param lanes The list of LaneDTOs to add.
     * @throws Exception If adding lanes fails.
     */
    public static void addLanes(List<LaneDTO> lanes) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        addHeader(table, "LaneID");
        addHeader(table, "ShapePoints");

        for (LaneDTO lane : lanes) {
            String coordsStr = "N/A";

            if (lane != null && lane.getPositions() != null && lane.getPositions().coords != null
                    && !lane.getPositions().coords.isEmpty()) {

                // Use first point to avoid long strings and out-of-bounds access.
                // If more points exist, append an indicator.
                try {
                    Object pt = lane.getPositions().coords.get(0); // generic access, original DTO defines fields
                    // Attempt to extract x/y via reflection-like access if types are known.
                    // Commonly the point has public fields x and y (used previously). Try cast defensively.
                    double x = ((SumoPosition2D) pt).x;
                    double y = ((SumoPosition2D) pt).y;
                    coordsStr = String.format("%.2f,%.2f", x, y);

                    int n = lane.getPositions().coords.size();
                    if (n > 1) {
                        coordsStr += " ... (" + n + " pts)";
                    }
                } catch (Exception ex) {
                    // Fallback: avoid throwing; keep coordsStr as "N/A"
                    coordsStr = "N/A";
                }
            }

            addCell(table, lane != null ? lane.getId() : "N/A");
            addCell(table, safe(coordsStr));
        }

        document.add(new Paragraph("Lanes in Simulation", titleFont));
        document.add(Chunk.NEWLINE);
        document.add(table);
    }


    // ------------------------ TRAFFIC LIGHTS ----------------------------------

    /**
     * Adds a table of traffic lights to the PDF document.
     *
     * @param tls The list of TrafficLightDTOs to add.
     * @throws Exception If adding traffic lights fails.
     */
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
            addCell(table, safe(t.getProgram() != null ? t.getProgram().subID : null));
        }

        document.add(new Paragraph("Traffic Lights in Simulation", titleFont));
        document.add(Chunk.NEWLINE);
        document.add(table);
    }

    // ------------------------ ANALYTICS ---------------------------------------

    /**
     * Adds analytics results to the PDF document.
     *
     * @param r The AnalyticsResult containing the metrics to add.
     * @throws Exception If adding analytics fails.
     */
    public static void addAnalytics(AnalyticsResult r) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        addHeader(table, "Metric");
        addHeader(table, "Value");

        addMetric(table, "Total Distance", r.getTotalDistance());
        addMetric(table, "Average Distance", r.getAvgDistance());

        addMetric(table, "Average Speed", r.getAvgSpeed());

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

    /**
     * Adds a header cell to the table.
     *
     * @param table The table to add the header to.
     * @param text  The text content of the header.
     */
    private static void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, headerFont));
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    /**
     * Adds a regular cell to the table.
     *
     * @param table The table to add the cell to.
     * @param text  The text content of the cell.
     */
    private static void addCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "N/A", cellFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    /**
     * Adds a metric row to the table.
     *
     * @param table  The table to add the metric to.
     * @param metric The name of the metric.
     * @param value  The value of the metric.
     */
    private static void addMetric(PdfPTable table, String metric, double value) {
        addCell(table, metric);
        addCell(table, String.valueOf(value));
    }

    /**
     * Safely converts an object to string, returning "N/A" if null.
     *
     * @param o The object to convert.
     * @return The string representation or "N/A".
     */
    private static String safe(Object o) {
        return o == null ? "N/A" : o.toString();
    }

    // ------------------------ IMAGE SUPPORT -----------------------------

    /**
     * Adds a single chart image to the PDF document.
     *
     * @param bImg The BufferedImage (e.g. JavaFX chart snapshot) to add.
     * @throws Exception If adding the image fails.
     */
    public static void addImage(java.awt.image.BufferedImage bImg) throws Exception {
        if (bImg == null) return; // nichts tun, wenn null

        // Konvertiere BufferedImage zu iText Image
        Image img = fromBufferedImage(bImg);

        if (img != null) {
            img.scaleToFit(500, 350);                 // Größe anpassen
            img.setAlignment(Element.ALIGN_CENTER);   // zentrieren
            document.add(Chunk.NEWLINE);
            document.add(img);                        // Bild ins PDF einfügen
            document.add(Chunk.NEWLINE);
        }
    }
    /**
     * Adds multiple chart images to the PDF document.
     *
     * @param images List of BufferedImages to add.
     * @throws Exception If adding an image fails.
     */
    public static void addImages(List<java.awt.image.BufferedImage> images) throws Exception {
        if (images == null || images.isEmpty()) return;

        for (java.awt.image.BufferedImage img : images) {
            addImage(img);
        }
    }
    /**
     * Loads PNG/JPG from a file on disk.
     *
     * @param path The file path to the image.
     * @return The loaded iText Image, or null if loading failed.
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
     * Converts BufferedImage to iText Image (useful for JavaFX snapshots and charts)
     *
     * @param bImg The BufferedImage to convert.
     * @return The converted iText Image, or null if conversion failed.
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

