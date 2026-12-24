package fr.ensicaen.genielogiciel.project.presenter;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class SimulationPresenterTest {
    private final IView view = mock(IView.class);
    private final SimulationModel model = mock(SimulationModel.class);

    private SimulationPresenter presenter() {
        when(model.snapshot()).thenReturn(new SimulationModel.Snapshot(0, 10,
            List.of(new SimulationModel.MachineDisplay("M1", "WORKING", MachineStockState.RAW, .5, true, true, 3)),
            0, "IDLE", .2, 3, false, "results"));
        return new SimulationPresenter(view, model);
    }

    @Test void displaysSeparateStocks() {
        presenter().initialize();
        verify(view).displayMachineStock("M1", MachineStockState.RAW);
        verify(view).displayRawStock("M1");
        verify(view).displayFinishedStock("M1", 3);
    }

    @Test void pausePreventsProgressAndResumeRestoresIt() {
        SimulationPresenter p = presenter();
        p.onStartSimulation();
        p.onPauseSimulation();
        p.advance(1);
        verify(model, never()).advance(anyDouble());
        p.onResumeSimulation();
        p.advance(1);
        verify(model).advance(1);
    }

    @Test void speedIsAppliedAndDurationIsClamped() {
        SimulationPresenter p = presenter();
        p.onStartSimulation();
        p.onChangeSpeed("20");
        p.advance(1);
        verify(model).advance(10);
        assertThrows(IllegalArgumentException.class, () -> p.onChangeSpeed("NaN"));
        assertThrows(IllegalArgumentException.class, () -> p.advance(-1));
    }

    @Test void failureIsDelegatedToModel() {
        SimulationPresenter p = presenter();
        p.onBreakMachine("M1");
        p.onRestartMachine("M1");
        verify(model).setMachineFailing("M1", true);
        verify(model).setMachineFailing("M1", false);
    }
}
