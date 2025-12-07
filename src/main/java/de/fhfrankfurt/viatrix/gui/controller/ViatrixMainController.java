package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.models.Vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.analytics.export.CSVExporter;
import de.fhfrankfurt.viatrix.core.analytics.export.PDFExporter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ViatrixMainController {

    private static final Logger logger = Logger.getLogger(ViatrixMainController.class.getName());

    @FXML
    private Button exportCsvButton;

    @FXML
    private Button exportPdfButton;

    @FXML
    private Button exportAnalyticsPdfButton;

    private Stage primaryStage;

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    @FXML
    public void initialize() {
        // Button-Events
        exportCsvButton.setOnAction(event -> exportVehiclesToCSV());
        exportPdfButton.setOnAction(event -> exportVehiclesToPDF());
        exportAnalyticsPdfButton.setOnAction(event -> exportAnalyticsToPDF());
    }

    private void exportVehiclesToCSV() {
        List<VehicleDTO> vehicles = SimulationManager.getInstance().getSimulationState().getVehicles();
        if (vehicles.isEmpty()) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Vehicles CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("vehicles.csv");
        File file = fileChooser.showSaveDialog(primaryStage);

        if (file != null) {
            try {
                CSVExporter.exportVehiclesToCSV(vehicles, file.getAbsolutePath());
                logger.info("CSV exported successfully: " + file.getAbsolutePath());
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to export CSV", e);
            }
        }
    }

    private void exportVehiclesToPDF() {
        List<VehicleDTO> vehicles = SimulationManager.getInstance().getSimulationState().getVehicles();
        if (vehicles.isEmpty()) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Vehicles PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("vehicles.pdf");
        File file = fileChooser.showSaveDialog(primaryStage);

        if (file != null) {
            try {
                PDFExporter.exportVehiclesToPDF(vehicles, file.getAbsolutePath());
                logger.info("PDF exported successfully: " + file.getAbsolutePath());
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to export PDF", e);
            }
        }
    }

    private void exportAnalyticsToPDF() {
        AnalyticsResult result = SimulationManager.getInstance()
                .getAnalyticsService()
                .calculateCurrentSimulationAnalytics();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Analytics PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("analytics.pdf");
        File file = fileChooser.showSaveDialog(primaryStage);

        if (file != null) {
            try {
                PDFExporter.exportAnalyticsToPDF(result, file.getAbsolutePath());
                logger.info("Analytics PDF exported successfully: " + file.getAbsolutePath());
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to export Analytics PDF", e);
            }
        }
    }
}
