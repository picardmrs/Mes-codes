package fr.ensicaen.genielogiciel.project.view.simulation;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;

import java.io.IOException;
import java.io.UncheckedIOException;

public class RobotView extends Pane {
    @FXML
    private Group _arm;
    @FXML
    private Rotate _armRotation;
    @FXML
    private Rectangle _heldPiece;

    public RobotView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("RobotView.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Bras vers le stock brut (au-dessus du robot). */
    public void armToRawStock() {
        pointArm(0);
    }

    /** Bras vers le stock de produits finis (à droite du robot). */
    public void armToFinishedStock() {
        pointArm(90);
    }

    /** Bras vers le stockMachine (en dessous du robot). */
    public void armToMachineStock() {
        pointArm(180);
    }

    public void retractArm() {
        _arm.setVisible(false);
    }

    /** Lot au bout du bras. */
    public void showHeldPiece( boolean visible ) {
        _heldPiece.setVisible(visible);
    }

    private void pointArm( double angle ) {
        _armRotation.setAngle(angle);
        _arm.setVisible(true);
    }
}
