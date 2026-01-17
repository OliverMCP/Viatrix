package de.fhfrankfurt.viatrix.gui.controller;

import atlantafx.base.theme.*;
import de.fhfrankfurt.viatrix.ViatrixApplication;
import de.fhfrankfurt.viatrix.core.analytics.export.CSVExporter;
import de.fhfrankfurt.viatrix.core.analytics.export.PDFExporter;
import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsService;
import de.fhfrankfurt.viatrix.core.api.TraasWrapper;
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
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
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

    /**
     * Constructs the ViatrixMainController and initializes simulation components.
     */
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

        // IMPORTANT: Load AnalyticsController
        try {
            // Lade die Analytics-FXML
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/de/fhfrankfurt/viatrix/analytics-view.fxml"));
            Node analyticsContent = loader.load(); // Load FXML

            // Get Controller
            analyticsController = loader.getController();

            // Set TitledPane
            analyticsPane.setContent(analyticsContent);

            // Debug
            if (analyticsController != null) {
                logger.fine("AnalyticsController erfolgreich geladen!");
            } else {
                logger.severe("AnalyticsController ist NULL!");
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Fehler beim Laden der Analytics-FXML: " + e.getMessage());
        }
    }

    /**
     * Opens and loads a SUMO configuration file into the simulation manager.
     */
    public void openSumoConfig() {
        logger.info("Loading simulation configuration...");
        // Get the simulation config file
        File configFile = DialogUtils.openSumoConfigFile();
        if (!configFile.exists()) {
            logger.severe("Error! Couldn't open the SUMO configuration file.");
            DialogUtils.showAlert(Alert.AlertType.ERROR, "Error", "Error opening file.", "Couldn't open the SUMO configuration file. Make sure the file exists");
            return;
        }

        // Start SUMO with the selected config
        manager.loadSimulation(configFile);
        manager.reloadCurrentSimulation();
    }

    /**
     * Triggers a reload of the currently active simulation.
     */
    public void reloadSimulation() {
        manager.reloadCurrentSimulation();
    }

    /**
     * Exports the current simulation data and charts as a PDF document.
     * @throws Exception if data retrieval or export fails
     */
    public void exportAsPDF() throws Exception {
        List<VehicleDTO> vehicles = wrapper.getVehicleList();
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
            PDFExporter.addTrafficLights(trafficLights);
            PDFExporter.addAnalytics(analyticsResult);

            // IMPORTANT: Only export charts if analyticsController exists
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

    /**
     * Exports simulation data to multiple CSV files.
     */
    public void exportAsCSV() {
        List<VehicleDTO> vehicles = state.getVehicles();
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
        String trafficLightFileName = fileParts[0] + "_traffic_lights.csv";
        String analyticsFileName = fileParts[0] + "_analytics.csv";

        try {
            CSVExporter.exportVehicles(vehicles, vehicleFileName);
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

    /**
     * Displays the settings dialog.
     */
    public void showSettings() {
        DialogUtils.showAlert(Alert.AlertType.NONE, "Settings", null, "Settings dialog is not yet implemented.");
    }

    /**
     * Toggles the play/pause state of the simulation.
     */
    public void playPauseSimulation() {
        manager.switchPause();
    }

    /**
     * Triggers a single time step in the simulation.
     */
    public void doTimeStep() {
        manager.doTimeStep();
    }

    /**
     * Toggles the visibility of the control views based on menu item selection.
     */
    public void switchControlView() {
        if (menuItemViewControls.isSelected()) {
            showControlViews();
            return;
        }
        hideControlViews();
    }

    /**
     * Toggles the visibility of the analytics view based on menu item selection.
     */
    public void switchAnalyticsView() {
        if (menuItemViewAnalytics.isSelected()) {
            showAnalyticsView();
            return;
        }
        hideAnalyticsView();
    }

    /**
     * Adds the simulation control panes to the side accordion.
     */
    private void showControlViews() {
        if (guiViewAccordion.getPanes().contains(injectVehiclePane)) return;
        guiViewAccordion.getPanes().addAll(0, List.of(injectVehiclePane, editVehiclePane, editTrafficLightPane));
    }

    /**
     * Removes the simulation control panes from the side accordion.
     */
    private void hideControlViews() {
        guiViewAccordion.getPanes().removeAll(injectVehiclePane, editVehiclePane, editTrafficLightPane);
    }

    /**
     * Adds the analytics and filter panes to the side accordion.
     */
    private void showAnalyticsView() {
        if (guiViewAccordion.getPanes().contains(analyticsPane)) return;
        guiViewAccordion.getPanes().addAll(analyticsPane, filterPane);
    }

    /**
     * Removes the analytics and filter panes from the side accordion.
     */
    private void hideAnalyticsView() {
        guiViewAccordion.getPanes().removeAll(analyticsPane, filterPane);
    }

    /**
     * Sets the application theme to the system default.
     */
    public void setThemeDefault() {
        Application.setUserAgentStylesheet(null);
    }

    /**
     * Sets the application theme to Primer Light.
     */
    public void setThemePrimerLight() {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Primer Dark.
     */
    public void setThemePrimerDark() {
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Cupertino Light.
     */
    public void setThemeCupertinoLight() {
        Application.setUserAgentStylesheet(new CupertinoLight().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Cupertino Dark.
     */
    public void setThemeCupertinoDark() {
        Application.setUserAgentStylesheet(new CupertinoDark().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Nord Light.
     */
    public void setThemeNordLight() {
        Application.setUserAgentStylesheet(new NordLight().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Nord Dark.
     */
    public void setThemeNordDark() {
        Application.setUserAgentStylesheet(new NordDark().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Dracula.
     */
    public void setThemeDracula() {
        Application.setUserAgentStylesheet(new Dracula().getUserAgentStylesheet());
    }

    /**
     * Sets the viewport to 2D mode.
     */
    public void setView2D() {

    }

    /**
     * Sets the viewport to 3D mode.
     */
    public void setView3D() {

    }

    /**
     * Opens the user documentation.
     */
    public void openUserDocumentation() {

    }

    /**
     * Opens the technical documentation.
     */
    public void openTechnicalDocumentation() {

    }

    /**
     * Opens the "About" view of the application.
     */
    public void openAboutView() {
        FXMLLoader fxmlLoader = new FXMLLoader(ViatrixApplication.class.getResource("about-view.fxml"));
        try {
            Scene aboutScene = new Scene(fxmlLoader.load(), 450, 600, true);
            Stage stage = new Stage();
            stage.setTitle("About Viatrix");
            stage.setScene(aboutScene);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}