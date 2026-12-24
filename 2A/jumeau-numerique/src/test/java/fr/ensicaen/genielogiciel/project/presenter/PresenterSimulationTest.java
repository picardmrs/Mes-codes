package fr.ensicaen.genielogiciel.project.presenter;

import fr.ensicaen.genielogiciel.project.model.*;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class PresenterSimulationTest {
    private final List<String> calls = new ArrayList<>();
    private double elapsed;
    private boolean robotPaused = true;
    private final IView view = (IView) Proxy.newProxyInstance(IView.class.getClassLoader(), new Class[]{IView.class}, (object, method, args) -> {
        if (method.getName().equals("displayElapsedTime")) elapsed = (double) args[0];
        return null;
    });

    private IMachine machine() {
        return (IMachine) Proxy.newProxyInstance(IMachine.class.getClassLoader(), new Class[]{IMachine.class}, (object, method, args) -> switch (method.getName()) {
            case "getState" -> MachineState.IDLE;
            case "isWorking", "isFailing" -> false;
            case "needsRobot", "isEmpty" -> true;
            case "getFinishedPiles" -> 0;
            default -> null;
        });
    }

    private Presenter presenter() {
        Presenter presenter = new Presenter(view, Map.of());
        presenter.setCatalog(Map.of("M1", this::machine));
        presenter.setRobot(new Presenter.RobotOrders() {
            public void resume() { robotPaused = false; }
            public void pause() { robotPaused = true; }
            public void serve(String id, IMachine machine) { calls.add(id); }
        });
        presenter.initialize();
        presenter.addMachine("M1");
        presenter.addMachine("M1");
        return presenter;
    }

    @Test public void startsRobotAndStopsProgressDuringPause() {
        Presenter p = presenter();
        p.startSimulation();
        assertFalse(robotPaused);
        assertEquals(List.of("M1-1"), calls);
        p.tick();
        assertEquals(1, elapsed);
        p.pauseSimulation();
        assertTrue(robotPaused);
        int count = calls.size();
        p.tick();
        assertEquals(1, elapsed);
        assertEquals(count, calls.size());
        p.resumeSimulation();
        assertFalse(robotPaused);
        p.stopSimulation();
        assertTrue(robotPaused);
        p.tick();
        assertEquals(1, elapsed);
    }

    @Test public void selectsCallsUsingEachRule() {
        for (String rule : List.of("R1", "R2", "R3", "R4", "R5")) {
            calls.clear();
            Presenter p = presenter();
            p.setRobotRule(rule);
            p.startSimulation();
            String expected = switch (rule) { case "R1", "R3" -> "M1-1"; case "R2", "R4" -> "M1-2"; default -> calls.get(0); };
            assertEquals(expected, calls.get(0));
            assertTrue(List.of("M1-1", "M1-2").contains(calls.get(0)));
        }
    }

    @Test public void respectsReorderingAndFractionalSpeed() {
        Presenter p = presenter();
        p.moveMachine("M1-2", 0);
        p.setSimulationSpeed("0.5");
        p.startSimulation();
        assertEquals("M1-2", calls.get(0));
        p.tick(); assertEquals(0, elapsed);
        p.tick(); assertEquals(1, elapsed);
        assertThrows(IllegalStateException.class, () -> p.removeMachine("M1-1"));
    }

    @Test public void savesAndLoadsConfigurationAndRestartsAfterCompletion() throws Exception {
        Presenter p = presenter();
        p.setSimulationDuration("1");
        p.setRobotRule("R2");
        p.moveMachine("M1-2", 0);
        Path file = Files.createTempFile("presenter", ".properties");
        try {
            p.saveConfiguration(file.toString());
            p.removeMachine("M1-1");
            p.loadConfiguration(file.toString());
            p.startSimulation();
            p.tick(); assertEquals(1, elapsed); assertTrue(robotPaused);
            p.startSimulation(); assertFalse(robotPaused); assertEquals(0, elapsed);
            p.tick(); assertEquals(1, elapsed);
        } finally { Files.delete(file); }
    }

    @Test public void rejectsInvalidParameters() {
        Presenter p = presenter();
        assertThrows(IllegalArgumentException.class, () -> p.setSimulationDuration("NaN"));
        assertThrows(IllegalArgumentException.class, () -> p.setSimulationSpeed("0"));
        assertThrows(IllegalArgumentException.class, () -> p.setRobotRule("R9"));
        assertThrows(IllegalArgumentException.class, () -> p.setLanguage("de"));
        assertThrows(IllegalArgumentException.class, () -> p.moveMachine("M1-1", 4));
    }
}
