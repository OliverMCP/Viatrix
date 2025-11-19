package de.fhfrankfurt.viatrix.core.api;

import de.fhfrankfurt.viatrix.core.models.LaneRecord;
import de.fhfrankfurt.viatrix.utils.FileController;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TraasWrapperIntegrationTest {

    @Test
    void testRealSumoConnection() throws Exception {

        // Get the sumocfg-file
        String configFile = System.getProperty("user.home")
                + File.separator + "Desktop" + File.separator + "Test.sumocfg";

        TraasWrapper wrapper = new TraasWrapper();

        // Connect to SUMO
        wrapper.loadSimulation(configFile, "8813");

        // Do a time step
        wrapper.doTimeStep();

        // Get vehicle ids
        List<String> vehicleIds = wrapper.getVehicleIds();
        List<LaneRecord> lanes = wrapper.getLaneList();
        assertNotNull(vehicleIds);
        assertNotNull(lanes);
        /*
        for (int i = 0; i < lanes.size(); i++) {
            System.out.println(i + ": " + lanes.get(i).getId());
        }

        for (int i = 0; i < vehicleIds.size(); i++) {
            System.out.println(i + ": " + vehicleIds.get(i));
        }

         */

        // Close the simulation
        wrapper.closeCurrentSimulation();
    }

}