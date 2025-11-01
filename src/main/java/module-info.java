
module de.fhfrankfurt.viatrix {
    requires javafx.controls;
    requires javafx.fxml;


    opens de.fhfrankfurt.viatrix to javafx.fxml;
    exports de.fhfrankfurt.viatrix;
    exports de.fhfrankfurt.viatrix.gui.controller;
    opens de.fhfrankfurt.viatrix.gui.controller to javafx.fxml;
}