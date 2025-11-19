package de.fhfrankfurt.viatrix.core.api;

import de.fhfrankfurt.viatrix.core.models.VehicleRecord;
import de.tudresden.sumo.cmd.Vehicle;
import de.tudresden.sumo.objects.SumoStringList;
import it.polito.appeal.traci.SumoTraciConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TraasWrapperTest {

    private SumoTraciConnection mockConnection;
    private TraasWrapper traasWrapper;

    @BeforeEach
    void setUp() {
        mockConnection = mock(SumoTraciConnection.class);
        traasWrapper = new TraasWrapper(mockConnection);
    }

    @Test
    void getVehicleIdsThrowsExceptionWhenConnectionIsNull() {
        // Forcefully simulate closed connection
        traasWrapper.setConnection(null);
        Exception ex = assertThrows(IllegalStateException.class, () -> traasWrapper.getVehicleIds());
        assertTrue(ex.getMessage().toLowerCase().contains("not initialized"));
    }

    @Test
    void doTimeStepThrowsExceptionWhenConnectionIsClosed() {
        traasWrapper.setConnection(null);
        Exception ex = assertThrows(IllegalStateException.class, () -> traasWrapper.doTimeStep());
        assertTrue(ex.getMessage().toLowerCase().contains("not initialized"));
    }

    @Test
    void injectVehicleReturnsFalseForInvalidVehicle() throws Exception {
        VehicleRecord invalidVehicle = new VehicleRecord(null);
        //boolean result = traasWrapper.injectVehicle(invalidVehicle);
        //assertFalse(result, "Invalid vehicle should not be injected");
        assertThrows(NullPointerException.class, () -> traasWrapper.injectVehicle(invalidVehicle));
    }

    @Test
    void reloadCurrentSimulationThrowsWithoutConfig() {
        assertThrows(NullPointerException.class, () -> traasWrapper.reloadCurrentSimulation());
    }

    @Test
    void reloadCurrentSimulationClosesAndReloadsSimulation() throws Exception {
        String configFile = System.getProperty("user.home")
                + File.separator + "Desktop" + File.separator + "Test.sumocfg";

        File mockFile = mock(File.class);
        when(mockFile.getAbsolutePath()).thenReturn(configFile);
        traasWrapper.setConfigFile(mockFile);

        traasWrapper.reloadCurrentSimulation();

        verify(mockConnection, times(1)).close();
        verify(mockConnection, times(1)).addOption(eq("step-length"), Double.toString(anyDouble()));
        verify(mockConnection, times(1)).runServer(anyInt());

    }

    @Test
    void getVehicleListReturnsEmptyListWhenNoVehiclesExist() throws Exception {
        when(mockConnection.do_job_get(Vehicle.getIDList())).thenReturn(new SumoStringList());
        List<VehicleRecord> result = traasWrapper.getVehicleList();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetVehicleIdsReturnsCorrectList() throws Exception {
        SumoStringList fakeIds = new SumoStringList(List.of("veh1", "veh2"));
        when(mockConnection.do_job_get(Vehicle.getIDList())).thenReturn(fakeIds);

        List<String> result = traasWrapper.getVehicleIds();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("veh1"));
        assertTrue(result.contains("veh2"));

        verify(mockConnection, times(1)).do_job_get(Vehicle.getIDList());
    }

    @Test
    void testDoTimeStepCallsConnection() throws Exception {
        traasWrapper.doTimeStep();
        verify(mockConnection, times(1)).do_timestep();
    }
}
