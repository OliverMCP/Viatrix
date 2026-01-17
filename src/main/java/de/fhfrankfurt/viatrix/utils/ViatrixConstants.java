package de.fhfrankfurt.viatrix.utils;

import java.net.URL;

/**
 * Static constant definitions for the Viatrix application.
 * This enum manages central file paths and external resource identifiers
 * used for documentation and system configuration.
 *
 * @author Oliver
 * @version 1.0
 */
public enum ViatrixConstants {

    /** Local path to the Java HTML documentation. */
    PATH_JAVA_DOC("/de/fhfrankfurt/viatrix/docs/java_doc.pdf"),

    /** Local path to the Technical Documentation */
    PATH_TECH_DOC("/de/fhfrankfurt/viatrix/docs/technical_doc.pdf"),

    /** Placeholder path for the user-specific documentation. */
    PATH_USER_DOC("/de/fhfrankfurt/viatrix/docs/user_doc.pdf"),

    /** Remote URL to the Git Repository.  */
    URL_GIT_REPO("https://github.com/adndiaye/JavaProjektaTeam-WS25"),

    URL_SUMO_WEBSITE("https://sumo.dlr.de");

    private final String value;

    /**
     * Internal constructor for the enum constants.
     * * @param value The string representation of the path or URL.
     */
    ViatrixConstants(String value) {
        this.value = value;
    }

    /**
     * Returns the string value associated with the constant.
     *
     * @return The path or URL as a {@code String}.
     */
    public String getValue() {
        return this.value;
    }

    /**
     * Get the safe path regardless of the operating system.
     * @return the safe path;
     */
    public String getSystemPath() {
        return value.replace("/", java.io.File.separator);
    }

    /**
     * Returns the value of the constant.
     * Allows easy usage in string concatenations.
     * * @return The string value of the path.
     */
    @Override
    public String toString() {
        return this.value;
    }

    /**
     * Returns the URL of the resource.
     */
    public URL getURL() {
        return ViatrixConstants.class.getResource(this.value);
    }
}