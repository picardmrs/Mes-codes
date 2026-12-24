package fr.ensicaen.genielogiciel.project.presenter;

import fr.ensicaen.genielogiciel.project.model.MachineM1;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Test d'intégration du MVP1 : le vrai Presenter pilote le vrai modèle (une machine M1 et le robot).
 * Seule la View est simulée avec Mockito : on vérifie ce que le Presenter lui demande d'afficher.
 */
class Mvp1ScenarioTest {
    private static final int DAY_MINUTES = 480;

    private IView _view;
    private Presenter _presenter;

    @BeforeEach
    void setUp() {
        _view = mock(IView.class);
        _presenter = new Presenter(_view, Map.of());
        _presenter.setCatalog(Map.of("M1", MachineM1::new));
        _presenter.addMachine("M1");
        _presenter.initialize();
        _presenter.startSimulation();
    }

    private void tick( int count ) {
        for (int i = 0; i < count; i++) {
            _presenter.tick();
        }
    }

    @Test
    void should_produce_one_lot_every_ten_minutes_when_m1_runs_for_a_day() {
        tick(DAY_MINUTES);

        verify(_view).displayFinishedStock("M1-1", 48L);
        verify(_view).displayFinalResults(contains("M1-1: 48"));
    }

    @Test
    void should_report_full_engagement_when_robot_serves_m1_immediately() {
        tick(DAY_MINUTES);

        ArgumentCaptor<Double> rates = ArgumentCaptor.forClass(Double.class);
        verify(_view, atLeastOnce()).displayMachineEngagement(eq("M1-1"), rates.capture());
        List<Double> values = rates.getAllValues();
        assertEquals(1.0, values.get(values.size() - 1), 1e-9);
    }

    @Test
    void should_load_m1_with_the_gestures_of_the_cell_demo_when_simulation_starts() {
        InOrder gestures = inOrder(_view);
        gestures.verify(_view).displayRobotArm(RobotArmTarget.RAW_STOCK, true);
        gestures.verify(_view).displayMachineStock("M1-1", MachineStockState.RAW);
        gestures.verify(_view).displayRobotArm(RobotArmTarget.MACHINE_STOCK, false);
        gestures.verify(_view).displayMachiningPiece("M1-1", true);
        gestures.verify(_view).displayRobotArm(RobotArmTarget.NONE, false);
    }

    @Test
    void should_unload_finished_lot_with_the_gestures_of_the_cell_demo() {
        tick(10);

        InOrder gestures = inOrder(_view);
        gestures.verify(_view).displayMachineStock("M1-1", MachineStockState.FINISHED);
        gestures.verify(_view).displayRobotArm(RobotArmTarget.MACHINE_STOCK, true);
        gestures.verify(_view).displayRobotArm(RobotArmTarget.FINISHED_STOCK, true);
        gestures.verify(_view).displayFinishedStock("M1-1", 1L);
        gestures.verify(_view).displayRobotArm(RobotArmTarget.NONE, false);
    }

    @Test
    void should_freeze_time_when_simulation_is_paused() {
        tick(5);
        _presenter.pauseSimulation();
        tick(5);

        verify(_view, atLeastOnce()).displayElapsedTime(5.0, DAY_MINUTES);
        verify(_view, never()).displayElapsedTime(eq(6.0), anyDouble());

        _presenter.resumeSimulation();
        tick(1);

        verify(_view).displayElapsedTime(6.0, DAY_MINUTES);
    }
}
