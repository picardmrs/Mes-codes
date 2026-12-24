package fr.ensicaen.genielogiciel.project.view.simulation;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.io.UncheckedIOException;

public class StockView extends StackPane {
    @FXML
    private Label _label;

    public StockView( String text ) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("StockView.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        _label.setText(text);
    }

    public void setText( String text ) {
        _label.setText(text);
    }
}
