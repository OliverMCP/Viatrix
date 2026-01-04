package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.objects.SumoTLSPhase;
import de.tudresden.sumo.objects.SumoTLSProgram;
import de.tudresden.sumo.objects.SumoPosition2D;
import java.util.ArrayList;
import java.util.List;

import java.util.ArrayList;
import java.util.List;

/**
 * This class represents a traffic light, which is associated with a specific junction
 * and a traffic light program.
 *
 * <p>Attributes:</p>
 * <ul>
 *   <li>junction: The junction where the traffic light is located.</li>
 *   <li>program: The traffic light program controlling the light's behavior.</li>
 * </ul>
 *
 * <p>Methods:</p>
 * <ul>
 *   <li>{@link #getProgram()}: Retrieves the traffic light program.</li>
 *   <li>{@link #setProgram(SumoTLSProgram)}: Updates the traffic light program.</li>
 *   <li>{@link #getJunction()}: Retrieves the junction associated with the traffic light.</li>
 *   <li>{@link #setJunction(JunctionDTO)}: Updates the junction associated with the traffic light.</li>
 * </ul>
 *
 * @author Oliver Priewe
 */
public class TrafficLightDTO {

    /** The junction where the traffic light is located. */
    private JunctionDTO junction;

    /** The traffic light program controlling the light's behavior. */
    private SumoTLSProgram program;

    /**
     * Constructs a new TrafficLight with the specified junction and program.
     *
     * @param junction The junction where the traffic light is located.
     * @param program The traffic light program controlling the light's behavior.
     */
    public TrafficLightDTO(JunctionDTO junction, SumoTLSProgram program) {
        this.junction = junction;
        this.program = program;
    }

    /**
     * Retrieves the traffic light program.
     *
     * @return The traffic light program as a SumoTLSProgram object.
     */
    public SumoTLSProgram getProgram() {
        return program;
    }

    /**
     * Updates the traffic light program.
     *
     * @param program The new traffic light program.
     */
    public void setProgram(SumoTLSProgram program) {
        this.program = program;
    }

    /**
     * Updates the traffic light program.
     *
     * @param program The new traffic light program.
     */
    public void setController(SumoTLSProgram program) {
        this.program = program;
    }

    /**
     * Retrieves the junction associated with the traffic light.
     *
     * @return The junction as a JunctionRecord object.
     */
    public JunctionDTO getJunction() {
        return junction;
    }

    /**
     * Updates the junction associated with the traffic light.
     *
     * @param junction The new junction for the traffic light.
     */
    public void setJunction(JunctionDTO junction) {
        this.junction = junction;
    }

    public String getCurrentPhase() {
        int phaseIndex = program.currentPhaseIndex;
        return program.phases.get(phaseIndex).phasedef;
    }

    public List<SumoPosition2D> getControlledLanesPositions() {
        List<SumoPosition2D> positions = new ArrayList<>();
        positions.add(new SumoPosition2D(100, 100));
        positions.add(new SumoPosition2D(120, 100));
        return positions;
    }

    public List<String> getAllPhases() {
        List<String> phases = new ArrayList<>();
        for (SumoTLSPhase phase : program.phases) {
            phases.add(phase.phasedef);
        }

        return phases;
    }
}