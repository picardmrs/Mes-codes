package fr.ensicaen.genielogiciel.project.view.simulation;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Demandes d'affichage de la cellule, jouées dans l'ordre d'arrivée.
 * Comme dans la démo du #18, chaque geste du bras du robot est une étape qui reste visible
 * jusqu'au battement suivant ; les autres demandes sont appliquées avec le geste qui les suit.
 * Sans JavaFX pour pouvoir la tester : SimulationPane appelle playBeat à chaque battement.
 */
final class GestureQueue {
    /** Un échange de lots complet compte 7 gestes : au-delà, on joue plusieurs gestes par battement. */
    static final int MAX_PENDING_GESTURES = 7;

    private record Command( Runnable action, boolean gesture ) {
    }

    private final Deque<Command> _commands = new ArrayDeque<>();
    private int _pendingGestures;

    /** Demande sans geste : appliquée tout de suite si aucun geste n'attend, sinon après eux. */
    void show( Runnable action ) {
        if (_commands.isEmpty()) {
            action.run();
        } else {
            _commands.add(new Command(action, false));
        }
    }

    /** Geste du bras : affiché au prochain battement, il reste visible jusqu'au suivant. */
    void showGesture( Runnable action ) {
        _commands.add(new Command(action, true));
        _pendingGestures++;
    }

    /** Battement : applique les demandes en attente jusqu'au prochain geste inclus. */
    void playBeat() {
        int gestures = Math.max(1, _pendingGestures - MAX_PENDING_GESTURES + 1);
        while (!_commands.isEmpty() && gestures > 0) {
            Command command = _commands.poll();
            command.action().run();
            if (command.gesture()) {
                _pendingGestures--;
                gestures--;
            }
        }
    }

    /** Oublie les demandes en attente (la ligne de machines a changé). */
    void clear() {
        _commands.clear();
        _pendingGestures = 0;
    }
}
