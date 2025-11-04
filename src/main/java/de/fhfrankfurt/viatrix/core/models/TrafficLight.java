package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.cmd.Junction;
import de.tudresden.sumo.cmd.Trafficlight;
import de.tudresden.sumo.objects.SumoPosition2D;
import de.tudresden.sumo.objects.SumoTLSProgram;

public class TrafficLight {

    // Stores position and id
    private JunctionRecord junction;
    // Stores the program
    private SumoTLSProgram program;

    public TrafficLight(JunctionRecord junction, SumoTLSProgram program) {
        this.junction = junction;
        this.program = program;

    }

    public SumoTLSProgram getProgram() {
        return program;
    }

    public void setProgram(SumoTLSProgram program) {
        this.program = program;
    }

    public JunctionRecord getJunction() {
        return junction;
    }

    public void setJunction(JunctionRecord junction) {
        this.junction = junction;
    }
}
