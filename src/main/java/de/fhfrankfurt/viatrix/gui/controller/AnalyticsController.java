package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.analytics.export.PDFExporter;
import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsService;
import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.image.WritableImage;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.logging.Logger;

/**
 * Controller class for the Analytics view.
 * * <p>This controller manages the visualization of real-time simulation data, including
 * CO2 emissions, average vehicle speed, and energy consumption. It also provides
 * functionality to export these visualizations as a PDF report.</p>
 */
public class AnalyticsController {

    private static final Logger logger = Logger.getLogger(AnalyticsController.class.getName());

    // --- FXML Charts ---
    /** Chart displaying average CO2 emissions over time. */
    @FXML
    private LineChart<Number, Number> emissionsLineChart;

    /** Chart displaying average vehicle speed over time. */
    @FXML
    private LineChart<Number, Number> speedLineChart;

    /** Chart displaying average energy/fuel consumption over time. */
    @FXML
    private LineChart<Number, Number> consumptionLineChart;

    @FXML
    private NumberAxis emissionsXAxis, emissionsYAxis;
    @FXML
    private NumberAxis speedXAxis, speedYAxis;
    @FXML
    private NumberAxis consumptionXAxis, consumptionYAxis;

    /** Singleton instance of the simulation manager. */
    private final SimulationManager manager = SimulationManager.getInstance();

    /** Wrapper for the SUMO TraCI API connection. */
    private final TraasWrapper wrapper = manager.getTraasWrapper();

    /** Periodic timer for updating chart data. */
    private Timeline chartUpdater;

    // --- Series für Charts ---
    /** Data series for emissions chart. */
    private final XYChart.Series<Number, Number> emissionsSeries = new XYChart.Series<>();

    /** Data series for speed chart. */
    private final XYChart.Series<Number, Number> speedSeries = new XYChart.Series<>();

    /** Data series for consumption chart. */
    private final XYChart.Series<Number, Number> consumptionSeries = new XYChart.Series<>();

    /** Service used to process raw vehicle data into analytical results. */
    private final AnalyticsService analyticsService = new AnalyticsService();

    /** The current simulation time in seconds. */
    private double currentTime = 0;

    /**
     * Initializes the controller. This method is automatically called after
     * the FXML file has been loaded. It sets up the chart configurations
     * and starts the background update task.
     */
    @FXML
    public void initialize() {
        setupCharts();
        startChartUpdater();
    }

    /**
     * Configures the charts: removes symbols, sets line names, axis labels,
     * and enables automatic Y-axis scaling for visible lines.
     */
    private void setupCharts() {
        // --- Emissions Chart ---
        emissionsLineChart.setAnimated(false);
        emissionsLineChart.setCreateSymbols(false);
        emissionsSeries.setName("Avg CO2 per vehicle");
        emissionsLineChart.getData().add(emissionsSeries);
        emissionsXAxis.setLabel("Time [s]");
        emissionsYAxis.setLabel("CO2 [g/veh]");
        emissionsYAxis.setAutoRanging(true);

        // --- Speed Chart ---
        speedLineChart.setAnimated(false);
        speedLineChart.setCreateSymbols(false);
        speedSeries.setName("Avg Speed per vehicle");
        speedLineChart.getData().add(speedSeries);
        speedXAxis.setLabel("Time [s]");
        speedYAxis.setLabel("Speed [m/s]");
        speedYAxis.setAutoRanging(true);

        // --- Consumption Chart ---
        consumptionLineChart.setAnimated(false);
        consumptionLineChart.setCreateSymbols(false);
        consumptionSeries.setName("Avg Energy per vehicle");
        consumptionLineChart.getData().add(consumptionSeries);
        consumptionXAxis.setLabel("Time [s]");
        consumptionYAxis.setLabel("Consumption");
        consumptionYAxis.setAutoRanging(true);
    }

