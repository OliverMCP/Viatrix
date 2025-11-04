package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.objects.SumoPosition2D;

public class JunctionRecord {
    private String id;
    private SumoPosition2D position;

    public JunctionRecord(String id, SumoPosition2D position) {
        this.id = id;
        this.position = position;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SumoPosition2D getPosition() {
        return position;
    }

    public void setPosition(SumoPosition2D position) {
        this.position = position;
    }

}
