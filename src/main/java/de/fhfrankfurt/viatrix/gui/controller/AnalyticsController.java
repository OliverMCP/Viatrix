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
import javafx.scene.SnapshotParameters;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.image.WritableImage;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.logging.Logger;

public class AnalyticsController {

    private static final Logger logger = Logger.getLogger(AnalyticsController.class.getName());

    // --- FXML Charts ---
    @FXML
    private LineChart<Number, Number> emissionsLineChart;
    @FXML
    private LineChart<Number, Number> speedLineChart;
    @FXML
    private LineChart<Number, Number> consumptionLineChart;

    @FXML
    private NumberAxis emissionsXAxis, emissionsYAxis;
    @FXML
    private NumberAxis speedXAxis, speedYAxis;
    @FXML
    private NumberAxis consumptionXAxis, consumptionYAxis;

    private final SimulationManager manager = SimulationManager.getInstance();
    private final TraasWrapper wrapper = manager.getTraasWrapper();
    private Timeline chartUpdater;

    // --- Series für Charts ---
    private final XYChart.Series<Number, Number> emissionsSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> speedSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> consumptionSeries = new XYChart.Series<>();

    private final AnalyticsService analyticsService = new AnalyticsService();

    private double currentTime = 0;

    @FXML
    public void initialize() {
        setupCharts();
        startChartUpdater();
    }

    /**
     * Konfiguriert die Charts: keine Symbole, Liniennamen, Achsenlabels,
     * automatische Y-Achsen Skalierung für sichtbare Linien
     */
    private void setupCharts() {
        // --- Emissions Chart ---
        emissionsLineChart.setAnimated(false);
        emissionsLineChart.setCreateSymbols(false);
        emissionsSeries.setName("Avg CO2 per vehicle");
        emissionsLineChart.getData().add(emissionsSeries);
        emissionsXAxis.setLabel("Time [s]");
        emissionsYAxis.setLabel("CO2 [g/veh]");
        emissionsYAxis.setAutoRanging(true); // wichtig: Y-Achse skaliert automatisch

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
            if (newValue) {
                resetCharts();
            }
        });

    }

    private void resetCharts() {
        emissionsSeries.getData().clear();
        speedSeries.getData().clear();
        consumptionSeries.getData().clear();
    }

    /**
     * Retrieves all vehicle-data from the simulation,
     * calculates the analytics and adds new points to the chart.
     */
    private void updateCharts() {
        try {
            List<VehicleDTO> vehicles = manager.getSimulationState().getVehicles();
            if (vehicles.isEmpty()) return;

            AnalyticsResult result = analyticsService.calculateAnalytics(vehicles);

            // aktuelle Simulationszeit

//            currentTime = manager.timeProperty().get();

                    Platform.runLater(() -> {
                        // --- Emissions ---
                        double avgCO2 = result.getAvgCO2(); // Direkt aus AnalyticsResult
                        emissionsSeries.getData().add(new XYChart.Data<>(currentTime, avgCO2));

                        // --- Speed ---
                        double avgSpeed = result.getAvgSpeed();
                        speedSeries.getData().add(new XYChart.Data<>(currentTime, avgSpeed));

                        // --- Consumption ---
                        double avgConsumption = result.getAvgFuelConsumption(); // oder avgElectricityConsumption
                        consumptionSeries.getData().add(new XYChart.Data<>(currentTime, avgConsumption));
                    });
        } catch (Exception e) {
            logger.severe("Error updating charts: " + e.getMessage());
        }
    }

    // ---------------- PDF Export ----------------

    public List<BufferedImage> getImages() {
        return List.of(
                chartToImage(emissionsLineChart),
                chartToImage(speedLineChart),
                chartToImage(consumptionLineChart)
        );
    }

    private BufferedImage chartToImage(LineChart<Number, Number> chart) {
        //  ZWINGEND notwendig
        chart.applyCss();
        chart.layout();

        int width = (int) chart.getWidth();
        int height = (int) chart.getHeight();

        // Debug – sehr wichtig
//        System.out.println(chart.getId() + " size = " + width + "x" + height);

        if (width <= 0 || height <= 0) {
            System.err.println("Chart has no size yet, snapshot aborted");
            return null;
        }

        WritableImage fxImage = new WritableImage(width, height);
        chart.snapshot(null, fxImage);

        return SwingFXUtils.fromFXImage(fxImage, null);
    }

    public void exportChartsAsPDF(String fileName) {
        Platform.runLater(() -> {

            // Nur exportieren, wenn mindestens ein Chart Daten hat
            if (emissionsSeries.getData().isEmpty()
                    && speedSeries.getData().isEmpty()
                    && consumptionSeries.getData().isEmpty()) {

                System.err.println("No chart data available – PDF export aborted");
                return;
            }

            try {
                // kleine Verzögerung, damit Charts sicher gerendert sind
                Timeline delay = new Timeline(
                        new KeyFrame(Duration.millis(200), e -> {
                            try {
                                PDFExporter.newDocument(fileName);
                                PDFExporter.addImages(getImages());
                                PDFExporter.exportDocument();
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        })
                );
                delay.play();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
