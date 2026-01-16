/**
 * Module definition for the Viatrix application.
 */
module de.fhfrankfurt.viatrix {
    requires javafx.controls;
    requires javafx.fxml;
    requires TraaS;
    requires java.desktop;
    requires java.logging;
    requires javafx.swing;

    requires itextpdf;
    requires atlantafx.base;
    requires java.sql;

    opens de.fhfrankfurt.viatrix to javafx.fxml;
    exports de.fhfrankfurt.viatrix;
    exports de.fhfrankfurt.viatrix.core.analytics.export;
    exports de.fhfrankfurt.viatrix.core.analytics.service;
    exports de.fhfrankfurt.viatrix.core.api;
    exports de.fhfrankfurt.viatrix.core.api.exception;
    exports de.fhfrankfurt.viatrix.core.models;
    exports de.fhfrankfurt.viatrix.core.models.vehicle;
    exports de.fhfrankfurt.viatrix.core.simulation;
    exports de.fhfrankfurt.viatrix.gui.controller;
    exports de.fhfrankfurt.viatrix.gui.view.map;
    exports de.fhfrankfurt.viatrix.gui.view.filter;
    exports de.fhfrankfurt.viatrix.filter.model;
    exports de.fhfrankfurt.viatrix.filter.strategy;
    exports de.fhfrankfurt.viatrix.filter.factory;
    exports de.fhfrankfurt.viatrix.utils;
    opens de.fhfrankfurt.viatrix.gui.controller to javafx.fxml;


}