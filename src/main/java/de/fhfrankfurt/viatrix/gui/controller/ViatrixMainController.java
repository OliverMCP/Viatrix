package de.fhfrankfurt.viatrix.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

/**
 * Controller class for the main Viatrix application window.
 * This class manages the main layout and interactions within the primary window of the Viatrix application.
 * It also implements the ActionEvents of the MenuBar at the top of the window
 */
public class ViatrixMainController {
    @FXML
    private BorderPane mainBorderPane;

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
     *
     * @throws IOException if an I/O error occurs during initialization
     */
    @FXML
    public void initialize() throws IOException {
        // Initialization code here
    }
}
