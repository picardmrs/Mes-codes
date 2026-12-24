package fr.ensicaen.genielogiciel.project.view.simulation;

import fr.ensicaen.genielogiciel.project.presenter.MachineStockState;
import fr.ensicaen.genielogiciel.project.presenter.RobotArmTarget;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SimulationPane extends Pane {
    private static final double RAW_STOCK_Y = 210;
    private static final double RAIL_Y = 330;
    private static final double MACHINE_Y = 450;
    private static final double ROBOT_HALF_WIDTH = 30;
    private static final double STOCK_HALF_WIDTH = 30;
    private static final double MACHINE_HALF_WIDTH = 50;
    private static final double FINISHED_STOCK_OFFSET_X = 90;
    /** Durée d'affichage d'un geste du bras (la démo du #18 en montrait un toutes les 2 s). */
    private static final Duration GESTURE_DURATION = Duration.millis(400);

    private final RobotView _robot = new RobotView();
    private final StockView _finishedStock = new StockView("0");
    private final Map<String, MachineView> _machines = new LinkedHashMap<>();
    private final Map<String, StockView> _rawStocks = new LinkedHashMap<>();
    private final List<String> _machineIds = new ArrayList<>();

    /**
     * Le Presenter envoie tous les gestes d'un échange de lots pendant le même pas de simulation :
     * la file les garde dans l'ordre et le métronome en joue un par battement, comme la démo du #18.
     */
    private final GestureQueue _queue = new GestureQueue();
    private final Timeline _metronome = new Timeline(new KeyFrame(GESTURE_DURATION, event -> _queue.playBeat()));

    public SimulationPane() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("SimulationPane.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // La cellule a toujours un robot, et un stock de pièces finies en bout de ligne.
        getChildren().addAll(_finishedStock, _robot);
        buildLine(List.of());
        _metronome.setCycleCount(Animation.INDEFINITE);
        _metronome.play();
    }

    /**
     * Aligne les machines sous le rail du robot.
     * Les identifiants doivent être uniques (ex. M1-1, M1-2).
     * Les stocks bruts sont retirés : le presenter les redemande avec displayRawStock.
     */
    public void displayMachines( List<String> machineIds ) {
        buildLine(machineIds);
    }

    /** Texte d'état sous la machine (déjà traduit). */
    public void displayMachineState( String machineId, String text ) {
        MachineView machine = machine(machineId);
        _queue.show(() -> machine.showState(text));
    }

    /** Taux d'engagement sous la machine (déjà traduit). */
    public void displayMachineEngagement( String machineId, String text ) {
        MachineView machine = machine(machineId);
        _queue.show(() -> machine.showEngagement(text));
    }

    public void displayMachineStock( String machineId, MachineStockState state ) {
        MachineView machine = machine(machineId);
        _queue.show(() -> machine.showStockPiece(state != MachineStockState.EMPTY,
                state == MachineStockState.FINISHED));
    }

    public void displayMachiningPiece( String machineId, boolean visible ) {
        MachineView machine = machine(machineId);
        _queue.show(() -> machine.showMachiningPiece(visible));
    }

    /** Ajoute le stock de pièces brutes (∞) au-dessus de la machine, s'il n'existe pas déjà. */
    public void displayRawStock( String machineId ) {
        machine(machineId);
        _queue.show(() -> addRawStock(machineId));
    }

    /** Itération 1 : un seul stock de produits finis, en bout de ligne ; machineId n'est pas encore utilisé. */
    public void displayFinishedStock( String machineId, long count ) {
        _queue.show(() -> _finishedStock.setText(Long.toString(count)));
    }

    /**
     * Place le robot sur son rail : 0 = devant la première machine ;
     * une valeur décimale (ex. 1.5) le place entre deux machines, pour l'animer.
     * L'état n'est pas encore utilisé : ses valeurs restent à définir avec l'architecte.
     */
    public void displayRobot( double position, String state ) {
        _queue.show(() -> placeRobot(position));
    }

    /** Geste du bras : il est montré au prochain battement et reste visible jusqu'au suivant. */
    public void displayRobotArm( RobotArmTarget target, boolean holdingPiece ) {
        _queue.showGesture(() -> {
            switch (target) {
                case RAW_STOCK -> _robot.armToRawStock();
                case FINISHED_STOCK -> _robot.armToFinishedStock();
                case MACHINE_STOCK -> _robot.armToMachineStock();
                case NONE -> _robot.retractArm();
            }
            _robot.showHeldPiece(holdingPiece);
        });
    }

    /** Mise à jour d'un affichage hors de la cellule, faite dans l'ordre des gestes du robot. */
    public void showInOrder( Runnable display ) {
        _queue.show(display);
    }

    private MachineView machine( String machineId ) {
        MachineView machine = _machines.get(machineId);
        if (machine == null) {
            throw new IllegalArgumentException("Unknown machine: " + machineId);
        }
        return machine;
    }

    private void addRawStock( String machineId ) {
        if (_rawStocks.containsKey(machineId)) {
            return;
        }
        double x = SimulationLayout.columnCenterX(_machineIds.indexOf(machineId), _machineIds.size());
        StockView rawStock = new StockView("∞");
        rawStock.getStyleClass().add("raw-stock");
        rawStock.relocate(x - STOCK_HALF_WIDTH, RAW_STOCK_Y);
        _rawStocks.put(machineId, rawStock);
        getChildren().add(rawStock);
        _robot.toFront();
    }

    private void buildLine( List<String> machineIds ) {
        // La ligne change : les demandes en attente concernaient l'ancienne disposition.
        _queue.clear();
        getChildren().removeAll(_machines.values());
        getChildren().removeAll(_rawStocks.values());
        _machines.clear();
        _rawStocks.clear();
        _machineIds.clear();
        _machineIds.addAll(machineIds);
        int count = _machineIds.size();
        for (int i = 0; i < count; i++) {
            double x = SimulationLayout.columnCenterX(i, count);
            MachineView machine = new MachineView(_machineIds.get(i));
            machine.relocate(x - MACHINE_HALF_WIDTH, MACHINE_Y);
            if (_machines.put(_machineIds.get(i), machine) != null) {
                throw new IllegalArgumentException("Duplicate machine: " + _machineIds.get(i));
            }
        }
        getChildren().addAll(_machines.values());
        double lastColumnX = SimulationLayout.columnCenterX(Math.max(0, count - 1), count);
        _finishedStock.relocate(lastColumnX + FINISHED_STOCK_OFFSET_X, RAIL_Y);
        placeRobot(0);
    }

    private void placeRobot( double position ) {
        double x = SimulationLayout.columnCenterX(position, _machineIds.size());
        _robot.relocate(x - ROBOT_HALF_WIDTH, RAIL_Y);
        _robot.toFront();
    }
}
