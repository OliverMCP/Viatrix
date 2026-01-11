package de.fhfrankfurt.viatrix.gui.controller;

import atlantafx.base.theme.*;
import de.fhfrankfurt.viatrix.core.analytics.export.CSVExporter;
import de.fhfrankfurt.viatrix.core.analytics.export.PDFExporter;
import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsService;
import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
import de.fhfrankfurt.viatrix.core.models.LaneDTO;
import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.simulation.SimulationState;
import de.fhfrankfurt.viatrix.gui.view.filter.FilterView;
import de.fhfrankfurt.viatrix.utils.DialogUtils;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller class for the main Viatrix application window.
 * This class manages the main layout and interactions within the primary window of the Viatrix application.
 * It also implements the ActionEvents of the MenuBar at the top of the window
 */
public class ViatrixMainController {
    private final Logger logger = Logger.getLogger(ViatrixMainController.class.getName());

    @FXML
    private AnalyticsController analyticsController;

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private VBox topVBox;

    @FXML
    private Accordion guiViewAccordion;

    @FXML
    private CheckMenuItem menuItemViewControls,
            menuItemViewAnalytics;

    @FXML
    private TitledPane injectVehiclePane,
            editVehiclePane,
            editTrafficLightPane,
            analyticsPane,
            filterPane;

    private final SimulationManager manager;
    private final SimulationState state;
    private final TraasWrapper wrapper;

    public ViatrixMainController() {
        this.manager = SimulationManager.getInstance();
        this.wrapper = manager.getTraasWrapper();
        this.state = manager.getSimulationState();
    }

    /**
     * Returns the main BorderPane of the application.
     *
     * @return the main BorderPane
     */
    public BorderPane getMainBorderPane() {
        return mainBorderPane;
    }

