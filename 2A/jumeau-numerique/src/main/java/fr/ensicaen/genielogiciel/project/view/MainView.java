package fr.ensicaen.genielogiciel.project.view;

import fr.ensicaen.genielogiciel.project.presenter.MachineStockState;
import fr.ensicaen.genielogiciel.project.presenter.RobotArmTarget;
import fr.ensicaen.genielogiciel.project.view.simulation.AspectRatioPane;
import fr.ensicaen.genielogiciel.project.view.simulation.SimulationPane;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.MissingResourceException;

/**
 * Fenêtre principale : barre de commandes, temps écoulé et dessin de la cellule.
 * Les clics sur les boutons sont transmis au Presenter par la classe mère View.
 */
public final class MainView extends View {
    @FXML
    private Button _startButton;

    @FXML
    private Button _pauseButton;

    @FXML
    private Button _stopButton;

    @FXML
    private Button _resumeButton;

    @FXML
    private ProgressBar _timeProgress;

    @FXML
    private Label _timeLabel;

    @FXML
    private Label _totalLabel;

    @FXML
    private StackPane _cellContainer;

    private SimulationPane _simulationPane;

    private Stage _stage;

    @FXML
    private void initialize() {
        _simulationPane = new SimulationPane();
        _cellContainer.getChildren().add(new AspectRatioPane(_simulationPane, 1280, 720));
        displayTotalFinishedPieces(0);
    }

    public void show() {
        _stage.show();
    }

    // ----- Dessin de la cellule : délégué au SimulationPane -----

    @Override
    public void displayMachines( List<String> machineIds ) {
        _simulationPane.displayMachines(machineIds);
    }

    @Override
    public void displayMachineState( String machineId, String state ) {
        _simulationPane.displayMachineState(machineId, machineStateText(state));
    }

    /** Traduit un état du modèle (ex. WORKING) ; l'affiche tel quel s'il n'a pas de traduction. */
    private static String machineStateText( String state ) {
        try {
            return L10n.getString("machine.state." + state);
        } catch (MissingResourceException e) {
            return state;
        }
    }

    @Override
    public void displayMachineStock( String machineId, MachineStockState state ) {
        _simulationPane.displayMachineStock(machineId, state);
    }

    @Override
    public void displayMachiningPiece( String machineId, boolean visible ) {
        _simulationPane.displayMachiningPiece(machineId, visible);
    }

    @Override
    public void displayRawStock( String machineId ) {
        _simulationPane.displayRawStock(machineId);
    }

    @Override
    public void displayFinishedStock( String machineId, long count ) {
        _simulationPane.displayFinishedStock(machineId, count);
    }

    @Override
    public void displayMachineEngagement( String machineId, double engagementRate ) {
        _simulationPane.displayMachineEngagement(machineId,
                L10n.getString("machine.engagement", percentOf(engagementRate)));
    }

    /** Convertit un taux entre 0 et 1 en pourcentage entier, borné entre 0 et 100. */
    static int percentOf( double rate ) {
        if (Double.isNaN(rate) || rate <= 0) {
            return 0;
        }
        if (rate >= 1) {
            return 100;
        }
        return (int) Math.round(rate * 100);
    }

    @Override
    public void displayRobot( double position, String state ) {
        _simulationPane.displayRobot(position, state);
    }

    @Override
    public void displayRobotArm( RobotArmTarget target, boolean holdingPiece ) {
        _simulationPane.displayRobotArm(target, holdingPiece);
    }

    // ----- Barre de commandes -----

    @Override
    public void displayElapsedTime( double elapsedMinutes, double durationMinutes ) {
        _timeProgress.setProgress(progressOf(elapsedMinutes, durationMinutes));
        _timeLabel.setText(L10n.getString("main.elapsed", (int) elapsedMinutes, (int) durationMinutes));
    }

    static double progressOf( double elapsedMinutes, double durationMinutes ) {
        if (durationMinutes <= 0) {
            return 0;
        }
        if (elapsedMinutes >= durationMinutes) {
            return 1;
        }
        return elapsedMinutes / durationMinutes;
    }

    @Override
    public void displayTotalFinishedPieces( long count ) {
        // Mis à jour en même temps que le dessin, quand le robot a déposé le lot dans le stock fini.
        _simulationPane.showInOrder(() -> _totalLabel.setText(L10n.getString("main.total", count)));
    }

    @Override
    public void setCommandEnabled( String commandId, boolean enabled ) {
        switch (commandId) {
            case "start" -> _startButton.setDisable(!enabled);
            case "pause" -> _pauseButton.setDisable(!enabled);
            case "resume" -> _resumeButton.setDisable(!enabled);
            case "stop" -> _stopButton.setDisable(!enabled);
            default -> throw new IllegalArgumentException("Unknown command: " + commandId);
        }
    }

    // ----- Messages et résultats -----

    @Override
    public void displayMessage( String message, boolean error ) {
        Alert alert = new Alert(error ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void displayFinalResults( String results ) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(_stage);
        alert.setTitle(L10n.getString("project.title"));
        alert.setHeaderText(L10n.getString("main.results"));
        alert.setContentText(results);
        // show() et pas showAndWait() : la fin arrive pendant un pas de simulation, qu'il ne faut pas bloquer.
        alert.show();
    }

    // ----- Demandes de IView pour les fonctionnalités suivantes : rien à afficher dans le MVP1 -----
    // MainView doit quand même les définir : une classe qui implémente une interface reprend toutes ses méthodes.

    @Override
    public void displaySimulationCommands() {
        // Les boutons de commande sont toujours présents dans MainView.fxml.
    }

    @Override
    public void displayResumeCommand() {
        // Le bouton « Reprendre » est toujours présent dans MainView.fxml.
    }

    @Override
    public void displayMachineFailureCommands( String machineId ) {
        // À venir : boutons de mise en panne et de remise en marche de chaque machine.
    }

    @Override
    public void displayMachineCatalog( List<String> catalogIds ) {
        // À venir : catalogue des machines à ajouter à la ligne.
    }

    @Override
    public void displayMachineLayout( List<String> orderedMachineIds ) {
        // La ligne est déjà dessinée par displayMachines ; à venir : réorganisation des machines.
    }

    @Override
    public void displayParameters( double durationMinutes, String robotRuleId, double speed ) {
        // À venir : panneau des paramètres (durée, règle du robot, vitesse).
    }

    @Override
    public void displayRobotRules( List<String> ruleIds ) {
        // À venir : choix de la règle du robot (R1 à R5).
    }

    @Override
    public void displayRobotEngagement( double rate ) {
        // À venir : taux d'engagement du robot (le Presenter ne le calcule pas encore).
    }

    @Override
    public void displayLanguage( String languageTag ) {
        // À venir : changement de langue ; pour l'instant, la langue est choisie au démarrage.
    }

    @Override
    public void displayLoadedParameters( double durationMinutes, String robotRuleId, double speed,
                                         List<String> orderedMachineIds ) {
        // À venir : affichage d'une configuration chargée depuis un fichier.
    }

    public static class MainViewFactory {
        private MainViewFactory() {
            // Factory class as Utility class where the constructor is private
        }

        public static MainView createView( Stage primaryStage ) throws IOException {
            FXMLLoader loader = new FXMLLoader(MainView.class.getResource("MainView.fxml"), L10n.getMessageBundle());
            Parent root = loader.load();
            MainView view = loader.getController();
            Scene scene = new Scene(root);
            view._stage = primaryStage;
            primaryStage.setScene(scene);
            return view;
        }
    }
}
