package de.fhfrankfurt.viatrix.gui.view.map;

import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.List;

public class TLView extends Group {
    private final TrafficLightDTO trafficLightDTO;
    private String currentPhase = "";
    private final List<Circle> circles = new ArrayList<>();

    public TLView(TrafficLightDTO dto) {
        this.trafficLightDTO = dto;

        // 2 einfache Kreise
        Circle c1 = new Circle(100, 100, 6, Color.GRAY);
        c1.setStroke(Color.BLACK);

        Circle c2 = new Circle(120, 100, 6, Color.GRAY);
        c2.setStroke(Color.BLACK);

        circles.add(c1);
        circles.add(c2);

        this.getChildren().addAll(c1, c2);
    }

    public void update() {
        String phase = trafficLightDTO.getCurrentPhase();

        if (!phase.equals(currentPhase)) {
            Color color = getColor(phase);

            for (Circle c : circles) {
                c.setFill(color);
            }

            currentPhase = phase;
        }
    }

    private Color getColor(String phase) {
        if (phase.contains("G")) return Color.GREEN;
        if (phase.contains("Y")) return Color.YELLOW;
        if (phase.contains("R")) return Color.RED;
        return Color.GRAY;
    }
}