    /**
     * Starts the Timeline-Updater, which updates the chart every second.
     * Also attaches a listener to clear charts when the simulation is reset.
     */
    private void startChartUpdater() {
        chartUpdater = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (manager.isPaused()) return;

            currentTime = manager.timeProperty().get();
            updateCharts();
        }));
        chartUpdater.setCycleCount(Timeline.INDEFINITE);
        chartUpdater.play();

        manager.resetSimulationProperty().addListener((observable, oldValue, newValue) -> {
            if (Boolean.TRUE.equals(newValue)) {
                resetCharts();
            }
        });
    }

    /**
     * Clears all data points from the chart series.
     */
    private void resetCharts() {
        emissionsSeries.getData().clear();
        speedSeries.getData().clear();
        consumptionSeries.getData().clear();
    }

    /**
     * Retrieves all vehicle data from the simulation, calculates the
     * analytics, and adds new data points to the charts on the JavaFX thread.
     */
    private void updateCharts() {
        try {
            List<VehicleDTO> vehicles = manager.getSimulationState().getVehicles();
            if (vehicles.isEmpty()) return;

            AnalyticsResult result = analyticsService.calculateAnalytics(vehicles);

            Platform.runLater(() -> {
                // --- Emissions ---
                double avgCO2 = result.getAvgCO2();
                emissionsSeries.getData().add(new XYChart.Data<>(currentTime, avgCO2));

                // --- Speed ---
                double avgSpeed = result.getAvgSpeed();
                speedSeries.getData().add(new XYChart.Data<>(currentTime, avgSpeed));

                // --- Consumption ---
                double avgConsumption = result.getAvgFuelConsumption();
                consumptionSeries.getData().add(new XYChart.Data<>(currentTime, avgConsumption));
            });
        } catch (Exception e) {
            logger.severe("Error updating charts: " + e.getMessage());
        }
    }

    /**
     * Captures current chart states and converts them into a list of BufferedImages.
     * * @return A list of {@link BufferedImage} objects representing the charts.
     */
    public List<BufferedImage> getImages() {
        return List.of(
                chartToImage(emissionsLineChart),
                chartToImage(speedLineChart),
                chartToImage(consumptionLineChart)
        );
    }

    /**
     * Converts a JavaFX LineChart into a Swing-compatible BufferedImage.
     * * @param chart The LineChart to capture.
     * @return A {@link BufferedImage} of the chart, or {@code null} if the chart has no size.
     */
    private BufferedImage chartToImage(LineChart<Number, Number> chart) {
        chart.applyCss();
        chart.layout();

        int width = (int) chart.getWidth();
        int height = (int) chart.getHeight();

        if (width <= 0 || height <= 0) {
            logger.warning("Chart " + chart.getId() + " has no size yet, snapshot aborted");
            return null;
        }

        WritableImage fxImage = new WritableImage(width, height);
        chart.snapshot(null, fxImage);

        return SwingFXUtils.fromFXImage(fxImage, null);
    }

    /**
     * Exports the current chart data to a PDF file.
     * * <p>This method performs a snapshot of the charts on the JavaFX thread and
     * uses the {@link PDFExporter} to generate the document.</p>
     * * @param fileName The path or name of the PDF file to be created.
     */
    public void exportChartsAsPDF(String fileName) {
        Platform.runLater(() -> {
            if (emissionsSeries.getData().isEmpty()
                    && speedSeries.getData().isEmpty()
                    && consumptionSeries.getData().isEmpty()) {
                logger.warning("No chart data available – PDF export aborted");
                return;
            }

            try {
                // Short delay to ensure charts are finished rendering
                Timeline delay = new Timeline(
                        new KeyFrame(Duration.millis(200), e -> {
                            try {
                                PDFExporter.newDocument(fileName);
                                PDFExporter.addImages(getImages());
                                PDFExporter.exportDocument();
                            } catch (Exception ex) {
                                logger.severe("Failed to export PDF: " + ex.getMessage());
                            }
                        })
                );
                delay.play();

            } catch (Exception e) {
                logger.severe("Error during PDF export delay: " + e.getMessage());
            }
        });
    }
}