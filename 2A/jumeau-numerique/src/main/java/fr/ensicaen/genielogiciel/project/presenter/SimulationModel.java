package fr.ensicaen.genielogiciel.project.presenter;

import java.util.List;

public interface SimulationModel {
    void start();
    void pause();
    void resume();
    void stop();
    void advance(double minutes);
    void setMachineFailing(String machineId, boolean failing);
    Snapshot snapshot();

    record MachineDisplay(String id, String state, MachineStockState stockState,
                          double engagementRate, boolean rawStock, boolean finishedStock,
                          long finishedStockCount) { }
    record Snapshot(double elapsedMinutes, double durationMinutes,
                    List<MachineDisplay> machines, double robotPosition,
                    String robotState, double robotEngagement, long finishedOutput,
                    boolean finished, String results) {
        public Snapshot { machines = List.copyOf(machines); }
    }
}
