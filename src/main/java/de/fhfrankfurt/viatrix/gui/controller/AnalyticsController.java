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

    // LineCharts
    @FXML
    private LineChart<Number, Number> emissionsLineChart;

    @FXML
    private LineChart<Number, Number> speedLineChart;

    @FXML
    private LineChart<Number, Number> consumptionLineChart;

    // Achsen (aus FXML)
    @FXML
    private NumberAxis emissionsXAxis;
    @FXML
    private NumberAxis emissionsYAxis;

    @FXML
    private NumberAxis speedXAxis;
    @FXML
    private NumberAxis speedYAxis;

    @FXML
    private NumberAxis consumptionXAxis;
    @FXML
    private NumberAxis consumptionYAxis;

    private final SimulationManager manager = SimulationManager.getInstance();
    private final TraasWrapper wrapper = manager.getTraasWrapper();

    private Timeline chartUpdater;

    @FXML
    public void initialize() {
        setupCharts();
        startChartUpdater();
    }

    /**
     * Schritt 1: Charts einrichten
     */
    private void setupCharts() {
        // Emissions Chart
        emissionsLineChart.setAnimated(false);
        emissionsLineChart.setCreateSymbols(false);
        emissionsLineChart.setTitle("Emissions over Time");
        emissionsLineChart.setLegendVisible(true);
        emissionsXAxis.setLabel("Time [s]");
        emissionsYAxis.setLabel("Emissions [g]");

        // Speed Chart
        speedLineChart.setAnimated(false);
        speedLineChart.setCreateSymbols(false);
        speedLineChart.setTitle("Speed over Time");
        speedLineChart.setLegendVisible(true);
        speedXAxis.setLabel("Time [s]");
        speedYAxis.setLabel("Speed [m/s]");

        // Consum chart
        consumptionLineChart.setAnimated(false);
        consumptionLineChart.setCreateSymbols(false);
        consumptionLineChart.setTitle("Energy Consumption");
        consumptionLineChart.setLegendVisible(true);
        consumptionXAxis.setLabel("Time [s]");
        consumptionYAxis.setLabel("Consumption");
    }

    /**
     * Schritt 2: Periodisches Update nur wenn Simulation läuft
     */
    private void startChartUpdater() {
        chartUpdater = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (!manager.isPaused()) {
                updateCharts();
            }
        }));
        chartUpdater.setCycleCount(Timeline.INDEFINITE);
        chartUpdater.play();
    }

    /**
     * Schritt 3: Zugriff auf Stats und Chart-Daten setzen
     */
    private void updateCharts() {
        try {
            List<VehicleDTO> vehicles = wrapper.getVehicleList();
            AnalyticsService service = new AnalyticsService();
            AnalyticsResult result = service.calculateAnalytics(vehicles);

            Platform.runLater(() -> {
                updateEmissionsChart(result);
                updateSpeedChart(result);
                updateConsumptionChart(result);
            });

        } catch (Exception e) {
            logger.severe("Error updating charts: " + e.getMessage());
        }
    }

    private void updateEmissionsChart(AnalyticsResult result) {
        emissionsLineChart.getData().clear();
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("CO2");

        result.getTimeEmissionsMap().forEach((time, value) ->
                series.getData().add(new XYChart.Data<>(time, value))
        );

        emissionsLineChart.getData().add(series);
    }

    private void updateSpeedChart(AnalyticsResult result) {
        speedLineChart.getData().clear();
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Avg Speed");

        result.getTimeSpeedMap().forEach((time, value) ->
                series.getData().add(new XYChart.Data<>(time, value))
        );

        speedLineChart.getData().add(series);
    }

    private void updateConsumptionChart(AnalyticsResult result) {
        consumptionLineChart.getData().clear();
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Energy");
        result.getTimeConsumptionMap().forEach((time, value) ->
                series.getData().add(new XYChart.Data<>(time, value))
        );
        consumptionLineChart.getData().add(series);
    }

    /**
     * Schritt 4: Export Charts → Image → PDF
     */
    public void exportChartsAsPDF(String fileName) {
        try {
            // Neues PDF öffnen
            PDFExporter.newDocument(fileName);

            //  Emissions-Chart → Image
            WritableImage snapshot = emissionsLineChart.snapshot(new SnapshotParameters(), null);
            BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snapshot, null);

            // BufferedImage → iText Image → PDF
            PDFExporter.addImage(bufferedImage);

            // PDF schließen
            PDFExporter.exportDocument();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}