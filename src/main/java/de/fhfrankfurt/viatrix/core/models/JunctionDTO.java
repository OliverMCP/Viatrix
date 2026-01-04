package de.fhfrankfurt.viatrix.core.models;

        import de.tudresden.sumo.objects.SumoGeometry;
        import de.tudresden.sumo.objects.SumoPosition2D;

        /**
         * This class represents a junction record, which contains information about a specific junction.
         * It includes an identifier and the position of the junction.
         *
         * <p>Attributes:</p>
         * <ul>
         *   <li>id: A unique identifier for the junction.</li>
         *   <li>position: The position of the junction, represented as a SumoPosition2D object.</li>
         * </ul>
         *
         * <p>Methods:</p>
         * <ul>
         *   <li>{@link #getId()}: Retrieves the junction's identifier.</li>
         *   <li>{@link #setId(String)}: Updates the junction's identifier.</li>
         *   <li>{@link #getPosition()}: Retrieves the position of the junction.</li>
         *   <li>{@link #setPosition(SumoPosition2D)}: Updates the position of the junction.</li>
         * </ul>
         *
         * @author Oliver Priewe
         */
        public class JunctionDTO {
            /** The unique identifier for the junction. */
            private String id;

            /** The position of the junction. */
            private SumoPosition2D position;

            /** The shape of the junction**/
            private SumoGeometry shape;

            /**
             * Constructs a new JunctionRecord with the specified identifier and position.
             *
             * @param id       The unique identifier for the junction.
             * @param position The position of the junction.
             * @param shape    The shape of the junction
             */
            public JunctionDTO(String id, SumoPosition2D position, SumoGeometry shape) {
                this.id = id;
                this.position = position;
                this.shape = shape;
            }

            /**
             * Retrieves the unique identifier of the junction.
             *
             * @return The junction's identifier.
             */
            public String getId() {
                return id;
            }

            /**
             * Updates the unique identifier of the junction.
             *
             * @param id The new identifier for the junction.
             */
            public void setId(String id) {
                this.id = id;
            }

            /**
             * Retrieves the position of the junction.
             *
             * @return The position of the junction as a SumoPosition2D object.
             */
            public SumoPosition2D getPosition() {
                return position;
            }

            /**
             * Updates the position of the junction.
             *
             * @param position The new position for the junction.
             */
            public void setPosition(SumoPosition2D position) {
                this.position = position;
            }

            /**
             * Get the shape of the junction as an array of type double.
             * The double stores x and y coordinates repeatedly and can be
             * used to render a Polygon in JavaFX.
             * @return the shape of the junction as double-array storing x and y coordinates.
             */
            public double[] getShape() {
                int size = shape.coords.size();
                double[] result = new double[size * 2]; // // For each cord we need to store x and y
                for (int i = 0; i < size; i++) {
                    SumoPosition2D pos = shape.coords.get(i);
                    result[i*2] = pos.x;
                    result[i*2+1] = pos.y;
                }
                return result;
            }
        }