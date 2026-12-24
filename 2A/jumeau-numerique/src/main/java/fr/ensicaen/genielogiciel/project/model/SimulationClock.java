package fr.ensicaen.genielogiciel.project.model;

import java.util.ArrayList;
import java.util.List;

public final class SimulationClock {
    private final double _durationMinutes;
    private final double _stepMinutes;
    private final List<IClockListener> _listeners = new ArrayList<>();
    private double _elapsedMinutes;

    public SimulationClock( double durationMinutes, double stepMinutes ) {
        if (stepMinutes <= 0) {
            throw new IllegalArgumentException("The time step must be positive: " + stepMinutes);
        }
        _durationMinutes = durationMinutes;
        _stepMinutes = stepMinutes;
    }

    public void addListener( IClockListener listener ) {
        _listeners.add(listener);
    }

    public double getElapsedMinutes() {
        return _elapsedMinutes;
    }

    public double getDurationMinutes() {
        return _durationMinutes;
    }

    public boolean isFinished() {
        return _elapsedMinutes >= _durationMinutes;
    }

    public void tick() {
        if (isFinished()) {
            return;
        }
        double minutes = Math.min(_stepMinutes, _durationMinutes - _elapsedMinutes);
        _elapsedMinutes += minutes;
        for (IClockListener listener : _listeners) {
            listener.update(minutes);
        }
    }

    public void runToEnd() {
        while (!isFinished()) {
            tick();
        }
    }
}
