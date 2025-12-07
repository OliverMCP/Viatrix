
module de.fhfrankfurt.viatrix {
    requires javafx.controls;
    requires javafx.fxml;
    requires TraaS;
    requires java.desktop;
    requires java.logging;

    requires itextpdf; // <-- add this
    requires org.apache.commons.csv;
    requires java.logging;

    opens de.fhfrankfurt.viatrix to javafx.fxml;
    exports de.fhfrankfurt.viatrix;
    exports de.fhfrankfurt.viatrix.gui.controller;
    exports de.fhfrankfurt.viatrix.core.analytics.export;
    opens de.fhfrankfurt.viatrix.gui.controller to javafx.fxml;
}