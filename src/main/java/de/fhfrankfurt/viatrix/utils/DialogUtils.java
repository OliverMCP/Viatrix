package de.fhfrankfurt.viatrix.utils;

import javafx.scene.control.Alert;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Utility class for handling file selection dialogs and user alerts.
 * Specifically, configured for SUMO-related file extensions.
 */
public class DialogUtils {

    private DialogUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Opens a file chooser dialog to select a SUMO configuration file (.sumocfg).
     * @return The selected file, or null if canceled.
     */
    public static File openSumoConfigFile() {
        return openFile("Open SUMO Configuration File", "SUMO Config File", "*.sumocfg");
    }

    /**
     * Opens a file chooser dialog to select a SUMO network file (.net.xml).
     * @return The selected file, or null if canceled.
     */
    public static File openNetworkFile() {
        return openFile("Open SUMO Network File", "SUMO Network File", "*.net.xml");
    }

    /**
     * Opens a file chooser dialog to select a SUMO route file (.rou.xml).
     * @return The selected file, or null if canceled.
     */
    public static File openRouteFile() {
        return openFile("Open SUMO Route File", "SUMO Route File", "*.rou.xml");
    }

    /**
     * General utility to open a file selection dialog.
     * @param title The dialog title.
     * @param extensionDescription Description of the file type.
     * @param extensionPattern The glob pattern (e.g., "*.xml").
     * @return The selected File object.
     */
    public static File openFile(String title, String extensionDescription, String extensionPattern) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(extensionDescription, extensionPattern));
        return fileChooser.showOpenDialog(null);
    }

    /**
     * Displays a JavaFX Alert dialog to the user.
     * @param type The type of alert (Error, Info, etc.).
     * @param title The window title.
     * @param header The header text.
     * @param content The main message body.
     */
    public static void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Opens a save dialog to define a path for exporting files.
     * @param title Dialog title.
     * @param extensionDescription File type description.
     * @param extensionPattern Extension pattern.
     * @param defaultFileName Pre-filled filename.
     * @return The absolute path of the file to be saved, or null.
     */
    public static String saveFile(String title, String extensionDescription, String extensionPattern, String defaultFileName) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(extensionDescription, extensionPattern));
        fileChooser.setInitialFileName(defaultFileName);
        File file = fileChooser.showSaveDialog(null);
        return file != null ? file.getAbsolutePath() : null;
    }
}