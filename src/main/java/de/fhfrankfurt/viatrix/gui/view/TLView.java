package de.fhfrankfurt.viatrix.gui.view;


import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import javafx.scene.image.ImageView;

/**
 * This class represents the visual representation of a traffic light in the GUI.
 * It extends ImageView to display the traffic light image based on its current phase.
 *
 * <p>Attributes:</p>
 * <ul>
 *   <li>tl: The TrafficLightDTO representing the traffic light to be visualized.</li>
 * </ul>
 *
 * <p>Methods:</p>
 * <ul>
 *   <li>{@link #update()}: Updates the traffic light view based on the current phase of the traffic light.</li>
 * </ul>
 */
public class TLView extends ImageView {
    private final TrafficLightDTO tl;

    /**
     * Constructs a new Traffic Light View at the position of the associated junction.
     *
     * @param tl The TrafficLightDTO representing the traffic light to be visualized.
     */
    public TLView(TrafficLightDTO tl) {
        super();
        this.tl = tl;
        setX(tl.getJunction().getPosition().x - 5);
        setY(tl.getJunction().getPosition().y - 5);
        setFitWidth(10);
        setFitHeight(10);
    }


    /**
     * Updates the traffic light view based on the current phase of the traffic light.
     */
    public void update() {

        // Get the current phase of the traffic light
        //String phase = tl.getPhase().toUpperCase();

        /* Update the traffic light image based on its current phase
           G = Green, Y = Yellow, R = Red */
        /*
        switch (phase) {
            case "G":
                setImage(ResourcesLoader.getInstance().getImage("traffic_light_green"));
                break;
            case "Y":
                setImage(ResourcesLoader.getInstance().getImage("traffic_light_yellow"));
                break;
            case "R":
                setImage(ResourcesLoader.getInstance().getImage("traffic_light_red"));
                break;
            default:
                setImage(ResourcesLoader.getInstance().getImage("traffic_light_red"));
                break;
        }

         */
    }





}
