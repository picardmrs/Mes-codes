package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class SimulationClockTest {

    @Test
    void should_start_at_zero_with_given_duration_when_created() {
        // when
        SimulationClock clock = new SimulationClock(480, 5);

        // then
        assertEquals(0, clock.getElapsedMinutes());
        assertEquals(480, clock.getDurationMinutes());
        assertFalse(clock.isFinished());
    }

    @Test
    void should_advance_by_one_step_when_ticking() {
        // given
        SimulationClock clock = new SimulationClock(480, 5);

        // when
        clock.tick();

        // then
        assertEquals(5, clock.getElapsedMinutes());
    }

    @Test
    void should_stop_exactly_at_duration_when_running_to_end() {
        // given
        SimulationClock clock = new SimulationClock(10, 3);

        // when
        clock.runToEnd();

        // then
        assertEquals(10, clock.getElapsedMinutes());
        assertTrue(clock.isFinished());
    }

    @Test
    void should_notify_listener_with_each_step_when_running_to_end() {
        // given
        SimulationClock clock = new SimulationClock(10, 3);
        IClockListener listener = mock(IClockListener.class);
        clock.addListener(listener);

        // when
        clock.runToEnd();

        // then
        InOrder order = inOrder(listener);
        order.verify(listener, times(3)).update(3.0);
        order.verify(listener).update(1.0);
        verifyNoMoreInteractions(listener);
    }

    @Test
    void should_notify_every_listener_when_ticking() {
        // given
        SimulationClock clock = new SimulationClock(480, 5);
        IClockListener machine = mock(IClockListener.class);
        IClockListener robot = mock(IClockListener.class);
        clock.addListener(machine);
        clock.addListener(robot);

        // when
        clock.tick();

        // then
        verify(machine).update(5.0);
        verify(robot).update(5.0);
    }

    @Test
    void should_do_nothing_when_ticking_after_the_end() {
        // given
        SimulationClock clock = new SimulationClock(10, 5);
        IClockListener listener = mock(IClockListener.class);
        clock.addListener(listener);
        clock.runToEnd();

        // when
        clock.tick();

        // then
        assertEquals(10, clock.getElapsedMinutes());
        verify(listener, times(2)).update(5.0);
        verifyNoMoreInteractions(listener);
    }

    @Test
    void should_never_notify_when_duration_is_zero() {
        // given
        SimulationClock clock = new SimulationClock(0, 5);
        IClockListener listener = mock(IClockListener.class);
        clock.addListener(listener);

        // when
        clock.runToEnd();

        // then
        assertTrue(clock.isFinished());
        verify(listener, never()).update(anyDouble());
    }

    @Test
    void should_reject_step_when_not_positive() {
        assertThrows(IllegalArgumentException.class, () -> new SimulationClock(480, 0));
    }
}
