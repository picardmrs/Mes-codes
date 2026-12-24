package fr.ensicaen.genielogiciel.project.presenter;

import java.util.Objects;
import java.util.function.Consumer;

public final class SimulationLoop {
    private final SimulationPresenter presenter;
    private final Consumer<Runnable> dispatcher;
    private long previousNanos;
    private boolean initialized;

    public SimulationLoop(SimulationPresenter presenter, Consumer<Runnable> dispatcher) {
        this.presenter = Objects.requireNonNull(presenter);
        this.dispatcher = Objects.requireNonNull(dispatcher);
    }

    public void pulse(long nowNanos) {
        if (!initialized) {
            previousNanos = nowNanos;
            initialized = true;
            return;
        }
        long delta = nowNanos - previousNanos;
        if (delta < 0) throw new IllegalArgumentException("Clock moved backwards");
        previousNanos = nowNanos;
        dispatcher.accept(() -> presenter.advance(delta / 60_000_000_000.0));
    }

    public void reset() { initialized = false; }
}
