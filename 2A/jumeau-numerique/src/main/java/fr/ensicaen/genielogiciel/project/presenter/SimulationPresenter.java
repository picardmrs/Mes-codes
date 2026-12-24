package fr.ensicaen.genielogiciel.project.presenter;

import java.util.Objects;

public final class SimulationPresenter {
    private enum State { READY, RUNNING, PAUSED, STOPPED, FINISHED }
    private final IView view;
    private final SimulationModel model;
    private State state = State.READY;
    private double speed = 1;

    public SimulationPresenter(IView view, SimulationModel model) {
        this.view = Objects.requireNonNull(view);
        this.model = Objects.requireNonNull(model);
    }

    public synchronized void initialize() {
        refresh();
        commands();
    }

    public synchronized void onStartSimulation() {
        if (state != State.READY && state != State.STOPPED && state != State.FINISHED) return;
        model.start();
        state = State.RUNNING;
        refresh();
        commands();
    }

    public synchronized void onPauseSimulation() {
        if (state != State.RUNNING) return;
        model.pause();
        state = State.PAUSED;
        commands();
    }

    public synchronized void onResumeSimulation() {
        if (state != State.PAUSED) return;
        model.resume();
        state = State.RUNNING;
        commands();
    }

    public synchronized void onStopSimulation() {
        if (state != State.RUNNING && state != State.PAUSED) return;
        model.stop();
        state = State.STOPPED;
        refresh();
        commands();
    }

    public synchronized void onChangeSpeed(String enteredMultiplier) {
        double value;
        try { value = Double.parseDouble(enteredMultiplier); }
        catch (RuntimeException exception) { throw new IllegalArgumentException("Invalid speed", exception); }
        if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Invalid speed");
        speed = value;
    }

    public synchronized void advance(double elapsedRealMinutes) {
        if (!Double.isFinite(elapsedRealMinutes) || elapsedRealMinutes < 0)
            throw new IllegalArgumentException("Invalid elapsed time");
        if (state != State.RUNNING) return;
        SimulationModel.Snapshot before = model.snapshot();
        double remaining = Math.max(0, before.durationMinutes() - before.elapsedMinutes());
        model.advance(Math.min(remaining, elapsedRealMinutes * speed));
        refresh();
    }

    public synchronized void onBreakMachine(String machineId) {
        model.setMachineFailing(machineId, true);
        refresh();
    }

    public synchronized void onRestartMachine(String machineId) {
        model.setMachineFailing(machineId, false);
        refresh();
    }

    public synchronized void onRequestResults() {
        view.displayFinalResults(model.snapshot().results());
    }

    public synchronized void refresh() {
        SimulationModel.Snapshot snapshot = model.snapshot();
        view.displayMachines(snapshot.machines().stream().map(SimulationModel.MachineDisplay::id).toList());
        view.displayMachineLayout(snapshot.machines().stream().map(SimulationModel.MachineDisplay::id).toList());
        for (SimulationModel.MachineDisplay machine : snapshot.machines()) {
            view.displayMachineState(machine.id(), machine.state());
            view.displayMachineStock(machine.id(), machine.stockState());
            view.displayMachineEngagement(machine.id(), machine.engagementRate());
            if (machine.rawStock()) view.displayRawStock(machine.id());
            if (machine.finishedStock()) view.displayFinishedStock(machine.id(), machine.finishedStockCount());
        }
        view.displayElapsedTime(snapshot.elapsedMinutes(), snapshot.durationMinutes());
        view.displayRobot(snapshot.robotPosition(), snapshot.robotState());
        view.displayRobotEngagement(snapshot.robotEngagement());
        view.displayTotalFinishedPieces(snapshot.finishedOutput());
        if (state == State.RUNNING && (snapshot.finished() || snapshot.elapsedMinutes() >= snapshot.durationMinutes())) {
            model.stop();
            state = State.FINISHED;
            view.displayFinalResults(snapshot.results());
            commands();
        }
    }

    private void commands() {
        view.setCommandEnabled("start", state == State.READY || state == State.STOPPED || state == State.FINISHED);
        view.setCommandEnabled("pause", state == State.RUNNING);
        view.setCommandEnabled("resume", state == State.PAUSED);
        view.setCommandEnabled("stop", state == State.RUNNING || state == State.PAUSED);
    }
}
