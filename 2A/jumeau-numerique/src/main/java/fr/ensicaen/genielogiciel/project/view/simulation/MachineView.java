package fr.ensicaen.genielogiciel.project.view.simulation;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;

import java.io.IOException;
import java.io.UncheckedIOException;

public class MachineView extends VBox {
    @FXML
    private Label _label;
    @FXML
    private Label _stateLabel;
    @FXML
    private Label _engagementLabel;
    @FXML
    private Polyline _stock;
    @FXML
    private Rectangle _stockPiece;
    @FXML
    private Rectangle _machiningPiece;

    public MachineView( String name ) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("MachineView.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        _label.setText(name);
    }

    /** stockMachine : lot présent ou non ; la plateforme passe en vert si le lot est usiné. */
    public void showStockPiece( boolean visible, boolean finished ) {
        _stockPiece.setVisible(visible);
        _stock.getStyleClass().setAll(visible && finished ? "machine-stock-finished" : "machine-stock");
    }

    /** Lot en cours d'usinage dans la machine : visible ou non. */
    public void showMachiningPiece( boolean visible ) {
        _machiningPiece.setVisible(visible);
    }

    /** Texte d'état affiché sous la machine (ex. « En marche »). */
    public void showState( String text ) {
        _stateLabel.setText(text);
    }

    /** Taux d'engagement affiché sous l'état (texte déjà traduit, ex. « Engagement : 45 % »). */
    public void showEngagement( String text ) {
        _engagementLabel.setText(text);
    }
}
