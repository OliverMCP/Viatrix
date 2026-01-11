package de.fhfrankfurt.viatrix.utils;

import de.tudresden.sumo.objects.SumoColor;
import javafx.scene.paint.Color;

/**
 * Utility-class to convert SumoColor into a JavaFX color.
 */
public class ColorAdapter {

    /**
     * Converts a SumoColor into a JavaFX Color.
     * @param sumoColor the SumoColor to be converted.
     * @return the converted JavaFX-color.
     */
    public static Color convertFromSumoColor(SumoColor sumoColor) {
        int r = Math.abs(sumoColor.r) * 255;
        int g = Math.abs(sumoColor.g) * 255;
        int b = Math.abs(sumoColor.b) * 255;
        return Color.rgb(r,g,b);
    }
}
