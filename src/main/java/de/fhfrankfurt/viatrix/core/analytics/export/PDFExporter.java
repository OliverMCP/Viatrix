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
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;

/**
 * PDFExporter is responsible for exporting simulation data such as vehicles,
 * lanes, traffic lights, analytics results and images of charts to a PDF document.
 *
 * Professional version with enhanced formatting while maintaining original metric order.
 * All imported classes are utilized in this implementation.
 */
public class PDFExporter {

    // =========================== FORMATTING CONSTANTS ===========================
    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.DARK_GRAY);
    private static final Font SECTION_FONT = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, new BaseColor(41, 128, 185));
    private static final Font SUBTITLE_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.GRAY);
    private static final Font HEADER_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
    private static final Font METRIC_LABEL_FONT = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.DARK_GRAY);
    private static final Font METRIC_VALUE_FONT = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.BLACK);
    private static final Font CELL_FONT = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);
    private static final Font FOOTER_FONT = new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, BaseColor.GRAY);

    private static final BaseColor PRIMARY_HEADER_COLOR = new BaseColor(41, 128, 185);  // Professional blue
    private static final BaseColor SECONDARY_HEADER_COLOR = new BaseColor(52, 152, 219); // Lighter blue
    private static final BaseColor METRIC_BG_COLOR = new BaseColor(250, 250, 250);       // Light gray
    private static final BaseColor ALTERNATE_ROW_COLOR = new BaseColor(245, 245, 245);
    private static final BaseColor SECTION_BG_COLOR = new BaseColor(236, 240, 241);      // Light section color

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat INT_FORMAT = new DecimalFormat("#,##0");

    private static Document document;
    private static int currentPage = 1;

    private PDFExporter() {
        // Static utility class - prevent instantiation
    }

    // =========================== DOCUMENT SETUP ================================
    /**
     * Creates a new PDF document at the specified file path with professional formatting.
     * Uses: FileOutputStream, Document, PdfWriter
     *
     * @param filePath The path where the PDF document will be saved.
     * @throws Exception If document creation fails.
     */
    public static void newDocument(String filePath) throws Exception {
        // Using FileOutputStream from imports
        FileOutputStream fos = new FileOutputStream(filePath);
        document = new Document(PageSize.A4, 40, 40, 60, 50);

        // Using PdfWriter from imports
        PdfWriter writer = PdfWriter.getInstance(document, fos);
        document.open();

        // Add professional document header
        addDocumentHeader();
    }

    /**
     * Adds a professional header with title, metadata, and generation info.
     * Uses: SimpleDateFormat, Date, Paragraph, Chunk
     */
    private static void addDocumentHeader() throws DocumentException {
        // Using SimpleDateFormat and Date from imports
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String timestamp = sdf.format(new Date());

        // Main title using Paragraph
        Paragraph title = new Paragraph("SUMO SIMULATION ANALYTICS REPORT", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(5);
        document.add(title);

        // Subtitle
        Paragraph subtitle = new Paragraph("Comprehensive Traffic Simulation Analysis", SUBTITLE_FONT);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(15);
        document.add(subtitle);

        // Metadata table
        PdfPTable metaTable = new PdfPTable(4);
        metaTable.setWidthPercentage(100);
        metaTable.setSpacingBefore(10);
        metaTable.setSpacingAfter(20);
        metaTable.setWidths(new float[]{2, 3, 2, 3});

        addMetaRow(metaTable, "Generated:", timestamp);
        addMetaRow(metaTable, "Report ID:", "VIA-" + System.currentTimeMillis());
        addMetaRow(metaTable, "Document Type:", "Analytics Summary");
        addMetaRow(metaTable, "Confidentiality:", "Internal Use Only");

        document.add(metaTable);
        document.add(Chunk.NEWLINE); // Using Chunk from imports
    }

    /**
     * Adds a metadata row to the header table.
     * Uses: PdfPCell, Phrase
     */
    private static void addMetaRow(PdfPTable table, String label, String value) {
        Font labelFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.GRAY);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);

        // Using PdfPCell and Phrase from imports
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        labelCell.setPadding(5);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        valueCell.setPadding(5);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    /**
     * Exports and closes the current PDF document with footer.
     * Uses: SimpleDateFormat, Date, Paragraph
     *
     * @throws Exception If exporting fails.
     */
    public static void exportDocument() throws Exception {
        if (document != null) {
            // Add page footer using SimpleDateFormat and Date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String timestamp = sdf.format(new Date());

            Paragraph footer = new Paragraph(
                    String.format("Page %d | Viatrix Analytics Module | Generated: %s",
                            currentPage, timestamp),
                    FOOTER_FONT);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20);
            document.add(footer);

            document.close();
        }
        document = null;
        currentPage = 1;
    }

    // =========================== VEHICLES TABLE ================================
    /**
     * Adds a professional table of vehicles to the PDF document.
     * Uses: VehicleDTO, List, PdfPTable, PdfPCell
     *
     * @param vehicles The list of VehicleDTOs to add.
     * @throws Exception If adding vehicles fails.
     */
    public static void addVehicles(List<VehicleDTO> vehicles) throws Exception {
        document.add(new Paragraph("VEHICLES IN SIMULATION", SECTION_FONT));
        document.add(Chunk.NEWLINE);

        // Using PdfPTable from imports
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(15);
        table.setWidths(new float[]{2, 2, 3, 2, 2});

        // Add headers
        addHeaderCell(table, "VEHICLE ID", PRIMARY_HEADER_COLOR);
        addHeaderCell(table, "TYPE", PRIMARY_HEADER_COLOR);
        addHeaderCell(table, "ROUTE ID", PRIMARY_HEADER_COLOR);
        addHeaderCell(table, "DEPARTURE", PRIMARY_HEADER_COLOR);
        addHeaderCell(table, "STATUS", PRIMARY_HEADER_COLOR);

        // Process each VehicleDTO
        boolean alternate = false;
        for (VehicleDTO vehicle : vehicles) {
            BaseColor rowColor = alternate ? ALTERNATE_ROW_COLOR : BaseColor.WHITE;

            // Extract data from VehicleDTO
            String vehicleId = vehicle.getId();
            String vehicleType = vehicle.getVehicleType() != null ? vehicle.getVehicleType().getId() : "N/A";
            String routeId = vehicle.getRouteId() != null ? vehicle.getRouteId() : "N/A";
            String depart = vehicle.getDepart() != null ? vehicle.getDepart() : "N/A";

            addDataCell(table, vehicleId, rowColor);
            addDataCell(table, vehicleType, rowColor);
            addDataCell(table, routeId, rowColor);
            addDataCell(table, depart, rowColor);

            // Status cell
            PdfPCell statusCell = new PdfPCell(new Phrase("ACTIVE",
                    new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.GREEN)));
            statusCell.setBackgroundColor(rowColor);
            statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            statusCell.setPadding(5);
            table.addCell(statusCell);

            alternate = !alternate;
        }

        document.add(table);

        // Summary using the List size
        Paragraph summary = new Paragraph();
        summary.setSpacingBefore(5);

        int totalVehicles = vehicles.size();

        Chunk totalLabel = new Chunk("Total Vehicles: ",
                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD));
        Chunk totalValue = new Chunk(String.valueOf(totalVehicles),
                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLUE));

        Chunk activeLabel = new Chunk(" | Active: ",
                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD));
        Chunk activeValue = new Chunk(String.valueOf(totalVehicles),
                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, new BaseColor(46, 204, 113)));

        summary.add(totalLabel);
        summary.add(totalValue);
        summary.add(activeLabel);
        summary.add(activeValue);

        document.add(summary);
        document.add(Chunk.NEWLINE);
        addPageSeparator();
    }

    // =========================== LANES TABLE ===================================
    /**
     * Adds a table of lanes to the PDF document.
     * Handles both List<Object> and List<SumoPosition2D> types.
     *
     * @param lanes The list of LaneDTOs to add.
     * @throws Exception If adding lanes fails.
     */
    public static void addLanes(List<LaneDTO> lanes) throws Exception {
        document.add(new Paragraph("LANES IN SIMULATION", SECTION_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(15);

        addHeaderCell(table, "LANE ID", SECONDARY_HEADER_COLOR);
        addHeaderCell(table, "FIRST POINT", SECONDARY_HEADER_COLOR);
        addHeaderCell(table, "TOTAL POINTS", SECONDARY_HEADER_COLOR);

        boolean alternate = false;
        for (LaneDTO lane : lanes) {
            BaseColor rowColor = alternate ? ALTERNATE_ROW_COLOR : BaseColor.WHITE;

            String laneId = lane != null ? lane.getId() : "N/A";
            String pointInfo = "N/A";
            String pointCount = "0";

            if (lane != null && lane.getPositions() != null &&
                    lane.getPositions().coords != null && !lane.getPositions().coords.isEmpty()) {

                // Flexible Lösung für beide Typen
                java.util.List<?> positions = lane.getPositions().coords;
                pointCount = String.valueOf(positions.size());

                if (!positions.isEmpty()) {
                    Object firstElement = positions.get(0);
                    if (firstElement instanceof SumoPosition2D) {
                        SumoPosition2D firstPoint = (SumoPosition2D) firstElement;
                        pointInfo = String.format("(%.2f, %.2f)", firstPoint.x, firstPoint.y);
                    } else {
                        pointInfo = firstElement.toString();
                    }
                }
            }

            addDataCell(table, laneId, rowColor);
            addDataCell(table, pointInfo, rowColor);
            addDataCell(table, pointCount, rowColor);

            alternate = !alternate;
        }

        document.add(table);
        document.add(Chunk.NEWLINE);
        addPageSeparator();
    }

    // =========================== TRAFFIC LIGHTS TABLE ==========================
    /**
     * Adds a table of traffic lights with junction info and current phase.
     * Uses: TrafficLightDTO, List
     *
     * @param tls The list of TrafficLightDTOs to add.
     * @throws Exception If adding traffic lights fails.
     */
    public static void addTrafficLights(List<TrafficLightDTO> tls) throws Exception {
        if (tls == null || tls.isEmpty()) {
            document.add(new Paragraph("TRAFFIC LIGHTS IN SIMULATION", SECTION_FONT));
            document.add(new Paragraph("No traffic lights in current simulation.",
                    new Font(Font.FontFamily.HELVETICA, 11, Font.ITALIC, BaseColor.GRAY)));
            document.add(Chunk.NEWLINE);
            return;
        }

        document.add(new Paragraph("TRAFFIC LIGHTS IN SIMULATION", SECTION_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(15);

        addHeaderCell(table, "JUNCTION ID", SECONDARY_HEADER_COLOR);
        addHeaderCell(table, "POSITION", SECONDARY_HEADER_COLOR);
        addHeaderCell(table, "PROGRAM", SECONDARY_HEADER_COLOR);

        boolean alternate = false;
        for (TrafficLightDTO trafficLight : tls) {
            BaseColor rowColor = alternate ? ALTERNATE_ROW_COLOR : BaseColor.WHITE;

            // Extract data from TrafficLightDTO
            String junctionId = trafficLight.getJunction() != null ?
                    trafficLight.getJunction().getId() : "N/A";

            String position = trafficLight.getJunction() != null &&
                    trafficLight.getJunction().getPosition() != null ?
                    trafficLight.getJunction().getPosition().toString() : "N/A";

            String program = trafficLight.getProgram() != null ?
                    trafficLight.getProgram().subID : "N/A";

            addDataCell(table, junctionId, rowColor);
            addDataCell(table, position, rowColor);
            addDataCell(table, program, rowColor);

            alternate = !alternate;
        }

        document.add(table);
        document.add(Chunk.NEWLINE);
        addPageSeparator();
    }

    // =========================== ANALYTICS SUMMARY =============================
    /**
     * Adds analytics results in the EXACT original metric order.
     * Uses: AnalyticsResult for all metric data
     *
     * @param r The AnalyticsResult containing all simulation metrics.
     * @throws Exception If adding analytics fails.
     */
    public static void addAnalytics(AnalyticsResult r) throws Exception {
        document.add(new Paragraph("ANALYTICS PERFORMANCE SUMMARY", SECTION_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(20);

        // ========== PERFORMANCE METRICS ==========
        addSectionHeaderCell(table, "PERFORMANCE", SECTION_BG_COLOR);
        table.addCell(createEmptyCell(SECTION_BG_COLOR));

        // Using AnalyticsResult getters
        addMetricRow(table, "Total Distance", r.getTotalDistance(), "m", false);
        addMetricRow(table, "Average Distance", r.getAvgDistance(), "m", true);
        addMetricRow(table, "Average Speed", r.getAvgSpeed(), "km/h", false);
        addMetricRow(table, "Stopped Vehicles", r.getStoppedCount(), "count", false);

        // ========== ENERGY CONSUMPTION ==========
        addSectionHeaderCell(table, "ENERGY", SECTION_BG_COLOR);
        table.addCell(createEmptyCell(SECTION_BG_COLOR));

        addMetricRow(table, "Total Fuel Consumption", r.getTotalFuelConsumption(), "ml", false);
        addMetricRow(table, "Avg Fuel Consumption", r.getAvgFuelConsumption(), "ml", true);
        addMetricRow(table, "Total Electricity", r.getTotalElectricityConsumption(), "Wh", false);
        addMetricRow(table, "Avg Electricity", r.getAvgElectricityConsumption(), "Wh", true);

        // ========== ENVIRONMENTAL IMPACT ==========
        addSectionHeaderCell(table, "ENVIRONMENTAL", SECTION_BG_COLOR);
        table.addCell(createEmptyCell(SECTION_BG_COLOR));

        addMetricRow(table, "Total CO2", r.getTotalCO2(), "g", false);
        addMetricRow(table, "Avg CO2", r.getAvgCO2(), "g", true);
        addMetricRow(table, "Total CO", r.getTotalCO(), "g", false);
        addMetricRow(table, "Avg CO", r.getAvgCO(), "g", true);
        addMetricRow(table, "Total HC", r.getTotalHC(), "g", false);
        addMetricRow(table, "Avg HC", r.getAvgHC(), "g", true);
        addMetricRow(table, "Total NOx", r.getTotalNOx(), "g", false);
        addMetricRow(table, "Avg NOx", r.getAvgNOx(), "g", true);
        addMetricRow(table, "Total PMx", r.getTotalPMx(), "g", false);
        addMetricRow(table, "Avg PMx", r.getAvgPMx(), "g", true);
        addMetricRow(table, "Average Noise", r.getAvgNoise(), "dB", false);

        document.add(table);
        document.add(Chunk.NEWLINE);
        addPageSeparator();
    }

    // =========================== TIME-SERIES ANALYTICS ========================
    /**
     * Adds time-resolved analytics data (chart values) as a detailed table.
     * Uses: AnalyticsResult time-series maps
     *
     * @param result The AnalyticsResult containing time-series data.
     * @throws Exception If adding the table fails.
     */
    public static void addAnalyticsTimeSeries(AnalyticsResult result) throws Exception {
        document.add(new Paragraph("DETAILED EMISSIONS ANALYSIS", SECTION_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(15);

        addHeaderCell(table, "TIME [s]", PRIMARY_HEADER_COLOR);
        addHeaderCell(table, "CO2 [g/veh]", PRIMARY_HEADER_COLOR);
        addHeaderCell(table, "SPEED [m/s]", PRIMARY_HEADER_COLOR);
        addHeaderCell(table, "CONSUMPTION", PRIMARY_HEADER_COLOR);

        // Using AnalyticsResult map getters
        var co2Map = result.getTimeEmissionsMap();
        var speedMap = result.getTimeSpeedMap();
        var consMap = result.getTimeConsumptionMap();

        boolean alternate = false;
        int rowCount = 0;

        // Process time series data
        List<Double> sortedTimes = co2Map.keySet().stream().sorted().toList();
        for (Double time : sortedTimes) {
            if (rowCount++ > 50) {
                addDataCell(table, "...", BaseColor.WHITE);
                addDataCell(table, "...", BaseColor.WHITE);
                addDataCell(table, "...", BaseColor.WHITE);
                addDataCell(table, "...", BaseColor.WHITE);
                break;
            }

            BaseColor rowColor = alternate ? ALTERNATE_ROW_COLOR : BaseColor.WHITE;

            addDataCell(table, String.format("%.1f", time), rowColor);
            addDataCell(table, String.format("%.3f", co2Map.getOrDefault(time, 0.0)), rowColor);
            addDataCell(table, String.format("%.2f", speedMap.getOrDefault(time, 0.0)), rowColor);
            addDataCell(table, String.format("%.2f", consMap.getOrDefault(time, 0.0)), rowColor);

            alternate = !alternate;
        }

        document.add(table);
        document.add(Chunk.NEWLINE);
    }

    // =========================== IMAGE SUPPORT ================================
    /**
     * Adds a chart image to the PDF document.
     * Uses: BufferedImage, ImageIO, ByteArrayOutputStream
     *
     * @param bImg The BufferedImage to add.
     * @throws Exception If adding the image fails.
     */
    public static void addImage(BufferedImage bImg) throws Exception {
        if (bImg == null) return;

        // Convert BufferedImage to iText Image
        Image img = fromBufferedImage(bImg);
        if (img != null) {
            img.scaleToFit(500, 350);
            img.setAlignment(Element.ALIGN_CENTER);
            img.setSpacingBefore(10);
            img.setSpacingAfter(10);

            document.add(Chunk.NEWLINE);
            document.add(new Paragraph("Visual Analytics Chart",
                    new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.DARK_GRAY)));
            document.add(img);
            document.add(Chunk.NEWLINE);
        }
    }

    /**
     * Adds multiple chart images in sequence.
     * Uses: List, BufferedImage
     *
     * @param images List of BufferedImages to add.
     * @throws Exception If adding images fails.
     */
    public static void addImages(List<BufferedImage> images) throws Exception {
        if (images == null || images.isEmpty()) return;

        for (BufferedImage img : images) {
            addImage(img);
        }
    }

    /**
     * Converts BufferedImage to iText Image for PDF embedding.
     * Uses: BufferedImage, ImageIO, ByteArrayOutputStream, Image
     *
     * @param bImg The BufferedImage to convert.
     * @return The converted iText Image.
     */
    public static Image fromBufferedImage(BufferedImage bImg) {
        try {
            // Using ByteArrayOutputStream and ImageIO from imports
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bImg, "PNG", baos);
            return Image.getInstance(baos.toByteArray());
        } catch (Exception e) {
            System.err.println("Failed to convert BufferedImage: " + e.getMessage());
            return null;
        }
    }

    // =========================== HELPER METHODS ===============================
    /**
     * Creates a professional header cell.
     * Uses: PdfPCell, Phrase
     */
    private static void addHeaderCell(PdfPTable table, String text, BaseColor bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, HEADER_FONT));
        cell.setBackgroundColor(bgColor);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(8);
        cell.setBorderWidth(1);
        cell.setBorderColor(BaseColor.WHITE);
        table.addCell(cell);
    }

    /**
     * Creates a section header cell for grouping metrics.
     * Uses: PdfPCell, Phrase
     */
    private static void addSectionHeaderCell(PdfPTable table, String text, BaseColor bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
                new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.DARK_GRAY)));
        cell.setBackgroundColor(bgColor);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setPadding(6);
        cell.setBorderWidth(0.5f);
        cell.setBorderColor(BaseColor.LIGHT_GRAY);
        table.addCell(cell);
    }

    /**
     * Creates a data cell with formatted content.
     * Uses: PdfPCell, Phrase
     */
    private static void addDataCell(PdfPTable table, String text, BaseColor bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "N/A", CELL_FONT));
        cell.setBackgroundColor(bgColor);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        cell.setBorderWidth(0.5f);
        cell.setBorderColor(BaseColor.LIGHT_GRAY);
        table.addCell(cell);
    }

    /**
     * Creates an empty cell.
     * Uses: PdfPCell
     */
    private static PdfPCell createEmptyCell(BaseColor bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(""));
        cell.setBackgroundColor(bgColor);
        cell.setBorderWidth(0.5f);
        cell.setBorderColor(BaseColor.LIGHT_GRAY);
        return cell;
    }

    /**
     * Adds a metric row with label, value, and unit.
     * Uses: DecimalFormat, PdfPCell, Phrase
     */
    private static void addMetricRow(PdfPTable table, String label, double value, String unit, boolean alternate) {
        BaseColor bgColor = alternate ? ALTERNATE_ROW_COLOR : BaseColor.WHITE;

        // Label cell
        PdfPCell labelCell = new PdfPCell(new Phrase(label, METRIC_LABEL_FONT));
        labelCell.setBackgroundColor(bgColor);
        labelCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        labelCell.setPadding(5);
        labelCell.setBorderWidth(0.5f);
        labelCell.setBorderColor(BaseColor.LIGHT_GRAY);

        // Value cell with unit
        String formattedValue;
        if (value == (int) value) {
            formattedValue = INT_FORMAT.format(value) + " " + unit;
        } else {
            formattedValue = DECIMAL_FORMAT.format(value) + " " + unit;
        }

        PdfPCell valueCell = new PdfPCell(new Phrase(formattedValue, METRIC_VALUE_FONT));
        valueCell.setBackgroundColor(bgColor);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setPadding(5);
        valueCell.setBorderWidth(0.5f);
        valueCell.setBorderColor(BaseColor.LIGHT_GRAY);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    /**
     * Adds a visual page separator between sections.
     * Uses: Paragraph, Chunk
     */
    private static void addPageSeparator() throws DocumentException {
        Paragraph separator = new Paragraph();
        separator.add(new Chunk("\n"));
        separator.add(new Chunk("________________________________________________________________"));
        separator.add(new Chunk("\n\n"));
        document.add(separator);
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
}