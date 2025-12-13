package de.fhfrankfurt.viatrix.gui.view;


import de.fhfrankfurt.viatrix.core.models.TrafficLightDTO;
import javafx.scene.image.ImageView;

public class TLView extends ImageView {
    private final TrafficLightDTO tl;

    public TLView(TrafficLightDTO tl) {
        super();
        this.tl = tl;
        setX(tl.getJunction().getPosition().x - 5);
        setY(tl.getJunction().getPosition().y - 5);
        setFitWidth(10);
        setFitHeight(10);
    }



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
