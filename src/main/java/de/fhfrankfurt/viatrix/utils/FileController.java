package de.fhfrankfurt.viatrix.utils;

import javafx.stage.FileChooser;
import java.io.File;

public class FileController {

    public static File openSumoConfigFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open SUMO Config File");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SUMO Configuration File", "*.sumocfg"));
        return fileChooser.showOpenDialog(null);
    }

    public static File openNetworkFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open SUMO Network File");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SUMO Network File", "*.net.xml"));
        return fileChooser.showOpenDialog(null);
    }

    public static File openRouteFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open SUMO Route File");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("*.rou.xml"));
        return fileChooser.showOpenDialog(null);
    }
}
