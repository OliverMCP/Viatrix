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
import de.fhfrankfurt.viatrix.utils.ViatrixConstants;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
                logger.fine("AnalyticsController loaded successfully!");
            } else {
                logger.severe("AnalyticsController is NULL!");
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
        logger.info("Exporting PDF...");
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
        logger.info("Exporting CSV...");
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
     * Toggles the play/pause state of the simulation.
     */
    public void playPauseSimulation() {
        logger.info("Playing/Pausing Simulation...");
        manager.switchPause();
    }

    /**
     * Triggers a single time step in the simulation.
     */
    public void doTimeStep() {
        logger.info("Doing a single simulation step...");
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
        logger.info("Showing Control Views...");
        if (guiViewAccordion.getPanes().contains(injectVehiclePane)) return;
        guiViewAccordion.getPanes().addAll(0, List.of(injectVehiclePane, editVehiclePane, editTrafficLightPane));
    }

    /**
     * Removes the simulation control panes from the side accordion.
     */
    private void hideControlViews() {
        logger.info("Hiding Control Views...");
        guiViewAccordion.getPanes().removeAll(injectVehiclePane, editVehiclePane, editTrafficLightPane);
    }

    /**
     * Adds the analytics and filter panes to the side accordion.
     */
    private void showAnalyticsView() {
        logger.info("Showing Analytics and Filter Views...");
        if (guiViewAccordion.getPanes().contains(analyticsPane)) return;
        guiViewAccordion.getPanes().addAll(analyticsPane, filterPane);
    }

    /**
     * Removes the analytics and filter panes from the side accordion.
     */
    private void hideAnalyticsView() {
        logger.info("Hiding Analytics and Filter Views...");
        guiViewAccordion.getPanes().removeAll(analyticsPane, filterPane);
    }

    /**
     * Sets the application theme to the system default.
     */
    public void setThemeDefault() {
        logger.info("Setting Theme to Default...");
        Application.setUserAgentStylesheet(null);
    }

    /**
     * Sets the application theme to Primer Light.
     */
    public void setThemePrimerLight() {
        logger.info("Setting Theme to Primer Light...");
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Primer Dark.
     */
    public void setThemePrimerDark() {
        logger.info("Setting Theme to Primer Dark...");
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Cupertino Light.
     */
    public void setThemeCupertinoLight() {
        logger.info("Setting Theme to Cupertino Light...");
        Application.setUserAgentStylesheet(new CupertinoLight().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Cupertino Dark.
     */
    public void setThemeCupertinoDark() {
        logger.info("Setting Theme to Cupertino Dark...");
        Application.setUserAgentStylesheet(new CupertinoDark().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Nord Light.
     */
    public void setThemeNordLight() {
        logger.info("Setting Theme to Nord Light...");
        Application.setUserAgentStylesheet(new NordLight().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Nord Dark.
     */
    public void setThemeNordDark() {
        logger.info("Setting Theme to Nord Dark...");
        Application.setUserAgentStylesheet(new NordDark().getUserAgentStylesheet());
    }

    /**
     * Sets the application theme to Dracula.
     */
    public void setThemeDracula() {
        logger.info("Setting Theme to Dracula...");
        Application.setUserAgentStylesheet(new Dracula().getUserAgentStylesheet());
    }

    /**
     * Sets the viewport to 2D mode.
     */
    public void setView2D() {
        logger.info("Set View 2D clicked.");
    }

    /**
     * Sets the viewport to 3D mode.
     */
    public void setView3D() {
        logger.info("Set View 3D clicked, but not implemented yet.");
    }

    /**
     * Opens the user documentation.
     */
    public void openUserDocumentation() {
        logger.info("Opening user documentation...");
        openFile(ViatrixConstants.PATH_USER_DOC);
    }

    /**
     * Opens the technical documentation.
     */
    public void openTechnicalDocumentation() {
        logger.info("Opening technical documentation...");
        openFile(ViatrixConstants.PATH_TECH_DOC);
    }

    public void openJavaDocumentation() {
        logger.info("Opening Java documentation...");
        openFile(ViatrixConstants.PATH_JAVA_DOC);
    }

    /**
     * Opens the "About" view of the application.
     */
    public void openAboutView() {
        logger.info("Opening About View...");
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

    /**
     * Opens a file from URL saved in {@link ViatrixConstants}.
     * @param constant the Enum-value storing the path/URL.
     */
    private void openFile(ViatrixConstants constant) {
        try {
            // Get URL from the enum
            URL resUrl = constant.getURL();
            if (resUrl == null) {
                throw new IllegalArgumentException("Resource not found: " + constant.getValue());
            }

            // Create a temporary file (will be deleted after the application exits)
            String fileName = constant.getValue().substring(constant.getValue().lastIndexOf("/") + 1);
            Path tempFile = Files.createTempFile("viatrix_doc_", "_" + fileName);
            tempFile.toFile().deleteOnExit();

            // Copy the file from the JAR into the temporary file
            try (InputStream in = resUrl.openStream()) {
                Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // Open file on disk space
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(tempFile.toFile());
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error: Could not open the local file. \n" +
                    "Make sure the constant is valid and the file exists in the repo.", e);
        }
    }

}