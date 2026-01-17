package de.fhfrankfurt.viatrix.gui.controller;

import de.fhfrankfurt.viatrix.utils.ViatrixConstants;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextArea;

import java.awt.*;
import java.net.URI;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for the About View of the Viatrix application.
 *
 * <p>This view provides general information about the project:</p>
 * <ul>
 *   <li>A description of the application</li>
 *   <li>Authors of the project</li>
 *   <li>Used libraries and frameworks</li>
 *   <li>External links (GitHub repository and SUMO website)</li>
 * </ul>
 *
 * <p>All text fields are read-only and serve informational purposes only.</p>
 */
public class AboutController {
    Logger logger = Logger.getLogger(this.getClass().getName());

    @FXML
    private TextArea aVTFDescription;

    @FXML
    private TextArea aVTFAuthors;

    @FXML
    private TextArea aVTFLibraries;

    @FXML
    private Hyperlink githubLink;

    @FXML
    private Hyperlink sumoLink;

    /**
     * Initializes the About View.
     *
     * <p>Sets content static and text are not editable by the user.</p>
     */
    @FXML
    private void initialize(){
        aVTFDescription.setText("Viatrix is a graphical simulation and analysis application for traffic flows based on SUMO.\n" +
                "The application allows loading SUMO simulations, analyzing vehicle, lane, and traffic light data, and interactively editing traffic light programs in real time.");

        aVTFAuthors.setText("Oliver Martin Cavalcanti Priewe\n" +
                        "Farah Bougine\n" +
                        "Sarah Kuhweide\n" +
                        "Adama Ndiaye\n" +
                        "Awa Ndiaye\n");

        aVTFLibraries.setText("- JavaFX\n" +
                "- SUMO / TraAS (TraCI)\n" +
                "- AtlantaFX\n" +
                "- iTextPDF\n");

        aVTFDescription.setEditable(false);
        aVTFAuthors.setEditable(false);
        aVTFLibraries.setEditable(false);
    }

    @FXML
    private void openGitHub() {
        openLink(ViatrixConstants.URL_GIT_REPO.getValue());
    }

    @FXML
    private void openSumo() {
        openLink(ViatrixConstants.URL_SUMO_WEBSITE.getValue());
    }

    /**
     * Opens a given URL in the system's default web browser.
     *
     * @param url the URL to open
     */
    private void openLink(String url) {
        logger.info("Opening Link: " + url);
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error Cannot open the Link.", e);
        }

    }
}
