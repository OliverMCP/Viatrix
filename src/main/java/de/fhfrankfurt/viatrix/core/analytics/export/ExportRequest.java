package de.fhfrankfurt.viatrix.core.analytics.export;

import java.util.List;

public class ExportRequest {
    public enum ExportType { CSV, PDF }
    public enum EntityType { VEHICLES, LANES, TRAFFIC_LIGHTS }

    private ExportType exportType;
    private List<EntityType> entities;
    private String filePath; // z. B. "C:/Users/Name/Documents/export.pdf"

    public ExportRequest() { }

    public ExportRequest(ExportType exportType, List<EntityType> entities, String filePath) {
        this.exportType = exportType;
        this.entities = entities;
        this.filePath = filePath;
    }

    public ExportType getExportType() {
        return exportType;
    }

    public void setExportType(ExportType exportType) {
        this.exportType = exportType;
    }

    public List<EntityType> getEntities() {
        return entities;
    }

    public void setEntities(List<EntityType> entities) {
        this.entities = entities;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
