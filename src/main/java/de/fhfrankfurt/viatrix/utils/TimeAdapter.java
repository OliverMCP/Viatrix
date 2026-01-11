package de.fhfrankfurt.viatrix.utils;

/**
 * Utility class for the Viatrix-application containing static util-methods.
 */
public class TimeAdapter {

    /**
     * This method converts a time measured in seconds and formats it into a String with the format "HH:MM:SS"
     *
     * @param seconds the number of seconds to be converted.
     * @return the given time as a formatted String (HH:MM:SS)
     */
    public static String secondsToString(double seconds) {
        // Calculate hours + remainder
        int hours = (int) (seconds / 3600);
        seconds = seconds - hours * 3600;

        // Calculate minutes + remainder
        int minutes = (int) (seconds / 60);
        seconds = seconds - minutes * 60;

        // Parse to String and format
        String h = String.format("%02d", hours);
        String m = String.format("%02d", minutes);
        String s = String.format("%04.1f", seconds);

        return h + ":" + m + ":" + s;
    }
}
