package fr.ensicaen.genielogiciel.project.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MainViewTest {
    @Test
    void should_return_ratio_when_simulation_is_running() {
        double progress = MainView.progressOf(120, 480);
        assertEquals(0.25, progress);
    }

    @Test
    void should_return_one_when_simulation_is_over() {
        double progress = MainView.progressOf(500, 480);
        assertEquals(1, progress);
    }

    @Test
    void should_return_zero_when_duration_is_zero() {
        double progress = MainView.progressOf(0, 0);
        assertEquals(0, progress);
    }

    @Test
    void should_reject_unknown_command() {
        MainView view = new MainView();
        assertThrows(IllegalArgumentException.class, () -> view.setCommandEnabled("jump", true));
    }

    @Test
    void should_return_rounded_percentage_when_rate_is_between_zero_and_one() {
        assertEquals(46, MainView.percentOf(0.456));
    }

    @Test
    void should_cap_percentage_at_hundred_when_rate_exceeds_one() {
        assertEquals(100, MainView.percentOf(1.2));
    }

    @Test
    void should_return_zero_percent_when_rate_is_not_a_number() {
        assertEquals(0, MainView.percentOf(Double.NaN));
    }
}