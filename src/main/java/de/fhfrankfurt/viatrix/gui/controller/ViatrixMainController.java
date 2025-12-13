package de.fhfrankfurt.viatrix.gui.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;

import de.fhfrankfurt.viatrix.core.analytics.service.AnalyticsResult;
import de.fhfrankfurt.viatrix.core.simulation.SimulationManager;
import de.fhfrankfurt.viatrix.core.models.vehicle.VehicleDTO;
import de.fhfrankfurt.viatrix.core.analytics.export.CSVExporter;
import de.fhfrankfurt.viatrix.core.analytics.export.PDFExporter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class ViatrixMainController {
    private static final Logger logger = Logger.getLogger(ViatrixMainController.class.getName());

    @FXML
    private BorderPane mainBorderPane;

    public BorderPane getMainBorderPane() {
        return mainBorderPane;
    }

    @FXML
    public void initialize() throws IOException {
        // Initialization code here
    }


}
