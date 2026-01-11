package de.fhfrankfurt.viatrix.utils;

import javafx.scene.control.Alert;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Collection;

/**
 * Utility class for handling file selection dialogs related to SUMO files.
 */
public class DialogUtils {

    private DialogUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Opens a file chooser dialog to select a SUMO configuration file.
     *
     * @return The selected SUMO configuration file, or null if no file was selected.
     */
    public static File openSumoConfigFile() {
        return openFile("Open SUMO Configuration File", "SUMO Config File", "*.sumocfg");
    }

    /**
     * Opens a file chooser dialog to select a SUMO network file.
     *
     * @return The selected SUMO network file, or null if no file was selected.
     */
    public static File openNetworkFile() {
        return openFile("Open SUMO Network File", "SUMO Network File", "*.net.xml");
    }

    /**
     * Opens a file chooser dialog to select a SUMO route file.
     *
     * @return The selected SUMO route file, or null if no file was selected.
     */
    public static File openRouteFile() {
        return openFile("Open SUMO Route File", "SUMO Route File", "*.rou.xml");
    }

    /**
     * Opens a file chooser dialog with the specified title and file extension filter.
     *
     * @param title                The title of the file chooser dialog.
     * @param extensionDescription The description of the file extension filter.
     * @param extensionPattern     The file extension pattern (e.g., "*.sumocfg").
     * @return The selected file, or null if no file was selected.
     */
    public static File openFile(String title, String extensionDescription, String extensionPattern) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(extensionDescription, extensionPattern));
        return fileChooser.showOpenDialog(null);
    }

    public static void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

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
