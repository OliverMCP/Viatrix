package de.fhfrankfurt.viatrix.core.models;

import de.tudresden.sumo.objects.SumoPosition2D;
import de.tudresden.sumo.objects.SumoTLSPhase;
import de.tudresden.sumo.objects.SumoTLSProgram;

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
 *   <li>{@link #getJunction()}: Retrieves the junction associated with the traffic light.</li>
 * </ul>
 *
 * @author Oliver Priewe
 */
public class TrafficLightDTO {

    /**
     * The junction where the traffic light is located.
     */
    private final JunctionDTO junction;

    /**
     * The traffic light program controlling the light's behavior.
     */
    private SumoTLSProgram program;

    /**
     * The positions of all lanes that are controlled by the traffic light.
     */
    private final List<SumoPosition2D> positions;


    /**
     * Constructs a new TrafficLight with the specified junction and program.
     *
     * @param junction The junction where the traffic light is located.
     * @param program  The traffic light program controlling the light's behavior.
     * @param positions The positions of the controlled lanes.
     */
    public TrafficLightDTO(JunctionDTO junction, SumoTLSProgram program, List<SumoPosition2D> positions) {
        this.junction = junction;
        this.program = program;
        this.positions = positions;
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
     * Retrieves the junction associated with the traffic light.
     *
     * @return The junction as a JunctionRecord object.
     */
    public JunctionDTO getJunction() {
        return junction;
    }

    /**
     * Retrieves the current Phase of the SumoTLSProgram.
     *
     * @return a String representing the phase of the traffic light.
     */
    public String getCurrentPhase() {
        if (program == null || program.phases.isEmpty()) {
            return "0"; // safe default
        }

        if (program.currentPhaseIndex >= program.phases.size()) {
            return "0";
        }
        int currentPhaseIndex = program.currentPhaseIndex;
        return program.phases.get(currentPhaseIndex).phasedef;
    }

    /**
     * Retrieves the position of the controlled traffic light lanes.
     * This method is called by {@link de.fhfrankfurt.viatrix.gui.view.map.TLView} to display
     * the signal-colors as circle for each controlled lane.
     *
     * @return a List of coordinates.
     */
    public List<SumoPosition2D> getControlledLanesPositions() {
        return positions;
    }

    /**
     * Retrieves the phases of the current program by the traffic light.
     *
     * @return a List of Strings with all phases.
     */
    public List<String> getAllPhases() {
        List<String> phases = new ArrayList<>();
        for (SumoTLSPhase phase : program.phases) {
            phases.add(phase.phasedef);
        }
        return phases;
    }

    public String toString() {
        return this.getJunction().getId();
    }
}