    /**
     * Initializes the controller class.
     * This method is automatically called after the fxml file has been loaded.
     * It places the MapView into the center of the Main Window BorderPane.
     *
     * @throws IOException if an I/O error occurs during initialization
     */
    @FXML
    public void initialize() throws IOException {
        // Initialization code here
        mainBorderPane.setCenter(manager.getMapView());
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(new FilterView());
        scrollPane.setFitToWidth(true);
        this.filterPane.setContent(scrollPane);

        // WICHTIG: AnalyticsController laden
        try {
            // Lade die Analytics-FXML
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/de/fhfrankfurt/viatrix/analytics-view.fxml"));
            Node analyticsContent = loader.load(); // FXML laden

            // Controller holen
            analyticsController = loader.getController();

            // TitledPane setzen
            analyticsPane.setContent(analyticsContent);

            // Debug
            if (analyticsController != null) {
                System.out.println("AnalyticsController erfolgreich geladen!");
            } else {
                System.err.println("AnalyticsController ist NULL!");
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Fehler beim Laden der Analytics-FXML: " + e.getMessage());
        }
    }

    public void openSumoConfig() {
        manager.reloadCurrentSimulation();
        manager.loadSimulation();
        logger.info("SUMO configuration file loaded successfully.");
    }

    public void reloadSimulation() {
        manager.reloadCurrentSimulation();
    }

    public void exportAsPDF() throws Exception {
        List<VehicleDTO> vehicles = wrapper.getVehicleList();
        List<LaneDTO> lanes = state.getLanes();
        List<TrafficLightDTO> trafficLights = state.getTrafficLights();
        AnalyticsService analyticsService = new AnalyticsService();
        AnalyticsResult analyticsResult = analyticsService.calculateAnalytics(vehicles);

        String fileName = DialogUtils.saveFile(
                "Export Analytics as PDF",
                "PDF Document",
                "*.pdf",
                "analytics_report.pdf"
        );

        try {
            PDFExporter.newDocument(fileName);
            PDFExporter.addVehicles(vehicles);
            //PDFExporter.addLanes(lanes);
            PDFExporter.addTrafficLights(trafficLights);
            PDFExporter.addAnalytics(analyticsResult);

            // WICHTIG: Charts nur exportieren wenn analyticsController existiert
            if (analyticsController != null) {
                PDFExporter.addImages(analyticsController.getImages());
            } else {
                logger.warning("AnalyticsController is null - cannot export charts");
            }

            PDFExporter.exportDocument();
            logger.info("Analytics report successfully exported as PDF.");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error exporting PDF: " + e.getMessage(), e);
            DialogUtils.showAlert(
                    Alert.AlertType.ERROR,
                    "Error exporting PDF",
                    "An error occurred while exporting the analytics report as PDF.",
                    e.getMessage()
            );
        }
    }

    public void exportAsCSV() {
        List<VehicleDTO> vehicles = state.getVehicles();
        List<LaneDTO> lanes = state.getLanes();
        List<TrafficLightDTO> trafficLights = state.getTrafficLights();

        AnalyticsService analyticsService = new AnalyticsService();
        AnalyticsResult analyticsResult = analyticsService.calculateAnalytics(vehicles);

        String initialFileName = DialogUtils.saveFile(
                "Export Vehicles as CSV",
                "CSV File",
                "*.csv",
                "vehicles.csv"
        );

        String[] fileParts = initialFileName.split("\\.csv");
        String vehicleFileName = fileParts[0] + "_vehicles.csv";
        String laneFileName = fileParts[0] + "_lanes.csv";
        String trafficLightFileName = fileParts[0] + "_traffic_lights.csv";
        String analyticsFileName = fileParts[0] + "_analytics.csv";

        try {
            CSVExporter.exportVehicles(vehicles, vehicleFileName);
            //CSVExporter.exportLanes(lanes, laneFileName);
            CSVExporter.exportTrafficLights(trafficLights, trafficLightFileName);
            CSVExporter.exportAnalytics(analyticsResult, analyticsFileName);
            logger.info("Analytics data successfully exported as CSV.");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error exporting CSV: " + e.getMessage(), e);
            DialogUtils.showAlert(
                    Alert.AlertType.ERROR,
                    "Error exporting CSV",
                    "An error occurred while exporting the analytics data as CSV.",
                    e.getMessage()
            );
        }
    }

    // Rest des Codes bleibt gleich...
    // showSettings(), playPauseSimulation(), etc.

    public void showSettings() {
        DialogUtils.showAlert(Alert.AlertType.NONE, "Settings", null, "Settings dialog is not yet implemented.");
    }

    public void playPauseSimulation() {
        manager.switchPause();
    }

    public void doTimeStep() {
        manager.doTimeStep();
    }

    public void switchControlView() {
        if (menuItemViewControls.isSelected()) {
            showControlViews();
            return;
        }
        hideControlViews();
    }

    public void switchAnalyticsView() {
        if (menuItemViewAnalytics.isSelected()) {
            showAnalyticsView();
            return;
        }
        hideAnalyticsView();
    }

    private void showControlViews() {
        if (guiViewAccordion.getPanes().contains(injectVehiclePane)) return;
        guiViewAccordion.getPanes().addAll(0, List.of(injectVehiclePane, editVehiclePane, editTrafficLightPane));
    }

    private void hideControlViews() {
        guiViewAccordion.getPanes().removeAll(injectVehiclePane, editVehiclePane, editTrafficLightPane);
    }

    private void showAnalyticsView() {
        if (guiViewAccordion.getPanes().contains(analyticsPane)) return;
        guiViewAccordion.getPanes().addAll(analyticsPane, filterPane);
    }

    private void hideAnalyticsView() {
        guiViewAccordion.getPanes().removeAll(analyticsPane, filterPane);
    }

    public void setThemeDefault() {
        Application.setUserAgentStylesheet(null);
    }

    public void setThemePrimerLight() {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
    }

    public void setThemePrimerDark() {
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
    }

    public void setThemeCupertinoLight() {
        Application.setUserAgentStylesheet(new CupertinoLight().getUserAgentStylesheet());
    }

    public void setThemeCupertinoDark() {
        Application.setUserAgentStylesheet(new CupertinoDark().getUserAgentStylesheet());
    }

    public void setThemeNordLight() {
        Application.setUserAgentStylesheet(new NordLight().getUserAgentStylesheet());
    }

    public void setThemeNordDark() {
        Application.setUserAgentStylesheet(new NordDark().getUserAgentStylesheet());
    }

    public void setThemeDracula() {
        Application.setUserAgentStylesheet(new Dracula().getUserAgentStylesheet());
    }

    public void setView2D() {

    }

    public void setView3D() {

    }

    public void openUserDocumentation() {

    }

    public void openTechnicalDocumentation() {

    }

    public void openAboutView() {

    }

}
