package fr.ensicaen.genielogiciel.project.view.simulation;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GestureQueueTest {
    private final GestureQueue _queue = new GestureQueue();
    private final List<String> _shown = new ArrayList<>();

    private Runnable display( String name ) {
        return () -> _shown.add(name);
    }

    @Test
    void should_apply_request_immediately_when_no_gesture_is_waiting() {
        _queue.show(display("etat"));

        assertEquals(List.of("etat"), _shown);
    }

    @Test
    void should_show_one_gesture_per_beat() {
        _queue.showGesture(display("prend"));
        _queue.showGesture(display("depose"));
        assertEquals(List.of(), _shown);

        _queue.playBeat();
        assertEquals(List.of("prend"), _shown);

        _queue.playBeat();
        assertEquals(List.of("prend", "depose"), _shown);
    }

    @Test
    void should_apply_requests_together_with_the_gesture_that_follows_them() {
        _queue.showGesture(display("prend"));
        _queue.show(display("stock"));
        _queue.showGesture(display("depose"));

        _queue.playBeat();
        assertEquals(List.of("prend"), _shown);

        _queue.playBeat();
        assertEquals(List.of("prend", "stock", "depose"), _shown);
    }

    @Test
    void should_play_several_gestures_per_beat_when_they_pile_up() {
        for (int i = 0; i < GestureQueue.MAX_PENDING_GESTURES + 2; i++) {
            _queue.showGesture(display("geste " + i));
        }

        _queue.playBeat();

        assertEquals(3, _shown.size());
    }

    @Test
    void should_forget_waiting_gestures_when_cleared() {
        _queue.showGesture(display("prend"));
        _queue.clear();

        _queue.playBeat();
        _queue.show(display("etat"));

        assertEquals(List.of("etat"), _shown);
    }
}
